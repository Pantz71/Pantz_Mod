package pantz.mod.core.other;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import pantz.mod.client.model.DynamicGlobeItemModel;
import pantz.mod.client.model.GlobeBakedModelCache;
import pantz.mod.client.renderer.be.*;
import pantz.mod.common.block.GlobeBlock;
import pantz.mod.common.item.AreaDiggerItem;
import pantz.mod.common.network.C2SDrinkSatchelPotionPacket;
import pantz.mod.common.utils.globe.GlobeModelRegistry;
import pantz.mod.core.PMConfig;
import pantz.mod.core.PantzMod;
import pantz.mod.core.other.tags.PMBlockTags;
import pantz.mod.core.registry.*;

import java.util.*;

@EventBusSubscriber(modid = PantzMod.MOD_ID, value = Dist.CLIENT)
public class PMClientEvents {
    private static final String[] PRIORITIES = { "copper", "exposed", "weathered", "oxidized" };
    public static final ResourceLocation[] SPRINKLER_FILLED = new ResourceLocation[] {PMConstant.SPRINKLER_FILLED_1, PMConstant.SPRINKLER_FILLED_2, PMConstant.SPRINKLER_FILLED_3, PMConstant.SPRINKLER_FILLED_4};

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(PMBlockEntityTypes.PEDESTAL.get(), PedestalRenderer::new);
        event.registerBlockEntityRenderer(PMBlockEntityTypes.ENTITY_DETECTOR.get(), EntityDetectorRenderer::new);
        event.registerBlockEntityRenderer(PMBlockEntityTypes.GLOBE.get(), GlobeRenderer::new);
        event.registerBlockEntityRenderer(PMBlockEntityTypes.ITEM_STAND.get(), ItemStandRenderer::new);
        event.registerBlockEntityRenderer(PMBlockEntityTypes.SPRINKLER.get(), SprinklerRenderer::new);

        event.registerEntityRenderer(PMEntityTypes.DYNAMITE.get(), ThrownItemRenderer::new);
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ModelResourceLocation, BakedModel> models = event.getModels();

