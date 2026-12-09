package net.alternateearth.roofworks.registry;

// The full glass roof-tile block. Like vanilla glass it hides its faces against glass, so glass
// joins glass seamlessly: against our glass blocks, vanilla glass, and a glass slope's full back or
// bottom (not against a slope's triangle side, which leaves part of the face open).
/*? if <26.2 {*/
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.Direction;

public class ModGlassBlock extends ModRoofBlock {
    public ModGlassBlock(AbstractBlock.Settings settings, int burnChance, int spreadChance) {
        super(settings, burnChance, spreadChance);
    }

    @Override
    public boolean isSideInvisible(BlockState state, BlockState neighbor, Direction dir) {
        return ModGlassSlopeBlock.glassCorners(neighbor, dir.getOpposite()) == SlopeGeometry.FULL;
    }
}
/*?} else {*/
/*import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class ModGlassBlock extends ModRoofBlock {
    public ModGlassBlock(BlockBehaviour.Properties settings, int burnChance, int spreadChance) {
        super(settings, burnChance, spreadChance);
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbor, Direction dir) {
        return ModGlassSlopeBlock.glassCorners(neighbor, dir.getOpposite()) == SlopeGeometry.FULL;
    }
}*/
/*?}*/
