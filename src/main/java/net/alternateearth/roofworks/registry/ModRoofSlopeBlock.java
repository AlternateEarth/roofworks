package net.alternateearth.roofworks.registry;

/*? if <26.2 {*/
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.Waterloggable;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.StairShape;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.Properties;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
/*? if <1.21.11 {*/
import net.minecraft.world.WorldAccess;
/*?} else {*/
/*import net.minecraft.util.math.random.Random;
import net.minecraft.world.WorldView;
import net.minecraft.world.tick.ScheduledTickView;*/
/*?}*/
/*?} else {*/
/*import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;*/
/*?}*/

import java.util.HashMap;
import java.util.Map;

/**
 * A 45-degree roof slope: a full-length diagonal face rising from the low edge to the
 * opposite top edge, placed like stairs.
 *
 * <ul>
 *   <li>{@code facing} is the direction the slope rises <em>towards</em> (the tall, flat back
 *       side), the same convention as vanilla stairs: place it while looking up the roof.</li>
 *   <li>{@code half=top} is the upside-down variant, for eaves and ceiling undersides; you get it
 *       by clicking the underside of a block or the upper half of a block's side, like stairs.</li>
 *   <li>{@code shape} turns corners exactly like stairs (same property, same neighbour rules):
 *       {@code outer_*} is a hip, where two slopes turn round the outside of a building, and
 *       {@code inner_*} a valley, where they meet in an inside angle. Only slopes of the same
 *       half connect, and only to other slopes.</li>
 *   <li>Collision and outline are an 8-step staircase (2px per step), so players and mobs walk
 *       straight up it without jumping, while the model shows a smooth diagonal surface.</li>
 * </ul>
 *
 * <p>The fire methods are Forge/NeoForge's flammability hooks (see {@link ModRoofBlock}).
 */
/*? if <26.2 {*/
public class ModRoofSlopeBlock extends Block implements Waterloggable {

    private static final int STEPS = 8;
    private static final Map<String, VoxelShape> SHAPES = new HashMap<>();

    private final int burnChance;
    private final int spreadChance;

    public ModRoofSlopeBlock(AbstractBlock.Settings settings, int burnChance, int spreadChance) {
        super(settings);
        this.burnChance = burnChance;
        this.spreadChance = spreadChance;
        setDefaultState(getStateManager().getDefaultState()
                .with(Properties.HORIZONTAL_FACING, Direction.NORTH)
                .with(Properties.BLOCK_HALF, BlockHalf.BOTTOM)
                .with(Properties.STAIR_SHAPE, StairShape.STRAIGHT)
                .with(Properties.WATERLOGGED, false));
    }

    private static VoxelShape shapeFor(Direction facing, boolean top, StairShape stairShape) {
        return SHAPES.computeIfAbsent(facing + "/" + top + "/" + stairShape, key -> {
            VoxelShape shape = VoxelShapes.empty();
            for (double[] b : SlopeShapes.boxes(facing, top, stairShape.ordinal(), STEPS)) {
                shape = VoxelShapes.union(shape, Block.createCuboidShape(b[0], b[1], b[2], b[3], b[4], b[5]));
            }
            return shape.simplify();
        });
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(Properties.HORIZONTAL_FACING, Properties.BLOCK_HALF, Properties.STAIR_SHAPE, Properties.WATERLOGGED);
    }

    private static boolean isSlope(BlockState state) {
        return state.getBlock() instanceof ModRoofSlopeBlock;
    }

    // Vanilla's stair corner rules (StairsBlock#getStairShape), applied to slopes.
    private static StairShape cornerShape(BlockState state, BlockView world, BlockPos pos) {
        Direction facing = state.get(Properties.HORIZONTAL_FACING);
        BlockState behind = world.getBlockState(pos.offset(facing));
        if (isSlope(behind) && state.get(Properties.BLOCK_HALF) == behind.get(Properties.BLOCK_HALF)) {
            Direction other = behind.get(Properties.HORIZONTAL_FACING);
            if (other.getAxis() != facing.getAxis() && isDifferentOrientation(state, world, pos, other.getOpposite())) {
                return other == facing.rotateYCounterclockwise() ? StairShape.OUTER_LEFT : StairShape.OUTER_RIGHT;
            }
        }
        BlockState front = world.getBlockState(pos.offset(facing.getOpposite()));
        if (isSlope(front) && state.get(Properties.BLOCK_HALF) == front.get(Properties.BLOCK_HALF)) {
            Direction other = front.get(Properties.HORIZONTAL_FACING);
            if (other.getAxis() != facing.getAxis() && isDifferentOrientation(state, world, pos, other)) {
                return other == facing.rotateYCounterclockwise() ? StairShape.INNER_LEFT : StairShape.INNER_RIGHT;
            }
        }
        return StairShape.STRAIGHT;
    }

