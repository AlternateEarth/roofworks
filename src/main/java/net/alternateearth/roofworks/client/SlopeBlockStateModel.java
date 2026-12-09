package net.alternateearth.roofworks.client;

// 1.21.11 and 26.2 (both loaders): a slope's block-state model, drawing the true geometry from
// SlopeGeometry in place of the JSON model's staircase. Before 1.21.11 see SlopeBakedModel.
/*? if >=1.21.11 && <26.2 {*/
/*import net.alternateearth.roofworks.registry.ModBlocks;
import net.alternateearth.roofworks.registry.RoofMaterial;
import net.alternateearth.roofworks.registry.SlopeGeometry;
import net.alternateearth.roofworks.registry.SlopeShapes;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.BlockRenderLayer;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.Vector2f;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

// Replaces the baked JSON model of one slope block state; the state is known when the model is
// baked, so the quads are built once, with the JSON model's own texture.
public class SlopeBlockStateModel implements BlockStateModel {
    private final BlockStateModel delegate;
    private final Part part;

    public SlopeBlockStateModel(BlockStateModel delegate, BlockState state) {
        this.delegate = delegate;
        this.part = new Part(delegate.particleSprite(), state);
    }

    @Override
    public void addParts(Random random, List<BlockModelPart> parts) {
        parts.add(part);
    }

    @Override
    public Sprite particleSprite() {
        return delegate.particleSprite();
    }

    private static final class Part implements BlockModelPart {
        private final Sprite sprite;
        @SuppressWarnings("unchecked")
        private final List<BakedQuad>[] lists = new List[7];

        private final boolean glass;

        Part(Sprite sprite, BlockState state) {
            this.sprite = sprite;
            this.glass = state.getBlock() == ModBlocks.get(RoofMaterial.GLASS_ROOF_TILES).slope();
            for (int i = 0; i < lists.length; i++) {
                lists[i] = new ArrayList<>();
            }
            Direction facing = state.get(Properties.HORIZONTAL_FACING);
            boolean top = state.get(Properties.BLOCK_HALF) == BlockHalf.TOP;
            int shape = state.get(Properties.STAIR_SHAPE).ordinal();
            for (SlopeGeometry.Quad q : SlopeGeometry.quads(shape, top, SlopeShapes.quarterTurns(facing, top, shape))) {
                float[] p = q.pos(), uv = q.uv();
                lists[q.cull() < 0 ? 6 : q.cull()].add(new BakedQuad(
                        new Vector3f(p[0], p[1], p[2]), new Vector3f(p[3], p[4], p[5]),
                        new Vector3f(p[6], p[7], p[8]), new Vector3f(p[9], p[10], p[11]),
                        uv(uv, 0), uv(uv, 1), uv(uv, 2), uv(uv, 3),
                        -1, Direction.values()[q.face()], sprite, true, 0));
            }
        }

        private long uv(float[] uv, int i) {
            return Vector2f.toLong(sprite.getFrameU(uv[i * 2] / 16f), sprite.getFrameV(uv[i * 2 + 1] / 16f));
        }

        @Override
        public List<BakedQuad> getQuads(Direction side) {
            return lists[side == null ? 6 : side.ordinal()];
        }

        @Override
        public boolean useAmbientOcclusion() {
            return false;
        }

        @Override
        public Sprite particleSprite() {
            return sprite;
        }

        // NeoForge asks each part for its render layer (Fabric uses the block's, see RoofworksClient).
        // Only vanilla types in the signature, so it compiles, unused, on Fabric too.
        public BlockRenderLayer getRenderType(BlockState state) {
            return glass ? BlockRenderLayer.TRANSLUCENT : BlockRenderLayer.SOLID;
        }
    }
}*/
/*?}*/
/*? if >=26.2 {*/
/*import net.alternateearth.roofworks.registry.SlopeGeometry;
import net.alternateearth.roofworks.registry.SlopeShapes;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

// Replaces the baked JSON model of one slope block state; the state is known when the model is
// baked, so the quads are built once. They reuse the material info (texture, render layer, tint,
// shading) of one of the JSON model's own quads.
public class SlopeBlockStateModel implements BlockStateModel {
    private final BlockStateModel delegate;
    private final BlockStateModelPart part;

    public SlopeBlockStateModel(BlockStateModel delegate, BlockState state) {
        this.delegate = delegate;
        BakedQuad.MaterialInfo material = templateMaterial(delegate);
        this.part = material == null ? null : new Part(delegate, material, state);
    }

    private static BakedQuad.MaterialInfo templateMaterial(BlockStateModel model) {
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(RandomSource.create(42L), parts);
        for (BlockStateModelPart p : parts) {
            for (Direction d : Direction.values()) {
                if (!p.getQuads(d).isEmpty()) return p.getQuads(d).get(0).materialInfo();
            }
            if (!p.getQuads(null).isEmpty()) return p.getQuads(null).get(0).materialInfo();
        }
        return null;
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> parts) {
        if (part == null) {
            delegate.collectParts(random, parts);
        } else {
            parts.add(part);
        }
    }

    @Override
    public Material.Baked particleMaterial() {
        return delegate.particleMaterial();
    }

    @Override
    public int materialFlags() {
        return delegate.materialFlags();
    }

    private static final class Part implements BlockStateModelPart {
        private final BlockStateModel delegate;
        @SuppressWarnings("unchecked")
        private final List<BakedQuad>[] lists = new List[7];

        Part(BlockStateModel delegate, BakedQuad.MaterialInfo material, BlockState state) {
            this.delegate = delegate;
            TextureAtlasSprite sprite = material.sprite();
            for (int i = 0; i < lists.length; i++) {
                lists[i] = new ArrayList<>();
            }
            Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            boolean top = state.getValue(BlockStateProperties.HALF) == Half.TOP;
            int shape = state.getValue(BlockStateProperties.STAIRS_SHAPE).ordinal();
            for (SlopeGeometry.Quad q : SlopeGeometry.quads(shape, top, SlopeShapes.quarterTurns(facing, top, shape))) {
                float[] p = q.pos(), uv = q.uv();
                lists[q.cull() < 0 ? 6 : q.cull()].add(new BakedQuad(
                        new Vector3f(p[0], p[1], p[2]), new Vector3f(p[3], p[4], p[5]),
                        new Vector3f(p[6], p[7], p[8]), new Vector3f(p[9], p[10], p[11]),
                        uv(sprite, uv, 0), uv(sprite, uv, 1), uv(sprite, uv, 2), uv(sprite, uv, 3),
                        Direction.values()[q.face()], material));
            }
        }

        private static long uv(TextureAtlasSprite sprite, float[] uv, int i) {
            return UVPair.pack(sprite.getU(uv[i * 2] / 16f), sprite.getV(uv[i * 2 + 1] / 16f));
        }

        @Override
        public List<BakedQuad> getQuads(Direction side) {
            return lists[side == null ? 6 : side.ordinal()];
        }

        @Override
        public boolean useAmbientOcclusion() {
            return false;
        }

        @Override
        public Material.Baked particleMaterial() {
            return delegate.particleMaterial();
        }

        @Override
        public int materialFlags() {
            return delegate.materialFlags();
        }
    }
}*/
/*?}*/
