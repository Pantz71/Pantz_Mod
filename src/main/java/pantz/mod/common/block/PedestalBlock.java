package pantz.mod.common.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.ItemAbilities;
import org.jetbrains.annotations.Nullable;
import pantz.mod.common.block.entity.PedestalBlockEntity;
import pantz.mod.common.utils.PMBlockStateProperties;
import pantz.mod.common.utils.enums.PedestalPart;
import pantz.mod.core.registry.PMSoundEvents;

@SuppressWarnings("deprecation")
public class PedestalBlock extends HorizontalDirectionalBlock implements EntityBlock, SimpleWaterloggedBlock {
    private static final MapCodec<PedestalBlock> CODEC = simpleCodec(PedestalBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty SPINNING = PMBlockStateProperties.SPINNING;
    public static final BooleanProperty DECORATED = PMBlockStateProperties.DECORATED;
    public static final EnumProperty<PedestalPart> PART = PMBlockStateProperties.PART;
    private static final Direction[] VERTICAL = {Direction.DOWN, Direction.UP};

    public static final VoxelShape SHAPE = Shapes.or(
            Block.box(1, 0, 1, 15, 3, 15),
            Block.box(3, 3, 3, 13, 13, 13),
            Block.box(1, 13, 1, 15, 16, 15)
    );

    public static final VoxelShape SHAPE_BOTTOM = Shapes.or(
            Block.box(1, 0, 1, 15, 3, 15),
            Block.box(3, 3, 3, 13, 16, 13)
    );

    public static final VoxelShape SHAPE_MIDDLE = Shapes.or(
            Block.box(3, 0, 3, 13, 16, 13)
    );

    public static final VoxelShape SHAPE_TOP = Shapes.or(
            Block.box(3, 0, 3, 13, 13, 13),
            Block.box(1, 13, 1, 15, 16, 15)
    );

    public PedestalBlock(Properties pProperties) {
        super(pProperties);
        this.registerDefaultState(this.getStateDefinition().any().setValue(FACING, Direction.NORTH).setValue(WATERLOGGED, false).setValue(SPINNING, false).setValue(DECORATED, false).setValue(PART, PedestalPart.NONE));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }


    // placement and state
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED, SPINNING, DECORATED, PART);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();