    private static boolean isDifferentOrientation(BlockState state, BlockView world, BlockPos pos, Direction dir) {
        BlockState neighbor = world.getBlockState(pos.offset(dir));
        return !isSlope(neighbor)
                || neighbor.get(Properties.HORIZONTAL_FACING) != state.get(Properties.HORIZONTAL_FACING)
                || neighbor.get(Properties.BLOCK_HALF) != state.get(Properties.BLOCK_HALF);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        BlockPos pos = ctx.getBlockPos();
        Direction side = ctx.getSide();
        boolean top = side == Direction.DOWN
                || (side != Direction.UP && ctx.getHitPos().y - pos.getY() > 0.5);
        BlockState state = getDefaultState()
                .with(Properties.HORIZONTAL_FACING, ctx.getHorizontalPlayerFacing())
                .with(Properties.BLOCK_HALF, top ? BlockHalf.TOP : BlockHalf.BOTTOM)
                .with(Properties.WATERLOGGED, ctx.getWorld().getFluidState(pos).getFluid() == Fluids.WATER);
        return state.with(Properties.STAIR_SHAPE, cornerShape(state, ctx.getWorld(), pos));
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return shapeFor(state.get(Properties.HORIZONTAL_FACING), state.get(Properties.BLOCK_HALF) == BlockHalf.TOP,
                state.get(Properties.STAIR_SHAPE));
    }

    @Override
    public boolean hasSidedTransparency(BlockState state) {
        return true;
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.get(Properties.WATERLOGGED) ? Fluids.WATER.getStill(false) : super.getFluidState(state);
    }

    /*? if <1.21.11 {*/
    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState,
                                                WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        if (state.get(Properties.WATERLOGGED)) {
            world.scheduleFluidTick(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
        }
        if (direction.getAxis().isHorizontal()) {
            return state.with(Properties.STAIR_SHAPE, cornerShape(state, world, pos));
        }
        return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    }
    /*?} else {*/
    /*@Override
    protected BlockState getStateForNeighborUpdate(BlockState state, WorldView world, ScheduledTickView tickView,
                                                   BlockPos pos, Direction direction, BlockPos neighborPos,
                                                   BlockState neighborState, Random random) {
        if (state.get(Properties.WATERLOGGED)) {
            tickView.scheduleFluidTick(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
        }
        if (direction.getAxis().isHorizontal()) {
            return state.with(Properties.STAIR_SHAPE, cornerShape(state, world, pos));
        }
        return super.getStateForNeighborUpdate(state, world, tickView, pos, direction, neighborPos, neighborState, random);
    }*/
    /*?}*/

