package pantz.mod.core.other;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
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
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PMBlockEntityTypes.TRASH_CAN.get(),
                (be, dir) -> new InvWrapper(be));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PMBlockEntityTypes.SAFE.get(),
                (be, dir) -> new InvWrapper(be));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PMBlockEntityTypes.FEEDING_TROUGH.get(),
                (be, dir) -> new InvWrapper(be));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, PMBlockEntityTypes.SPRINKLER.get(),
                (be, dir) -> be.getFluidTank());
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Pre event) {
        if (!(event.getEntity() instanceof Animal animal) || animal.level().isClientSide()) return;
        CompoundTag persistentData = animal.getPersistentData();

        if (!persistentData.contains(MoveToFeedingTroughGoal.COOLDOWN_TAG)) return;
        int currentCooldown = persistentData.getInt(MoveToFeedingTroughGoal.COOLDOWN_TAG);

        if (currentCooldown > 0) {
            persistentData.putInt(MoveToFeedingTroughGoal.COOLDOWN_TAG, currentCooldown - 1);
        } else {
            persistentData.remove(MoveToFeedingTroughGoal.COOLDOWN_TAG);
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
        Player player = event.getEntity();
        Level level = player.level();
        ItemStack stack = player.getItemInHand(event.getHand());
        Entity entity = event.getEntity();
        InteractionHand hand = event.getHand();

        if (stack.getItem() instanceof EntityFilterItem filterItem) {
            if (!isMobAdded(entity, level, stack, player, hand, filterItem)) return;

            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    @SubscribeEvent
    public static void onBlockInteract(RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;

        Player player = event.getEntity();
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        InteractionHand hand = event.getHand();
        BlockState state = level.getBlockState(pos);

        if (!player.isShiftKeyDown()) return;

        decoratePedestal(event, level, pos, state, player, hand);
        setKey(event, player, level, pos, hand);
        putGlassBoxOn(event, level, pos, state, player, hand);
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingIncomingDamageEvent event) {
        Entity sourceEntity = event.getSource().getDirectEntity();

        event.setAmount(Math.max(0.5F, calculateProjectileDamage(sourceEntity, event.getAmount())));
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Warden)) return;
        if (!(event.getSource().getEntity() instanceof Player player)) return;

        Level level = player.level();
        if (level.isClientSide()) return;

        WardenWorldData data = WardenWorldData.get(level);
        data.addPlayer(player.getUUID());
    }

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        onThrownPotionHit(event.getProjectile());
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.isCanceled()) return;

        Player player = event.getPlayer();
        ItemStack stack = player.getMainHandItem();LevelAccessor level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = event.getState();
        InteractionHand hand = player.getUsedItemHand();

        if (stack.getItem() instanceof AreaDiggerItem diggerItem) {
            event.setCanceled(areBlocksBroken(player, stack, hand, pos, state, level, diggerItem.getAreaMultiplier()));
        }

    }

    @SubscribeEvent
    public static void onEnderPearlLands(EntityTeleportEvent.EnderPearl event) {
        ThrownEnderpearl pearl = event.getPearlEntity();
        ServerPlayer player = event.getPlayer();
        ServerLevel level = player.serverLevel();

        boolean teleported = EnderporterUtils.redirectTeleport(pearl, level, player);
        if (teleported) {
            event.setCanceled(true);
        }
    }

    private static void putGlassBoxOn(RightClickBlock event, Level level, BlockPos pos, BlockState state, Player player, InteractionHand hand) {
        if (!(state.getBlock() instanceof ItemStandBlock itemStand)) return;
        ItemStack stack = player.getItemInHand(hand);

        if (player.isShiftKeyDown() && itemStand.isGlass(stack) && !state.getValue(ItemStandBlock.GLASS) && !level.isClientSide()) {
            player.swing(hand);
            stack.consume(1, player);
            level.setBlockAndUpdate(pos, state.setValue(ItemStandBlock.GLASS, true));
            level.playSound(null, pos, PMSoundEvents.ITEM_STAND_ENCASE.get(), SoundSource.BLOCKS);
            cancel(event);
        }
    }

    private static void setKey(RightClickBlock event, Player player, Level level, BlockPos pos, InteractionHand hand) {
        if (!(level.getBlockEntity(pos) instanceof ILockable lockable)) return;
        if (!(level.getBlockState(pos).getBlock() instanceof ILockableBlock lockableBlock)) return;

        ItemStack stack = player.getItemInHand(hand);

        ItemStack storedKey = lockable.getItem();
        UUID playerId = player.getUUID();
        UUID owner = lockable.getOwner();

        if (storedKey.isEmpty() && lockableBlock.isValidItem(stack) && owner == null) {
            lockable.setItem(stack, playerId);
            player.displayClientMessage(Component.translatable("message.pantz_mod.set_key", stack.getHoverName()), true);
            level.playSound(null, pos, PMSoundEvents.KEY_SET.get(), SoundSource.BLOCKS);
            player.swing(hand);
            cancel(event);
        } else if (!storedKey.isEmpty() && stack.is(storedKey.getItem()) && owner != null) {
            if (!owner.equals(playerId)) {
                player.displayClientMessage(Component.translatable("message.pantz_mod.ownership"), true);
            } else {
                lockable.removeItem(playerId);
                player.displayClientMessage(Component.translatable("message.pantz_mod.remove_key"), true);
            }
            player.swing(hand);
            cancel(event);
        }

    }

    private static void decoratePedestal(RightClickBlock event, Level level, BlockPos pos, BlockState state, Player player, InteractionHand hand) {
        if (!(state.getBlock() instanceof PedestalBlock) ||
                !(level.getBlockEntity(pos) instanceof PedestalBlockEntity pedestal)) return;

        if (!pedestal.getItem().isEmpty()) return;

        ItemStack stack = player.getItemInHand(hand);
        CarpetColor carpetColor = stack.getItemHolder().getData(PMDataMaps.CARPET_COLOR);

        if (carpetColor != null && !pedestal.hasCarpet()) {
            updateCarpet(event, level, pos, pedestal, carpetColor, player, stack, stack, true);
            level.setBlockAndUpdate(pos, state.setValue(PedestalBlock.DECORATED, true));
            return;
        }

        if (stack.isEmpty() && player.isShiftKeyDown() && pedestal.hasCarpet()) {
            ItemStack carpetStack = pedestal.getCarpetItem();

            if (!player.getInventory().add(carpetStack)) {
                player.drop(carpetStack, false);
            }

            level.setBlockAndUpdate(pos, state.setValue(PedestalBlock.DECORATED, false));
            updateCarpet(event, level, pos, pedestal, null, player, ItemStack.EMPTY, stack, false);
        }
    }

    private static void updateCarpet(RightClickBlock event, Level level, BlockPos pos, PedestalBlockEntity pedestal, @Nullable CarpetColor color, Player player, ItemStack stack, ItemStack held, boolean shrink) {
        player.swing(event.getHand());
        if (!level.isClientSide()) {
            pedestal.setCarpet(color, stack);
            level.playSound(null, pos, PMSoundEvents.PEDESTAL_DECORATE.get(), SoundSource.BLOCKS, 1.0f, 1.0f);
            if (shrink) held.consume(1, player);

        }
        cancel(event);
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

    private static void onThrownPotionHit(Projectile projectile) {
        if (!(projectile instanceof ThrownPotion potion)) return;

        Level level = potion.level();
        if (level.isClientSide()) return;

        ItemStack stack = potion.getItem();
        if (!(stack.getItem() instanceof SplashPotionItem) && !(stack.getItem() instanceof LingeringPotionItem)) return;

        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents == null || !contents.hasEffects()) return;

        BlockPos center = potion.blockPosition();

        int distance = PMConfig.Common.COMMON.thrownPotionAffectedTippingRange.get();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-distance, -distance, -distance), center.offset(distance, distance, distance))) {
            if (!(level.getBlockEntity(pos) instanceof SpikeBlockEntity spike)) continue;

            for (MobEffectInstance effect : contents.getAllEffects()) {
                spike.addOrUpgradeEffect(new MobEffectInstance(effect));
            }

            spike.setChanged();
        }
    }

    public static boolean areBlocksBroken(Player player, ItemStack stack, InteractionHand hand, BlockPos pos, BlockState state, LevelAccessor levelAccessor, int areaMultiplier) {
        if (!(levelAccessor instanceof ServerLevel level)) return false;

        if (!stack.isCorrectToolForDrops(state)) return true;

        int range = PMConfig.Common.COMMON.dugAreaRange.get();
        List<BlockPos> blocks = AreaDiggerItem.mineArea(level, stack, player, pos, range);
        for (BlockPos blockPos : blocks) {
            BlockState blockState = level.getBlockState(blockPos);

            if (blockPos.equals(pos)) continue;
            if (blockState.is(PMBlockTags.EXCAVATION_TOOLS_UNDIGGABLE)) continue;
            if (blockState.isAir() || !stack.isCorrectToolForDrops(blockState)) continue;

            level.destroyBlock(blockPos, !player.isCreative());
        }

        if (!player.isCreative()) {
            stack.hurtAndBreak(2 * range * areaMultiplier + 1, player, LivingEntity.getSlotForHand(hand));
        }

        return false;
    }

    private static void cancel(RightClickBlock event) {
        event.setCanceled(true);
        event.setUseBlock(TriState.FALSE);
        event.setUseItem(TriState.FALSE);
    }
}