        BlockState state = this.defaultBlockState()
                .setValue(FACING, ctx.getHorizontalDirection().getOpposite())
                .setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER)
                .setValue(PART, part(level, pos));

        BlockState neighbor = level.getBlockState(pos.below());
        if (!isPedestal(neighbor)) neighbor = level.getBlockState(pos.above());
        if (isPedestal(neighbor)) {
            state = state.setValue(SPINNING, neighbor.getValue(SPINNING))
                    .setValue(DECORATED, neighbor.getValue(DECORATED));
        }
        return state;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        setColumnValue(level, pos, SPINNING, state.getValue(SPINNING));
        setColumnValue(level, pos, DECORATED, state.getValue(DECORATED));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (!level.isClientSide() && (neighborPos.equals(pos.above()) || neighborPos.equals(pos.below()))) {
            PedestalPart part = part(level, pos);
            if (state.getValue(PART) != part) {
                level.setBlock(pos, state.setValue(PART, part), Block.UPDATE_ALL);
            }
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return direction.getAxis() == Direction.Axis.Y
                ? state.setValue(PART, part(level, pos)) : state;
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public boolean hasDynamicShape() {
        return true;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof PedestalBlockEntity pedestal) {
            pedestal.drops();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    public static void updateStateForColumn(Level level, BlockPos startPos, BooleanProperty property, boolean value) {
        if (level.isClientSide()) return;

        BlockPos currentPos = startPos.below();
        while (isPedestal(level.getBlockState(currentPos))) {
            applyStateIfChange(level, currentPos, property, value);
            currentPos = currentPos.below();
        }

        currentPos = startPos.above();
        while (isPedestal(level.getBlockState(currentPos))) {
            applyStateIfChange(level, currentPos, property, value);
            currentPos = currentPos.above();
        }
    }

    private static void applyStateIfChange(Level level, BlockPos pos, BooleanProperty property, boolean value) {
        BlockState state = level.getBlockState(pos);
        if (state.getValue(property) != value) {
            BlockState updated = state.setValue(property, value);
            level.setBlock(pos, updated, 3);
            level.sendBlockUpdated(pos, state, updated, Block.UPDATE_ALL);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof PedestalBlockEntity pedestal)) return InteractionResult.PASS;
        boolean isSneaking = player.isShiftKeyDown();

        if (isSneaking) {
            pedestal.setSpinning(!pedestal.isSpinning());
            level.playSound(null, pos, PMSoundEvents.PEDESTAL_SPIN.get(), SoundSource.BLOCKS, 0.3f, 0.5F);
            level.sendBlockUpdated(pos, state, state, 3);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof PedestalBlockEntity pedestal)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        // shear off carpet
        if (pedestal.hasCarpet() && stack.canPerformAction(ItemAbilities.SHEARS_TRIM)) {
            if (!level.isClientSide()) removeCarpet(level, pos, pedestal, player, hand, stack);
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }

        ItemStack onPedestal = pedestal.getItem();
        if (stack.isEmpty() && onPedestal.isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (!level.isClientSide()) {
            if (stack.isEmpty()) {
                // take item off
                player.setItemInHand(hand, onPedestal);
                pedestal.setItem(ItemStack.EMPTY);
            } else {
                // swap item
                if (!onPedestal.isEmpty() && !player.getInventory().add(onPedestal)) {
                    player.drop(onPedestal, false);
                }
                pedestal.setItem(stack.copyWithCount(1));
                stack.consume(1, player);
            }
            playInteractSound(level, pos);
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }
    // helpers
    private static void removeCarpet(Level level, BlockPos pos, PedestalBlockEntity pedestal, Player player, InteractionHand hand, ItemStack tool) {
        ItemStack carpet = pedestal.getCarpetItem();
        pedestal.removeCarpet();
        Block.popResource(level, pos, carpet);
        setColumnValue(level, pos, DECORATED, false);
        level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 1.0f, 1.0f);
        tool.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
    }

    private static void playInteractSound(Level level, BlockPos pos) {
        RandomSource random = level.getRandom();
        float pitch = (random.nextFloat() - random.nextFloat()) * 1.4f + 2.0f;
        level.playSound(null, pos, PMSoundEvents.PEDESTAL_INTERACT.get(), SoundSource.BLOCKS, 0.2f, pitch);
    }

    public static void setColumnValue(Level level, BlockPos origin, BooleanProperty property, boolean value) {
        if (level.isClientSide()) return;

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (Direction dir : VERTICAL) {
            cursor.set(origin);
            BlockState current;
            while (isPedestal(current = level.getBlockState(cursor))) {
                if (current.getValue(property) != value) {
                    level.setBlockAndUpdate(cursor, current.setValue(property, value));
                }
                cursor.move(dir);
            }
        }
    }

    public static boolean isPedestal(BlockState state) {
        return state.getBlock() instanceof PedestalBlock;
    }

    public static PedestalPart part(BlockGetter level, BlockPos pos) {
        boolean above = isPedestal(level.getBlockState(pos.above()));
        boolean below = isPedestal(level.getBlockState(pos.below()));

        if (above && below) return PedestalPart.MIDDLE;
        if (below) return PedestalPart.TOP;
        if (above) return PedestalPart.BOTTOM;
        return PedestalPart.NONE;
    }

    // power
    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof PedestalBlockEntity pedestal) {
            return pedestal.getPower();
        }
        return 0;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState pState) {
        return true;
    }

    // shape
    @Override
    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return switch (pState.getValue(PART)) {
            case TOP -> SHAPE_TOP;
            case MIDDLE -> SHAPE_MIDDLE;
            case BOTTOM -> SHAPE_BOTTOM;
            case NONE -> SHAPE;
        };
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new PedestalBlockEntity(blockPos, blockState);
    }
}
