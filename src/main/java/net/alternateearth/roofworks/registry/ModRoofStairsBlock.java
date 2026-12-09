package net.alternateearth.roofworks.registry;

/*? if <26.2 {*/
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.StairsBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
/*?} else {*/
/*import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;*/
/*?}*/

/**
 * Roof stairs. Vanilla's {@code StairsBlock} (Yarn) is {@code StairBlock} (Mojmap) at 26.2, and its constructor is not public on every version, hence the subclass.
 *
 * <p>The three fire methods below are Forge/NeoForge's per-block flammability hooks; on Fabric
 * they are plain unused methods and {@link ModBlocks} registers the same odds with
 * {@code FlammableBlockRegistry} instead.
 */
/*? if <26.2 {*/
public class ModRoofStairsBlock extends StairsBlock {

    private final int burnChance;
    private final int spreadChance;

    public ModRoofStairsBlock(BlockState baseState, AbstractBlock.Settings settings, int burnChance, int spreadChance) {
        super(baseState, settings);
        this.burnChance = burnChance;
        this.spreadChance = spreadChance;
    }

    public int getFlammability(BlockState state, BlockView level, BlockPos pos, Direction direction) {
        return spreadChance;
    }

    public boolean isFlammable(BlockState state, BlockView level, BlockPos pos, Direction direction) {
        return spreadChance > 0;
    }

    public int getFireSpreadSpeed(BlockState state, BlockView level, BlockPos pos, Direction direction) {
        return burnChance;
    }
}
/*?} else {*/
/*
public class ModRoofStairsBlock extends StairBlock {

    private final int burnChance;
    private final int spreadChance;

    public ModRoofStairsBlock(BlockState baseState, BlockBehaviour.Properties settings, int burnChance, int spreadChance) {
        super(baseState, settings);
        this.burnChance = burnChance;
        this.spreadChance = spreadChance;
    }

    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return spreadChance;
    }

    public boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return spreadChance > 0;
    }

    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return burnChance;
    }
}
*/
/*?}*/
