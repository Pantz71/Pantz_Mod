package pantz.mod.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import pantz.mod.core.registry.PMParticleTypes;
import pantz.mod.core.registry.PMSoundEvents;

import javax.annotation.Nullable;

public class EnderporterBlock extends Block {
    public static final IntegerProperty CHARGE = BlockStateProperties.RESPAWN_ANCHOR_CHARGES;

    public EnderporterBlock(Properties pProperties) {
        super(pProperties);
        this.registerDefaultState(this.getStateDefinition().any().setValue(CHARGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CHARGE);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (isFuel(stack) && canBeCharged(state)) {
            charge(player, level, pos, state);
            stack.consume(1, player);
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        return hand == InteractionHand.MAIN_HAND && isFuel(player.getItemInHand(InteractionHand.OFF_HAND)) && canBeCharged(state) ? ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    private static boolean isFuel(ItemStack stack) {
        return stack.is(Items.END_STONE);
    }

    private static boolean canBeCharged(BlockState state) {
        return state.getValue(CHARGE) < 4;
    }

    public static void charge(@Nullable Entity entity, Level level, BlockPos pos, BlockState state) {
        BlockState blockstate = state.setValue(CHARGE, state.getValue(CHARGE) + 1);
        level.setBlock(pos, blockstate, 3);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(entity, blockstate));
        level.playSound(null, (double)pos.getX() + (double)0.5F, (double)pos.getY() + (double)0.5F, (double)pos.getZ() + (double)0.5F, PMSoundEvents.ENDERPORTER_CHARGE, SoundSource.BLOCKS, 1.0F, 1.0F);
    }


    public static int getScaledChargeLevel(BlockState state, int scale) {
        return Mth.floor((float)(state.getValue(CHARGE)) / 4.0F * (float)scale);
    }

    @Override
    protected int getAnalogOutputSignal(BlockState blockState, Level level, BlockPos pos) {
        return getScaledChargeLevel(blockState, 15);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(CHARGE) != 0) {
            double d0 = (double)pos.getX() + (double)0.5F + ((double)0.5F - random.nextDouble());
            double d1 = (double)pos.getY() + (double)1.0F;
            double d2 = (double)pos.getZ() + (double)0.5F + ((double)0.5F - random.nextDouble());
            double d3 = (double)random.nextFloat() * 0.04;
            level.addParticle(PMParticleTypes.END_SPARKLE.get(), d0, d1, d2, 0.0F, d3, 0.0F);
        }
    }

}
