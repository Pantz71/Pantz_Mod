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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import pantz.mod.common.block.PedestalBlock;
import pantz.mod.common.block.entity.PedestalBlockEntity;
import pantz.mod.common.utils.enums.PedestalPart;
import pantz.mod.core.other.PMConstant;
import pantz.mod.core.other.tags.PMItemTags;

import java.util.Arrays;
import java.util.List;

public class PedestalRenderer implements BlockEntityRenderer<PedestalBlockEntity> {
    private static final float SPIN_SPEED = 2f;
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

    public void renderCarpet(PedestalBlockEntity be, PoseStack stack, MultiBufferSource buffer, int light, int overlay) {
        if (!be.hasCarpet()) return;
        ResourceLocation carpetTextureLoc = be.getCarpetTexture();
        if (carpetTextureLoc == null) return;
        TextureAtlasSprite carpetSprite = getCarpetSprite(carpetTextureLoc);
        BakedModel carpetModel = Minecraft.getInstance().getModelManager().getModel(ModelResourceLocation.standalone(PMConstant.DECORATE_CARPET));

        stack.pushPose();

        RenderType renderType = ItemBlockRenderTypes.getRenderType(be.getBlockState(), false);
        VertexConsumer consumer = buffer.getBuffer(renderType);
        RandomSource random = RandomSource.create();

        List<BakedQuad> unculledQuads = carpetModel.getQuads(be.getBlockState(), null, random, ModelData.EMPTY, renderType);
        renderRemappedQuads(stack, consumer, unculledQuads, carpetSprite, light, overlay);

        for (Direction direction : Direction.values()) {
            List<BakedQuad> dirQuads = carpetModel.getQuads(be.getBlockState(), direction, random, ModelData.EMPTY, renderType);
            renderRemappedQuads(stack, consumer, dirQuads, carpetSprite, light, overlay);
        }

        stack.popPose();
    }

    public static TextureAtlasSprite getCarpetSprite(ResourceLocation textureLoc) {
        return Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(textureLoc);
    }

    private void renderRemappedQuads(PoseStack stack, VertexConsumer consumer, List<BakedQuad> quads, TextureAtlasSprite newSprite, int light, int overlay) {
        for (BakedQuad quad : quads) {
            consumer.putBulkData(stack.last(), remapQuadSprite(quad, newSprite), 1.0f, 1.0f, 1.0f, 1.0f, light, overlay);
        }
    }

    private BakedQuad remapQuadSprite(BakedQuad quad, TextureAtlasSprite newSprite) {
        int[] vertices = Arrays.copyOf(quad.getVertices(), quad.getVertices().length);
        TextureAtlasSprite oldSprite = quad.getSprite();

        for (int i = 0; i < 4; i++) {
            int offset = i * 8;
            shift(vertices, offset + 4, oldSprite, newSprite);
        }

        return new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), newSprite, quad.isShade());
    }

    private static void shift(int[] vertices, int index, TextureAtlasSprite oldSprite, TextureAtlasSprite newSprite) {
        vertices[index] = Float.floatToRawIntBits(newSprite.getU(oldSprite.getUOffset(Float.intBitsToFloat(vertices[index]))));
        vertices[index + 1] = Float.floatToRawIntBits(newSprite.getV(oldSprite.getVOffset(Float.intBitsToFloat(vertices[index + 1]))));
    }
}
