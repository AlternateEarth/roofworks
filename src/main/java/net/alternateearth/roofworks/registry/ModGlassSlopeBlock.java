package net.alternateearth.roofworks.registry;

// A glass slope: an ordinary slope that, like vanilla glass, hides a face where the glass next to it
// covers that face completely - so a glass roof reads as one sheet, not a stack of blocks. A
// triangle side is hidden against the same triangle (the next slope along the roof) or a full face;
// a full face only against a full face. Faces against air or anything else always show, so the end
// of a glass roof stays a closed wedge.
/*? if <26.2 {*/
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;

public class ModGlassSlopeBlock extends ModRoofSlopeBlock {
    public ModGlassSlopeBlock(AbstractBlock.Settings settings, int burnChance, int spreadChance) {
        super(settings, burnChance, spreadChance);
    }

    // The corners (SlopeGeometry#faceCorners) of the face a glass block shows towards dir; 0 for
    // anything that isn't glass.
    static int glassCorners(BlockState state, Direction dir) {
        if (state.getBlock() instanceof ModGlassSlopeBlock) {
            Direction facing = state.get(Properties.HORIZONTAL_FACING);
            boolean top = state.get(Properties.BLOCK_HALF) == BlockHalf.TOP;
            int shape = state.get(Properties.STAIR_SHAPE).ordinal();
            return SlopeGeometry.faceCorners(shape, top, SlopeShapes.quarterTurns(facing, top, shape), dir.ordinal());
        }
        return state.getBlock() instanceof ModGlassBlock || state.isOf(Blocks.GLASS) ? SlopeGeometry.FULL : 0;
    }

    @Override
    public boolean isSideInvisible(BlockState state, BlockState neighbor, Direction dir) {
        int theirs = glassCorners(neighbor, dir.getOpposite());
        return theirs != 0 && (glassCorners(state, dir) & ~theirs) == 0;
    }
}
/*?} else {*/
/*import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

public class ModGlassSlopeBlock extends ModRoofSlopeBlock {
    public ModGlassSlopeBlock(BlockBehaviour.Properties settings, int burnChance, int spreadChance) {
        super(settings, burnChance, spreadChance);
    }

    static int glassCorners(BlockState state, Direction dir) {
        if (state.getBlock() instanceof ModGlassSlopeBlock) {
            Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            boolean top = state.getValue(BlockStateProperties.HALF) == Half.TOP;
            int shape = state.getValue(BlockStateProperties.STAIRS_SHAPE).ordinal();
            return SlopeGeometry.faceCorners(shape, top, SlopeShapes.quarterTurns(facing, top, shape), dir.ordinal());
        }
        return state.getBlock() instanceof ModGlassBlock || state.is(Blocks.GLASS) ? SlopeGeometry.FULL : 0;
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbor, Direction dir) {
        int theirs = glassCorners(neighbor, dir.getOpposite());
        return theirs != 0 && (glassCorners(state, dir) & ~theirs) == 0;
    }
}*/
/*?}*/
