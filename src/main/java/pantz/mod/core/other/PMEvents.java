package pantz.mod.core.other;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.LingeringPotionItem;
import net.minecraft.world.item.SplashPotionItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.*;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.Nullable;
import pantz.mod.common.block.ItemStandBlock;
import pantz.mod.common.block.PedestalBlock;
import pantz.mod.common.block.entity.*;
import pantz.mod.common.entity.ai.goal.MoveToFeedingTroughGoal;
import pantz.mod.common.item.AreaDiggerItem;
import pantz.mod.common.item.EntityFilterItem;
import pantz.mod.common.utils.*;
import pantz.mod.common.utils.lockable.ILockable;
import pantz.mod.common.utils.lockable.ILockableBlock;
import pantz.mod.core.PMConfig;
import pantz.mod.core.other.PMDataMaps.CarpetColor;
import pantz.mod.common.world.WardenWorldData;
import pantz.mod.core.PantzMod;
import pantz.mod.core.other.tags.PMBlockTags;
import pantz.mod.core.registry.PMAttributes;
import pantz.mod.core.registry.PMBlockEntityTypes;
import pantz.mod.core.registry.PMSoundEvents;

import java.util.List;
import java.util.UUID;

@EventBusSubscriber(modid = PantzMod.MOD_ID)
public class PMEvents {

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.setProxyable(Capabilities.ItemHandler.BLOCK);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PMBlockEntityTypes.PEDESTAL.get(),
                (be, dir) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PMBlockEntityTypes.ITEM_STAND.get(),
                (be, dir) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, PMBlockEntityTypes.SPRINKLER.get(),
                (be, dir) -> be.getFluidTank());

        registerInventory(event, PMBlockEntityTypes.TRASH_CAN.get());
        registerInventory(event, PMBlockEntityTypes.SAFE.get());
        registerInventory(event, PMBlockEntityTypes.FEEDING_TROUGH.get());
    }

    private static <T extends BlockEntity & Container> void registerInventory(RegisterCapabilitiesEvent event, BlockEntityType<T> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> new InvWrapper(be));
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Pre event) {
        if (!(event.getEntity() instanceof Animal animal) || animal.level().isClientSide()) return;
        CompoundTag data = animal.getPersistentData();

        if (!data.contains(MoveToFeedingTroughGoal.COOLDOWN_TAG)) return;
        int cooldown = data.getInt(MoveToFeedingTroughGoal.COOLDOWN_TAG);

        if (cooldown > 0) {
            data.putInt(MoveToFeedingTroughGoal.COOLDOWN_TAG, cooldown - 1);
        } else {
            data.remove(MoveToFeedingTroughGoal.COOLDOWN_TAG);
        }

    }

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        if (event.getRegistryKey().equals(BuiltInRegistries.CUSTOM_STAT.key())) {
            PMStats.registerStats();
        }
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Animal animal) {
            animal.goalSelector.addGoal(4, new MoveToFeedingTroughGoal(animal, 1.25f, 16));
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(EntityInteract event) {
        if (event.getLevel().isClientSide()) return;

        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof EntityFilterItem filter)
                || !(event.getTarget() instanceof LivingEntity target)
                || !filter.addMobToStack(stack, target.getType())) {
            return;
        }

        Player player = event.getEntity();
        player.swing(event.getHand(), true);
        player.displayClientMessage(Component.translatable("message.pantz_mod.entity.added", target.getType().getDescription()), true);

        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onBlockInteract(RightClickBlock event) {
        Player player = event.getEntity();
        if (event.getHand() != InteractionHand.MAIN_HAND || !player.isShiftKeyDown()) return;

        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);

        if (decoratePedestal(event, level, pos, state, player) || putGlassBoxOn(event, level, pos, state, player)
                || setKey(event, level, pos, state, player)) {
            cancel(event, level);
        }

    }

    @SubscribeEvent
    public static void onLivingHurt(LivingIncomingDamageEvent event) {
        Entity direct = event.getSource().getDirectEntity();
        if (direct instanceof Projectile) {
            event.setAmount(Math.max(0.5F, calculateProjectileDamage(direct, event.getAmount())));
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Warden && event.getSource().getEntity() instanceof ServerPlayer player) {
            WardenWorldData.get(player.serverLevel()).addPlayer(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (event.getProjectile() instanceof ThrownPotion potion) {
            applyPotionToSpikes(potion);
        }
    }
    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        ItemStack stack = player.getMainHandItem();

        if (stack.getItem() instanceof AreaDiggerItem digger
                && areBlocksBroken(player, stack, InteractionHand.MAIN_HAND, event.getPos(), event.getState(),
                event.getLevel(), digger.getAreaMultiplier())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onEnderPearlLands(EntityTeleportEvent.EnderPearl event) {
        ServerPlayer player = event.getPlayer();
        if (EnderporterUtils.redirectTeleport(event.getPearlEntity(), player.serverLevel(), player)) {
            event.setCanceled(true);
        }
    }

    private static boolean putGlassBoxOn(RightClickBlock event, Level level, BlockPos pos, BlockState state, Player player) {
        if (!(state.getBlock() instanceof ItemStandBlock stand) || state.getValue(ItemStandBlock.GLASS)) return false;

        ItemStack held = event.getItemStack();
        if (!stand.isGlass(held)) return false;

        if (!level.isClientSide()) {
            held.consume(1, player);
            level.setBlockAndUpdate(pos, state.setValue(ItemStandBlock.GLASS, true));
            level.playSound(null, pos, PMSoundEvents.ITEM_STAND_ENCASE.get(), SoundSource.BLOCKS);
        }
        return true;
    }

    private static boolean setKey(RightClickBlock event, Level level, BlockPos pos, BlockState state, Player player) {
        if (!(state.getBlock() instanceof ILockableBlock lockableBlock)
                || !(level.getBlockEntity(pos) instanceof ILockable lockable)) {
            return false;
        }

        ItemStack held = event.getItemStack();
        ItemStack storedKey = lockable.getItem();
        UUID owner = lockable.getOwner();

        if (storedKey.isEmpty()) {
            if (owner != null || !lockableBlock.isValidItem(held)) return false;

            if (!level.isClientSide()) {
                lockable.setItem(held, player.getUUID());
                player.displayClientMessage(Component.translatable("message.pantz_mod.set_key", held.getHoverName()), true);
                level.playSound(null, pos, PMSoundEvents.KEY_SET.get(), SoundSource.BLOCKS);
            }
            return true;
        }

        if (owner == null || !held.is(storedKey.getItem())) return false;

        if (!level.isClientSide()) {
            UUID playerId = player.getUUID();
            if (owner.equals(playerId)) {
                lockable.removeItem(playerId);
                player.displayClientMessage(Component.translatable("message.pantz_mod.remove_key"), true);
            } else {
                player.displayClientMessage(Component.translatable("message.pantz_mod.ownership"), true);
            }
        }
        return true;
    }


    private static boolean decoratePedestal(RightClickBlock event, Level level, BlockPos pos, BlockState state, Player player) {
        if (!PedestalBlock.isPedestal(state)
                || !(level.getBlockEntity(pos) instanceof PedestalBlockEntity pedestal)
                || !pedestal.getItem().isEmpty()) {
            return false;
        }

        ItemStack held = event.getItemStack();

        if (!pedestal.hasCarpet()) {
            CarpetColor color = held.getItemHolder().getData(PMDataMaps.CARPET_COLOR);
            if (color == null) return false;

            if (!level.isClientSide()) {
                pedestal.setCarpet(color, held);
                held.consume(1, player);
                playDecorateSound(level, pos);
            }
            return true;
        }

        if (held.isEmpty()) {
            if (!level.isClientSide()) {
                player.getInventory().placeItemBackInInventory(pedestal.getCarpetItem());
                pedestal.removeCarpet();
                playDecorateSound(level, pos);
            }
            return true;
        }
        return false;
    }

    private static void playDecorateSound(Level level, BlockPos pos) {
        level.playSound(null, pos, PMSoundEvents.PEDESTAL_DECORATE.get(), SoundSource.BLOCKS, 1.0f, 1.0f);
    }

    private static boolean isMobAdded(Entity entity, Level level, ItemStack stack, Player player, InteractionHand hand, EntityFilterItem filterItem) {
        if (level.isClientSide()) return false;

        if (entity instanceof LivingEntity && filterItem.addMobToStack(stack, entity.getType())) {
            player.swing(hand, true);
            player.displayClientMessage(Component.translatable("message.pantz_mod.entity.added", entity.getType().getDescription()), true);
            return true;
        }
        return false;
    }

    // TODO: add unique projectile's base damage (eg., part of arrow's damage are determined by shooting weapon)
    private static float calculateProjectileDamage(Entity entity, float baseAmount) {
        if (!(entity instanceof Projectile projectile)) return 0;
        Entity owner = projectile.getOwner();

        if (!(owner instanceof LivingEntity shooter)) return 0;
        AttributeInstance attribute = shooter.getAttribute(PMAttributes.PROJECTILE_BONUS_DAMAGE);

        if (attribute == null) return 0;
        double value = attribute.getValue();

        float modifier;
        Vec3 launchVelocity = projectile.getDeltaMovement().subtract(shooter.getDeltaMovement());
        double speed = launchVelocity.length();
        double motionFactor = Math.min(1.0D, speed / 3.0D);

        if (projectile instanceof AbstractArrow arrow) {
            modifier = value >= 0.0D ? (float) (value * motionFactor) : (float) (value * (1.0D - motionFactor));
            if (arrow.isCritArrow()) modifier *= 1.5F;
        } else {
            modifier = (float) (value * Math.min(1.0D, speed / 1.5D));
        }

        return baseAmount + modifier;
    }

    private static void applyPotionToSpikes(ThrownPotion potion) {
        Level level = potion.level();
        if (level.isClientSide()) return;

        ItemStack stack = potion.getItem();
        if (!(stack.getItem() instanceof SplashPotionItem || stack.getItem() instanceof LingeringPotionItem)) return;

        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents == null || !contents.hasEffects()) return;

        int range = PMConfig.Common.COMMON.thrownPotionAffectedTippingRange.get();
        BlockPos center = potion.blockPosition();
        Iterable<MobEffectInstance> effects = contents.getAllEffects();

        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-range, -range, -range), center.offset(range, range, range))) {
            if (!(level.getBlockEntity(pos) instanceof SpikeBlockEntity spike)) continue;

            for (MobEffectInstance effect : effects) {
                spike.addOrUpgradeEffect(new MobEffectInstance(effect));
            }
            spike.setChanged();
        }
    }

    public static boolean areBlocksBroken(Player player, ItemStack stack, InteractionHand hand, BlockPos pos,
                                          BlockState state, LevelAccessor levelAccessor, int areaMultiplier) {
        if (!(levelAccessor instanceof ServerLevel level)) return false;
        if (!stack.isCorrectToolForDrops(state)) return true;

        int range = PMConfig.Common.COMMON.dugAreaRange.get();
        boolean survival = !player.isCreative();

        for (BlockPos target : AreaDiggerItem.mineArea(level, stack, player, pos, range)) {
            if (target.equals(pos)) continue;

            BlockState targetState = level.getBlockState(target);
            if (targetState.isAir()
                    || targetState.is(PMBlockTags.EXCAVATION_TOOLS_UNDIGGABLE)
                    || !stack.isCorrectToolForDrops(targetState)) {
                continue;
            }
            level.destroyBlock(target, survival);
        }

        if (survival) {
            stack.hurtAndBreak(2 * range * areaMultiplier + 1, player, LivingEntity.getSlotForHand(hand));
        }
        return false;
    }

    private static void cancel(RightClickBlock event, Level level) {
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
        event.setCanceled(true);
        event.setUseBlock(TriState.FALSE);
        event.setUseItem(TriState.FALSE);
    }
}
