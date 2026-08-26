package pantz.mod.client.renderer.be;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.fluids.FluidStack;
import pantz.mod.common.block.SprinklerBlock;
import pantz.mod.common.block.entity.SprinklerBlockEntity;
import pantz.mod.core.other.PMClientEvents;

import java.util.Arrays;
import java.util.List;

public class SprinklerRenderer implements BlockEntityRenderer<SprinklerBlockEntity> {
    public SprinklerRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(SprinklerBlockEntity be, float v, PoseStack stack, MultiBufferSource buffer, int light, int overlay) {
        FluidStack fluidStack = be.getFluidTank().getFluid();
        if (fluidStack.isEmpty()) return;

        int filled = be.getBlockState().getValue(SprinklerBlock.FILLED);
        if (filled <= 0) return;

        IClientFluidTypeExtensions fluidExt = IClientFluidTypeExtensions.of(fluidStack.getFluid());
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(fluidExt.getStillTexture(fluidStack));

        int color = fluidExt.getTintColor(fluidStack);
        float r = ((color >> 16) & 0xFF) / 255.0f;
        float g = ((color >> 8) & 0xFF) / 255.0f;
        float b = (color & 0xFF) / 255.0f;
        float a = ((color >> 24) & 0xFF) / 255.0f;
        if (a == 0f) a = 1.0f;

        BakedModel fluidModel = Minecraft.getInstance().getModelManager().getModel(ModelResourceLocation.standalone(PMClientEvents.SPRINKLER_FILLED[filled - 1]));

        stack.pushPose();

        RenderType renderType = ItemBlockRenderTypes.getRenderType(be.getBlockState(), false);
        VertexConsumer consumer = buffer.getBuffer(renderType);
        RandomSource random = RandomSource.create();

        List<BakedQuad> unculledQuads = fluidModel.getQuads(be.getBlockState(), null, random, ModelData.EMPTY, renderType);
        renderRemappedQuads(stack, consumer, unculledQuads, sprite, r, g, b, a, light, overlay);

        for (Direction direction : Direction.values()) {
            List<BakedQuad> dirQuads = fluidModel.getQuads(be.getBlockState(), direction, random, ModelData.EMPTY, renderType);
            renderRemappedQuads(stack, consumer, dirQuads, sprite, r, g, b, a, light, overlay);
        }

        stack.popPose();
    }

    private void renderRemappedQuads(PoseStack stack, VertexConsumer consumer, List<BakedQuad> quads, TextureAtlasSprite newSprite, float r, float g, float b, float a, int light, int overlay) {
        for (BakedQuad quad : quads) {
            BakedQuad remappedQuad = remapQuadSprite(quad, newSprite);
            consumer.putBulkData(stack.last(), remappedQuad, r, g, b, a, light, overlay);
        }
    }

    private BakedQuad remapQuadSprite(BakedQuad quad, TextureAtlasSprite newSprite) {
        int[] vertices = Arrays.copyOf(quad.getVertices(), quad.getVertices().length);
        TextureAtlasSprite oldSprite = quad.getSprite();

        for (int i = 0; i < 4; i++) {
            int offset = i * 8;
            float u = Float.intBitsToFloat(vertices[offset + 4]);
            float v = Float.intBitsToFloat(vertices[offset + 5]);

            float unmappedU = oldSprite.getUOffset(u);
            float unmappedV = oldSprite.getVOffset(v);

            vertices[offset + 4] = Float.floatToRawIntBits(newSprite.getU(unmappedU));
            vertices[offset + 5] = Float.floatToRawIntBits(newSprite.getV(unmappedV));
        }

        return new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), newSprite, quad.isShade());
    }
}