        for (Block block : BuiltInRegistries.BLOCK) {
            if (!(block instanceof GlobeBlock)) continue;

            ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(block.asItem());
            models.computeIfPresent(ModelResourceLocation.inventory(itemId), (id, existing) -> new DynamicGlobeItemModel(existing));
        }
    }

    @SubscribeEvent
    public static void onRegisterClientReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new GlobeModelRegistry());
        event.registerReloadListener((ResourceManagerReloadListener) manager -> GlobeBakedModelCache.clearCache());
    }

    @SubscribeEvent
    public static void onRegisterAdditional(ModelEvent.RegisterAdditional event) {
        Set<ResourceLocation> standaloneModels = new LinkedHashSet<>();

        Collections.addAll(standaloneModels, SPRINKLER_FILLED);
        standaloneModels.add(PMConstant.DECORATE_CARPET);

        standaloneModels.add(PantzMod.location("block/normal_stand"));
        standaloneModels.add(PantzMod.location("block/normal_globe"));
        standaloneModels.addAll(GlobeModelRegistry.readReferencedModels(Minecraft.getInstance().getResourceManager()));

        standaloneModels.forEach(model -> event.register(ModelResourceLocation.standalone(model)));
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(PMKeybinds.DRINK_SATCHEL_POTION);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        spawnWaxParticles(minecraft);
        drinkSatchelPotion(minecraft);
    }

    @SubscribeEvent
    public static void onBlockHighlight(RenderHighlightEvent.Block event) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;
        ItemStack held = player.getMainHandItem();

        if (!(held.getItem() instanceof AreaDiggerItem diggerItem)) return;
        BlockPos blockPos = event.getTarget().getBlockPos();
        event.setCanceled(true);

        Direction direction = event.getTarget().getDirection();
        renderHighlight(blockPos, direction, event.getPoseStack(), event.getMultiBufferSource(), diggerItem.getAreaMultiplier());
    }

    private static void renderHighlight(BlockPos center, Direction face, PoseStack poseStack, MultiBufferSource bufferSource, int areaMultiplier) {
        Minecraft minecraft = Minecraft.getInstance();
        Vec3 camera = minecraft.gameRenderer.getMainCamera().getPosition();
        VertexConsumer buffer = bufferSource.getBuffer(RenderType.lines());

        Vec3i uVec = face.getAxis() == Direction.Axis.Y ? Direction.EAST.getNormal() : Direction.UP.getNormal();
        Vec3i vVec = face.getNormal().cross(uVec);

        Player player = minecraft.player;
        if (player == null) return;

        int range = player.isShiftKeyDown() ? 0 : PMConfig.Common.COMMON.dugAreaRange.get() * areaMultiplier;
        for (int u = -range; u <= range; u++) {
            for (int v = -range; v <= range; v++) {
                BlockPos targetPos = center.offset(uVec.getX() * u, uVec.getY() * u, uVec.getZ() * u)
                        .offset(vVec.getX() * v, vVec.getY() * v, vVec.getZ() * v);

                double minX = targetPos.getX() - camera.x;
                double minY = targetPos.getY() - camera.y;
                double minZ = targetPos.getZ() - camera.z;

                LevelRenderer.renderLineBox(poseStack, buffer, minX, minY, minZ, minX + 1.0, minY + 1.0, minZ + 1.0, 1.0F, 1.0F, 1.0F, 1.0F);
            }
        }
    }

    // TODO: makes matched blocks config-driven
    private static void spawnWaxParticles(Minecraft mc) {
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        if (player == null || level == null || mc.isPaused()) return;

        int cooldown = 5;
        long particleCounter = level.getGameTime();
        if (particleCounter % cooldown != 0) return;

        ItemStack deserializerStack = getHeldDeserializer(player);
        if (deserializerStack.isEmpty()) {
            resetDeserializer(player);
            return;
        }

        BlockPos center = player.blockPosition();
        int range = PMConfig.Common.COMMON.waxedBlocksDetectionRange.get();

        List<BlockPos> priority = new ArrayList<>();
        List<BlockPos> normal = new ArrayList<>();

        BlockPos.betweenClosedStream(center.offset(-range, -range, -range), center.offset(range, range, range))
                .forEach(pos -> {
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir() || state.is(PMBlockTags.NON_WAXED_BLOCKS)) return;
                    ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
                    String path = id.getPath();

                    if (!path.startsWith("waxed_")) return;
                    (containsAny(path) ? priority : normal).add(pos);
                });

        List<BlockPos> targets = priority.isEmpty() ? normal : concat(priority, normal);
        deserializerStack.set(PMDataComponents.WAX_LEVEL.get(), calculateWaxLevel(targets.size(), range));
        targets.forEach(pos -> spawnParticles(level, pos));
    }

    public static float calculateWaxLevel(int blockCount, int range) {
        if (blockCount == 0) return 0.0F;

        double totalBlocks = Math.pow((2 * range + 1), 3);
        float blocksForMaxLevel = (float) Math.round(totalBlocks - 0.6 * totalBlocks);
        float percentage = blockCount / blocksForMaxLevel;

        float clamped = Mth.clamp(percentage, 0.2F, 1.0F);
        return (float) Math.floor(clamped / 0.2F) * 0.2F;
    }

    private static void spawnParticles(ClientLevel level, BlockPos pos) {
        RandomSource random = level.getRandom();
        double spread = 0.6;

        double[] blockpos = { pos.getX(), pos.getY(), pos.getZ() };

        for (int i = 0; i < 6; i++) {
            int face = random.nextInt(6);
            int targetAxis = face >> 1;
            double side = (face & 1) == 0 ? -0.1 : 1.1;
            double randomSpread = (random.nextDouble() - 0.5) * spread;

            double[] coordinates = new double[3];
            for (int axis = 0; axis < 3; axis++) {
                if (axis == targetAxis) {
                    coordinates[axis] = blockpos[axis] + side;
                } else {
                    coordinates[axis] = blockpos[axis] + 0.5 + randomSpread;
                }
            }


            level.addParticle(ParticleTypes.WAX_ON, coordinates[0], coordinates[1], coordinates[2], 0.0, 0.05, 0.0);
        }
    }

    private static void resetDeserializer(LocalPlayer player) {
        for (ItemStack stack : player.getInventory().items) {
            if (!stack.is(PMItems.HONEY_DESERIALIZER.get())) continue;
            Float currentLevel = stack.get(PMDataComponents.WAX_LEVEL.get());

            if (currentLevel == null || currentLevel < 0.0F) continue;
            stack.set(PMDataComponents.WAX_LEVEL.get(), 0.0F);
        }
    }

    private static ItemStack getHeldDeserializer(LocalPlayer player) {
        ItemStack mainHand = player.getMainHandItem();
        if (mainHand.is(PMItems.HONEY_DESERIALIZER.get())) return mainHand;

        ItemStack offHand = player.getOffhandItem();
        if (offHand.is(PMItems.HONEY_DESERIALIZER.get())) return offHand;
        return ItemStack.EMPTY;
    }

    private static List<BlockPos> concat(List<BlockPos> a, List<BlockPos> b) {
        List<BlockPos> out = new ArrayList<>(a.size() + b.size());
        out.addAll(a);
        out.addAll(b);
        return out;
    }

    private static boolean containsAny(String string) {
        for (String name : PRIORITIES) {
            if (string.contains(name)) {
                return true;
            }
        }
        return false;
    }

    private static void drinkSatchelPotion(Minecraft minecraft) {
        if (minecraft.screen != null || minecraft.player == null) return;
        while (PMKeybinds.DRINK_SATCHEL_POTION.consumeClick()) {
            PMNetwork.sendToServer(new C2SDrinkSatchelPotionPacket());
        }

    }
}
