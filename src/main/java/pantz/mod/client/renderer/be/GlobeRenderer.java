package pantz.mod.client.renderer.be;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.client.model.data.ModelData;
import pantz.mod.common.block.GlobeBlock;
import pantz.mod.common.block.entity.GlobeBlockEntity;
import pantz.mod.common.utils.globe.GlobeModelData;
import pantz.mod.common.utils.globe.GlobeModelRegistry;

import java.util.List;

public class GlobeRenderer implements BlockEntityRenderer<GlobeBlockEntity> {
    public GlobeRenderer(BlockEntityRendererProvider.Context ctx) {
    }

    @Override
    public void render(GlobeBlockEntity be, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay) {
        GlobeModelData modelData = GlobeModelRegistry.get(be.getGlobeType());
        if (modelData == null || modelData.globeModel() == null) {
            return;
        }

        ModelManager manager = Minecraft.getInstance().getModelManager();
        BakedModel globeModel = manager.getModel(ModelResourceLocation.standalone(modelData.globeModel()));
        if (globeModel == manager.getMissingModel()) {
            return;
        }

        poseStack.pushPose();

        Direction facing = be.getBlockState().getValue(GlobeBlock.FACING);
        rotateDirection(poseStack, facing);

        poseStack.translate(0.0, modelData.globeRenderingHeight(), 0.0);
        poseStack.translate(0.5, 0.5, 0.5);

        float rot = be.getRotation(partialTicks);
        poseStack.mulPose(Axis.YP.rotationDegrees(rot));

        poseStack.translate(-0.5, -0.5, -0.5);

        boolean glow = be.isGlow();
        int renderLight = glow ? LightTexture.FULL_BRIGHT : light;
        RenderType renderType = RenderType.cutout();
        VertexConsumer consumer = buffer.getBuffer(renderType);

        RandomSource random = RandomSource.create(42L);
        PoseStack.Pose pose = poseStack.last();

        for (Direction dir : Direction.values()) {
            quads(consumer, pose, globeModel, be, dir, random, renderType, renderLight, overlay);
        }
        quads(consumer, pose, globeModel, be, null, random, renderType, renderLight, overlay);

        poseStack.popPose();
    }

    private void rotateDirection(PoseStack poseStack, Direction facing) {
        poseStack.translate(0.5, 0.5, 0.5);
        switch (facing) {
            case NORTH -> poseStack.translate(0, 0, -0.0625);
            case SOUTH -> {
                poseStack.translate(0, 0, 0.0625);
                poseStack.mulPose(Axis.YP.rotationDegrees(180f));
            }
            case EAST -> {
                poseStack.translate(0.0625, 0, 0);
                poseStack.mulPose(Axis.YP.rotationDegrees(270f));
            }
            case WEST -> {
                poseStack.translate(-0.0625, 0, 0);
                poseStack.mulPose(Axis.YP.rotationDegrees(90f));
            }
            default -> {}
        }
        poseStack.translate(-0.5, -0.5, -0.5);
    }

    private static void quads(VertexConsumer consumer, PoseStack.Pose pose, BakedModel model, GlobeBlockEntity be, Direction side, RandomSource random, RenderType renderType, int light, int overlay) {
        List<BakedQuad> quads = model.getQuads(be.getBlockState(), side, random, ModelData.EMPTY, renderType);
        if (quads.isEmpty()) {
            quads = model.getQuads(be.getBlockState(), side, random, ModelData.EMPTY, null);
        }
        for (BakedQuad quad : quads) {
            float shade = be.getLevel() != null ? be.getLevel().getShade(quad.getDirection(), quad.isShade()) : 1.0f;
            consumer.putBulkData(pose, quad, shade, shade, shade, 1.0f, light, overlay);
        }
    }

    @Override
    public boolean shouldRenderOffScreen(GlobeBlockEntity blockEntity) {
        return true;
    }
}