    @Override
    public BlockState rotate(BlockState state, BlockRotation rotation) {
        return state.with(Properties.HORIZONTAL_FACING, rotation.rotate(state.get(Properties.HORIZONTAL_FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, BlockMirror mirror) {
        // A mirror image of a corner turns the other way round, so left and right swap.
        StairShape shape = switch (state.get(Properties.STAIR_SHAPE)) {
            case INNER_LEFT -> StairShape.INNER_RIGHT;
            case INNER_RIGHT -> StairShape.INNER_LEFT;
            case OUTER_LEFT -> StairShape.OUTER_RIGHT;
            case OUTER_RIGHT -> StairShape.OUTER_LEFT;
            default -> StairShape.STRAIGHT;
        };
        if (mirror == BlockMirror.NONE) {
            return state;
        }
        return state.with(Properties.HORIZONTAL_FACING, mirror.apply(state.get(Properties.HORIZONTAL_FACING)))
                .with(Properties.STAIR_SHAPE, shape);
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
public class ModRoofSlopeBlock extends Block implements SimpleWaterloggedBlock {

    private static final int STEPS = 8;
    private static final Map<String, VoxelShape> SHAPES = new HashMap<>();

    private final int burnChance;
    private final int spreadChance;

    public ModRoofSlopeBlock(BlockBehaviour.Properties settings, int burnChance, int spreadChance) {
        super(settings);
        this.burnChance = burnChance;
        this.spreadChance = spreadChance;
        registerDefaultState(getStateDefinition().any()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH)
                .setValue(BlockStateProperties.HALF, Half.BOTTOM)
                .setValue(BlockStateProperties.STAIRS_SHAPE, StairsShape.STRAIGHT)
                .setValue(BlockStateProperties.WATERLOGGED, false));
    }

    private static VoxelShape shapeFor(Direction facing, boolean top, StairsShape stairShape) {
        return SHAPES.computeIfAbsent(facing + "/" + top + "/" + stairShape, key -> {
            VoxelShape shape = Shapes.empty();
            for (double[] b : SlopeShapes.boxes(facing, top, stairShape.ordinal(), STEPS)) {
                shape = Shapes.or(shape, Block.box(b[0], b[1], b[2], b[3], b[4], b[5]));
            }
            return shape.optimize();
        });
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.HORIZONTAL_FACING, BlockStateProperties.HALF, BlockStateProperties.STAIRS_SHAPE,
                BlockStateProperties.WATERLOGGED);
    }

    private static boolean isSlope(BlockState state) {
        return state.getBlock() instanceof ModRoofSlopeBlock;
    }

    // Vanilla's stair corner rules (StairBlock#getStairsShape), applied to slopes.
    private static StairsShape cornerShape(BlockState state, BlockGetter level, BlockPos pos) {
        Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        BlockState behind = level.getBlockState(pos.relative(facing));
        if (isSlope(behind) && state.getValue(BlockStateProperties.HALF) == behind.getValue(BlockStateProperties.HALF)) {
            Direction other = behind.getValue(BlockStateProperties.HORIZONTAL_FACING);
            if (other.getAxis() != facing.getAxis() && isDifferentOrientation(state, level, pos, other.getOpposite())) {
                return other == facing.getCounterClockWise() ? StairsShape.OUTER_LEFT : StairsShape.OUTER_RIGHT;
            }
        }
        BlockState front = level.getBlockState(pos.relative(facing.getOpposite()));
        if (isSlope(front) && state.getValue(BlockStateProperties.HALF) == front.getValue(BlockStateProperties.HALF)) {
            Direction other = front.getValue(BlockStateProperties.HORIZONTAL_FACING);
            if (other.getAxis() != facing.getAxis() && isDifferentOrientation(state, level, pos, other)) {
                return other == facing.getCounterClockWise() ? StairsShape.INNER_LEFT : StairsShape.INNER_RIGHT;
            }
        }
        return StairsShape.STRAIGHT;
    }

    private static boolean isDifferentOrientation(BlockState state, BlockGetter level, BlockPos pos, Direction dir) {
        BlockState neighbor = level.getBlockState(pos.relative(dir));
        return !isSlope(neighbor)
                || neighbor.getValue(BlockStateProperties.HORIZONTAL_FACING) != state.getValue(BlockStateProperties.HORIZONTAL_FACING)
                || neighbor.getValue(BlockStateProperties.HALF) != state.getValue(BlockStateProperties.HALF);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockPos pos = ctx.getClickedPos();
        Direction side = ctx.getClickedFace();
        boolean top = side == Direction.DOWN
                || (side != Direction.UP && ctx.getClickLocation().y - pos.getY() > 0.5);
        BlockState state = defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, ctx.getHorizontalDirection())
                .setValue(BlockStateProperties.HALF, top ? Half.TOP : Half.BOTTOM)
                .setValue(BlockStateProperties.WATERLOGGED, ctx.getLevel().getFluidState(pos).getType() == Fluids.WATER);
        return state.setValue(BlockStateProperties.STAIRS_SHAPE, cornerShape(state, ctx.getLevel(), pos));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state.getValue(BlockStateProperties.HORIZONTAL_FACING),
                state.getValue(BlockStateProperties.HALF) == Half.TOP, state.getValue(BlockStateProperties.STAIRS_SHAPE));
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState,
                                     RandomSource random) {
        if (state.getValue(BlockStateProperties.WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (direction.getAxis().isHorizontal()) {
            return state.setValue(BlockStateProperties.STAIRS_SHAPE, cornerShape(state, level, pos));
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(BlockStateProperties.HORIZONTAL_FACING, rotation.rotate(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        // A mirror image of a corner turns the other way round, so left and right swap.
        StairsShape shape = switch (state.getValue(BlockStateProperties.STAIRS_SHAPE)) {
            case INNER_LEFT -> StairsShape.INNER_RIGHT;
            case INNER_RIGHT -> StairsShape.INNER_LEFT;
            case OUTER_LEFT -> StairsShape.OUTER_RIGHT;
            case OUTER_RIGHT -> StairsShape.OUTER_LEFT;
            default -> StairsShape.STRAIGHT;
        };
        if (mirror == Mirror.NONE) {
            return state;
        }
        return state.setValue(BlockStateProperties.HORIZONTAL_FACING, mirror.mirror(state.getValue(BlockStateProperties.HORIZONTAL_FACING)))
                .setValue(BlockStateProperties.STAIRS_SHAPE, shape);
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
