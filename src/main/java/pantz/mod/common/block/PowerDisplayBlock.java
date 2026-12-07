package pantz.mod.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import pantz.mod.common.utils.PMBlockStateProperties;

import javax.annotation.Nullable;

public class PowerDisplayBlock extends Block implements SimpleWaterloggedBlock {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    public static final DirectionProperty HORIZONTAL_FACING = PMBlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty POWER = BlockStateProperties.POWER;
    public static final BooleanProperty ATTACHED = PMBlockStateProperties.ATTACHED;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final int MAIN_POWER_THRESHOLD = 9;

    private static final VoxelShape SHAPE_UP = Block.box(0, 0, 0, 16, 4, 16);
    private static final VoxelShape SHAPE_DOWN = Block.box(0, 12, 0, 16, 16, 16);
    private static final VoxelShape SHAPE_NORTH = Block.box(0, 0, 0, 16, 16, 4);
    private static final VoxelShape SHAPE_SOUTH = Block.box(0, 0, 12, 16, 16, 16);
    private static final VoxelShape SHAPE_WEST = Block.box(0, 0, 0, 4, 16, 16);
    private static final VoxelShape SHAPE_EAST = Block.box(12, 0, 0, 16, 16, 16);

    public PowerDisplayBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any().setValue(FACING, Direction.NORTH).setValue(HORIZONTAL_FACING, Direction.NORTH).setValue(POWER, 0).setValue(ATTACHED, false).setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HORIZONTAL_FACING, POWER, WATERLOGGED, ATTACHED);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        boolean waterlogged = level.getFluidState(pos).getType() == Fluids.WATER;

        Direction facing = ctx.replacingClickedOnBlock() ? ctx.getNearestLookingDirection() : ctx.getClickedFace().getOpposite();

        Direction horizontal = facing.getAxis().isVertical() ? ctx.getHorizontalDirection().getOpposite() : Direction.NORTH;

        BlockState state = this.defaultBlockState()
                .setValue(FACING, facing)
                .setValue(HORIZONTAL_FACING, horizontal)
                .setValue(WATERLOGGED, waterlogged);
        return updateState(level, pos, state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return switch (state.getValue(FACING)) {
            case DOWN -> SHAPE_UP;
            case UP -> SHAPE_DOWN;
            case NORTH -> SHAPE_NORTH;
            case SOUTH -> SHAPE_SOUTH;
            case WEST -> SHAPE_WEST;
            case EAST -> SHAPE_EAST;
        };
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor accessor, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            accessor.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(accessor));
        }

        if (!accessor.isClientSide()) {
            BlockState updatedState = updateState(accessor, pos, state);
            if (updatedState != state) {
                return updatedState;
            }
        }

        return super.updateShape(state, direction, neighborState, accessor, pos, neighborPos);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide()) {
            level.scheduleTick(pos, this, 1);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState updatedState = updateState(level, pos, state);
        if (updatedState != state) {
            level.setBlock(pos, updatedState, 3);
        }
    }

    @Override
    public RenderShape getRenderShape(BlockState pState) {
        return RenderShape.MODEL;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return state.getValue(POWER);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (level.isClientSide()) return;

        BlockState updatedState = updateState(level, pos, state);
        if (updatedState != state) {
            level.setBlock(pos, updatedState, 3);
        }
    }

    private int getPowerFromBehind(LevelReader level, BlockPos pos, Direction facing) {
        BlockPos behindPos = pos.relative(facing);
        BlockState behindState = level.getBlockState(behindPos);

        if (!behindState.isSignalSource()) {
            return 0;
        }

        return Mth.clamp(behindState.getSignal(level, behindPos, facing), 0, 15);
    }

    private BlockState updateState(LevelReader level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        int power = getPowerFromBehind(level, pos, facing);
        boolean attached = shouldBeAttached(level, pos, state, power);

        if (state.getValue(POWER) == power && state.getValue(ATTACHED) == attached) {
            return state;
        }
        return state.setValue(POWER, power).setValue(ATTACHED, attached);
    }

    private boolean shouldBeAttached(LevelReader level, BlockPos pos, BlockState state, int mainPower) {
        Direction facing = state.getValue(FACING);
        Direction clockwise = clockwiseOf(state);

        if (mainPower > MAIN_POWER_THRESHOLD) {
            BlockPos neighborPos = pos.relative(clockwise);
            return isAlignedDisplay(level, neighborPos, state) && getPowerFromBehind(level, neighborPos, facing) == 0;
        }

        if (mainPower == 0) {
            BlockPos mainPos = pos.relative(clockwise.getOpposite());
            return isAlignedDisplay(level, mainPos, state) && getPowerFromBehind(level, mainPos, facing) > MAIN_POWER_THRESHOLD;
        }

        return false;
    }

    private static Direction clockwiseOf(BlockState state) {
        Direction facing = state.getValue(FACING);
        return facing.getAxis().isVertical() ? state.getValue(HORIZONTAL_FACING).getCounterClockWise() : facing.getCounterClockWise();
    }

    private static boolean isAlignedDisplay(BlockGetter level, BlockPos pos, BlockState state) {
        BlockState other = level.getBlockState(pos);
        return other.getBlock() instanceof PowerDisplayBlock && other.getValue(FACING) == state.getValue(FACING) && other.getValue(HORIZONTAL_FACING) == state.getValue(HORIZONTAL_FACING);
    }
}
