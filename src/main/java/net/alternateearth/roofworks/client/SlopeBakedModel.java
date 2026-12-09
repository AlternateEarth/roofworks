package net.alternateearth.roofworks.client;

// 1.20.1 and 1.21.1 (both loaders): a slope's baked model, drawing the true geometry from
// SlopeGeometry in place of the JSON model's staircase. From 1.21.11 see SlopeBlockStateModel.
/*? if <1.21.11 {*/
import net.alternateearth.roofworks.registry.ModRoofSlopeBlock;
import net.alternateearth.roofworks.registry.SlopeGeometry;
import net.alternateearth.roofworks.registry.SlopeShapes;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.json.ModelOverrideList;
import net.minecraft.client.render.model.json.ModelTransformation;
import net.minecraft.client.texture.Sprite;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Wraps the baked JSON slope model: for a placed slope it returns {@link SlopeGeometry}'s quads,
// built with the JSON model's own texture; for anything else (no state, e.g. items) it defers to
// the JSON model.
public class SlopeBakedModel implements BakedModel {
    private static final int UNCULLED = 6;

    private final BakedModel delegate;
    private final Map<BlockState, List<BakedQuad>[]> cache = new ConcurrentHashMap<>();

    public SlopeBakedModel(BakedModel delegate) {
        this.delegate = delegate;
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, Random random) {
        if (state == null || !(state.getBlock() instanceof ModRoofSlopeBlock)) {
            return delegate.getQuads(state, side, random);
        }
        return cache.computeIfAbsent(state, this::build)[side == null ? UNCULLED : side.ordinal()];
    }

    @SuppressWarnings("unchecked")
    private List<BakedQuad>[] build(BlockState state) {
        List<BakedQuad>[] lists = new List[7];
        for (int i = 0; i < lists.length; i++) {
            lists[i] = new ArrayList<>();
        }
        Direction facing = state.get(Properties.HORIZONTAL_FACING);
        boolean top = state.get(Properties.BLOCK_HALF) == BlockHalf.TOP;
        int shape = state.get(Properties.STAIR_SHAPE).ordinal();
        Sprite sprite = delegate.getParticleSprite();
        for (SlopeGeometry.Quad q : SlopeGeometry.quads(shape, top, SlopeShapes.quarterTurns(facing, top, shape))) {
            lists[q.cull() < 0 ? UNCULLED : q.cull()].add(
                    new BakedQuad(vertexData(q, sprite), -1, Direction.values()[q.face()], sprite, true));
        }
        return lists;
    }

    // The block vertex format: position (3 floats), colour, texture u and v, light, packed normal.
    private static int[] vertexData(SlopeGeometry.Quad q, Sprite sprite) {
        int[] data = new int[32];
        int normal = (((int) (q.normal()[0] * 127)) & 0xFF)
                | ((((int) (q.normal()[1] * 127)) & 0xFF) << 8)
                | ((((int) (q.normal()[2] * 127)) & 0xFF) << 16);
        for (int i = 0; i < 4; i++) {
            int o = i * 8;
            data[o] = Float.floatToRawIntBits(q.pos()[i * 3]);
            data[o + 1] = Float.floatToRawIntBits(q.pos()[i * 3 + 1]);
            data[o + 2] = Float.floatToRawIntBits(q.pos()[i * 3 + 2]);
            data[o + 3] = -1;
            /*? if <1.21 {*/
            data[o + 4] = Float.floatToRawIntBits(sprite.getFrameU(q.uv()[i * 2]));
            data[o + 5] = Float.floatToRawIntBits(sprite.getFrameV(q.uv()[i * 2 + 1]));
            /*?} else {*/
            /*data[o + 4] = Float.floatToRawIntBits(sprite.getFrameU(q.uv()[i * 2] / 16f));
            data[o + 5] = Float.floatToRawIntBits(sprite.getFrameV(q.uv()[i * 2 + 1] / 16f));*/
            /*?}*/
            data[o + 6] = 0;
            data[o + 7] = normal;
        }
        return data;
    }

    @Override
    public boolean useAmbientOcclusion() {
        return false;
    }

    @Override
    public boolean hasDepth() {
        return delegate.hasDepth();
    }

    @Override
    public boolean isSideLit() {
        return delegate.isSideLit();
    }

    @Override
    public boolean isBuiltin() {
        return delegate.isBuiltin();
    }

    @Override
    public Sprite getParticleSprite() {
        return delegate.getParticleSprite();
    }

    @Override
    public ModelTransformation getTransformation() {
        return delegate.getTransformation();
    }

    @Override
    public ModelOverrideList getOverrides() {
        return delegate.getOverrides();
    }

    // Forge/NeoForge choose the render layer per model: keep the JSON model's (translucent for glass).
    /*? if forge {*/
    /*@Override
    public net.minecraftforge.client.ChunkRenderTypeSet getRenderTypes(BlockState state, Random rand,
                                                                      net.minecraftforge.client.model.data.ModelData data) {
        return delegate.getRenderTypes(state, rand, data);
    }*/
    /*?}*/
    /*? if neoforge {*/
    /*@Override
    public net.neoforged.neoforge.client.ChunkRenderTypeSet getRenderTypes(BlockState state, Random rand,
                                                                          net.neoforged.neoforge.client.model.data.ModelData data) {
        return delegate.getRenderTypes(state, rand, data);
    }*/
    /*?}*/
}
/*?}*/
