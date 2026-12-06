package pantz.mod.client.renderer.be;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;
import pantz.mod.common.block.PedestalBlock;
import pantz.mod.common.block.entity.PedestalBlockEntity;
import pantz.mod.common.utils.enums.PedestalPart;
import pantz.mod.core.other.PMConstant;
import pantz.mod.core.other.tags.PMItemTags;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

public class PedestalRenderer implements BlockEntityRenderer<PedestalBlockEntity> {
    private static final float SPIN_SPEED = 2f;
    private static final RandomSource RANDOM = RandomSource.create(42L);
    public static final ModelResourceLocation CARPET_MODEL = ModelResourceLocation.standalone(PMConstant.DECORATE_CARPET);

    private final ItemRenderer itemRenderer;

    public PedestalRenderer(BlockEntityRendererProvider.Context ctx) {
        this.itemRenderer = ctx.getItemRenderer();
    }

    private static boolean canRender(BlockState state) {
        if (!state.hasProperty(PedestalBlock.PART)) return true;
        PedestalPart part = state.getValue(PedestalBlock.PART);
        return part == PedestalPart.TOP || part == PedestalPart.NONE;
    }

    @Override
    public void render(PedestalBlockEntity be, float partialTicks, PoseStack stack, MultiBufferSource buffer, int light, int overlay) {
        BlockState state = be.getBlockState();
        if (!canRender(state)) return;

        renderCarpet(be, stack, buffer, light, overlay);
        ItemStack item = be.getItem();
        if (item.isEmpty()) return;

        boolean isTool = item.is(PMItemTags.TOOLS);
        boolean isWeapon = item.is(PMItemTags.WEAPONS);
        boolean spinning = be.isSpinning();

        float yOffset = spinning ? 1.3125f : isWeapon ? 1.25f : isTool ? 1.125f : 1.3125f;

        stack.pushPose();

        stack.translate(0.5f, yOffset, 0.5f);
        stack.scale(0.5f, 0.5f, 0.5f);
        if (spinning) {
            float spin = (Util.getMillis() / 20f) % 360f;
            stack.mulPose(Axis.YP.rotationDegrees(spin * SPIN_SPEED));
        } else {
            switch (be.getBlockState().getValue(PedestalBlock.FACING)) {
                case SOUTH -> stack.mulPose(Axis.YN.rotationDegrees(180));
                case EAST -> stack.mulPose(Axis.YN.rotationDegrees(90));
                case WEST -> stack.mulPose(Axis.YP.rotationDegrees(90));
                default -> {}
            }
            if (isWeapon) {
                stack.mulPose(Axis.ZP.rotationDegrees(135));
                stack.scale(2, 2, 2);
            }
        }

        this.itemRenderer.renderStatic(item, ItemDisplayContext.FIXED, light, overlay, stack, buffer, be.getLevel(), (int)be.getBlockPos().asLong());
        stack.popPose();
    }

    private static void renderCarpet(PedestalBlockEntity be, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay) {
        ResourceLocation topId = be.getCarpetTop();
        ResourceLocation sideId = be.getCarpetSide();
        if (topId == null || sideId == null) return;

        Minecraft mc = Minecraft.getInstance();
        BakedModel model = mc.getModelManager().getModel(CARPET_MODEL);
        if (model == mc.getModelManager().getMissingModel()) return;

        Function<ResourceLocation, TextureAtlasSprite> atlas = mc.getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
        TextureAtlasSprite top = atlas.apply(topId);
        TextureAtlasSprite side = atlas.apply(sideId);

        BlockState state = be.getBlockState();
        Level level = be.getLevel();
        VertexConsumer consumer = buffer.getBuffer(RenderType.cutout());
        PoseStack.Pose pose = poseStack.last();

        for (Direction dir : Direction.values()) {
            emit(model, state, dir, level, consumer, pose, top, side, light, overlay);
        }
        emit(model, state, null, level, consumer, pose, top, side, light, overlay);
    }

    private static void emit(BakedModel model, BlockState state, @Nullable Direction face, @Nullable Level level, VertexConsumer consumer, PoseStack.Pose pose, TextureAtlasSprite top, TextureAtlasSprite side, int light, int overlay) {
        RANDOM.setSeed(42L);
        for (BakedQuad quad : model.getQuads(state, face, RANDOM, ModelData.EMPTY, RenderType.cutout())) {
            Direction dir = quad.getDirection();
            TextureAtlasSprite target = dir.getAxis() == Direction.Axis.Y ? top : side;
            float shade = level != null ? level.getShade(dir, quad.isShade()) : 1.0f;
            putRemapped(consumer, pose, quad, target, shade, light, overlay);
        }
    }

    private static void putRemapped(VertexConsumer consumer, PoseStack.Pose pose, BakedQuad quad, TextureAtlasSprite target, float shade, int light, int overlay) {
        TextureAtlasSprite source = quad.getSprite();
        float sourceU0 = source.getU0(),            sourceV0 = source.getV0();
        float sourceU1 = source.getU1() - sourceU0, sourceV1 = source.getV1() - sourceV0;
        float targetU0 = target.getU0(),            targetV0 = target.getV0();
        float targetU1 = target.getU1() - targetU0, targetV1 = target.getV1() - targetV0;

        int[] data = quad.getVertices();
        Vec3i normal = quad.getDirection().getNormal();

        for (int i = 0; i < 4; i++) {
            int o = i * 8;
            float u = targetU0 + (Float.intBitsToFloat(data[o + 4]) - sourceU0) / sourceU1 * targetU1;
            float v = targetV0 + (Float.intBitsToFloat(data[o + 5]) - sourceV0) / sourceV1 * targetV1;

            consumer.addVertex(pose, Float.intBitsToFloat(data[o]), Float.intBitsToFloat(data[o + 1]), Float.intBitsToFloat(data[o + 2]))
                    .setColor(shade, shade, shade, 1.0f)
                    .setUv(u, v)
                    .setOverlay(overlay)
                    .setLight(light)
                    .setNormal(pose, normal.getX(), normal.getY(), normal.getZ());
        }
    }
}
