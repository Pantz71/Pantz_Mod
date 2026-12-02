package pantz.mod.client.model;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;
import pantz.mod.common.utils.globe.GlobeModelData;
import pantz.mod.common.utils.globe.GlobeModelRegistry;
import pantz.mod.core.PantzMod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GlobeBakedModelCache {
    private static final Map<ResourceLocation, BakedModel> CACHE = new HashMap<>();
    private static final float OFFSET = -0.0625f;
    private static final int VERTEX_SIZE = 8;
    private static final Direction[] SIDES = Direction.values();
    private static final int UNCULLED = SIDES.length;

    private GlobeBakedModelCache() {
    }

    public static void clearCache() {
        CACHE.clear();
    }

    public static BakedModel getOrBake(ResourceLocation globeType, BakedModel fallback) {
        BakedModel model = CACHE.get(globeType);
        if (model == null) {
            model = bake(globeType, fallback);
            CACHE.put(globeType, model);
        }
        return model;
    }

    private static BakedModel bake(ResourceLocation globeType, BakedModel fallback) {
        GlobeModelData data = GlobeModelRegistry.get(globeType);
        if (data == null || !data.useDynamicItemModel()) {
            return fallback;
        }

        BakedModel stand = loadStandalone(data.standModel(), "stand", globeType);
        BakedModel globe = loadStandalone(data.globeModel(), "globe", globeType);
        if (stand == null && globe == null) {
            return fallback;
        }

        return new CompositeBakedModel(stand, globe, data.globeRenderingHeight(), fallback);
    }

    private static @Nullable BakedModel loadStandalone(@Nullable ResourceLocation modelId, String role, ResourceLocation globeType) {
        if (modelId == null) {
            return null;
        }

        ModelManager manager = Minecraft.getInstance().getModelManager();
        BakedModel model = manager.getModel(ModelResourceLocation.standalone(modelId));
        if (model == manager.getMissingModel()) {
            PantzMod.LOGGER.warn("Missing standalone {} model {} for globe type {}", role, modelId, globeType);
            return null;
        }
        return model;
    }

    private static BakedQuad translate(BakedQuad quad, float dy, float dz) {
        int[] vertices = quad.getVertices().clone();

        for (int vertex = 0; vertex + 2 < vertices.length; vertex += VERTEX_SIZE) {
            shift(vertices, vertex + 1, dy);
            shift(vertices, vertex + 2, dz);
        }

        return new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade(), quad.hasAmbientOcclusion());
    }

    private static void shift(int[] vertices, int index, float delta) {
        vertices[index] = Float.floatToRawIntBits(Float.intBitsToFloat(vertices[index]) + delta);
    }

    private static final class CompositeBakedModel implements BakedModel {
        private final @Nullable BakedModel stand;
        private final @Nullable BakedModel globe;
        private final float globeHeight;
        private final ItemTransforms transforms;
        private final List<List<BakedQuad>> itemQuads;

        CompositeBakedModel(@Nullable BakedModel stand, @Nullable BakedModel globe, float globeHeight, BakedModel fallback) {
            this.stand = stand;
            this.globe = globe;
            this.globeHeight = globeHeight;
            this.transforms = stand != null && stand.getTransforms() != ItemTransforms.NO_TRANSFORMS ? stand.getTransforms() : fallback.getTransforms();

            List<List<BakedQuad>> table = new ArrayList<>(SIDES.length + 1);
            for (Direction side : SIDES) {
                table.add(List.copyOf(mergeQuads(side, null)));
            }
            table.add(List.copyOf(mergeQuads(null, null)));
            this.itemQuads = List.copyOf(table);
        }

        private List<BakedQuad> mergeQuads(@Nullable Direction side, @Nullable RenderType renderType) {
            List<BakedQuad> merged = new ArrayList<>();

            if (stand != null) {
                merged.addAll(quadsOf(stand, side, renderType));
            }
            if (globe != null) {
                for (BakedQuad quad : quadsOf(globe, side, renderType)) {
                    merged.add(translate(quad, globeHeight, OFFSET));
                }
            }
            return merged;
        }

        private static List<BakedQuad> quadsOf(BakedModel model, @Nullable Direction side, @Nullable RenderType renderType) {
            RandomSource random = RandomSource.create(42L);
            List<BakedQuad> quads = model.getQuads(null, side, random, ModelData.EMPTY, renderType);
            if (quads.isEmpty() && renderType != null) {
                quads = model.getQuads(null, side, random, ModelData.EMPTY, null);
            }
            return quads;
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData data, @Nullable RenderType renderType) {
            if (renderType == null) {
                return itemQuads.get(side == null ? UNCULLED : side.ordinal());
            }
            return mergeQuads(side, renderType);
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
            return getQuads(state, side, rand, ModelData.EMPTY, null);
        }

        @Override
        public boolean useAmbientOcclusion() {
            return stand == null || stand.useAmbientOcclusion();
        }

        @Override
        public boolean isGui3d() {
            return true;
        }

        @Override
        public boolean usesBlockLight() {
            return true;
        }

        @Override
        public boolean isCustomRenderer() {
            return false;
        }

        @Override
        public TextureAtlasSprite getParticleIcon() {
            return stand != null ? stand.getParticleIcon() : globe.getParticleIcon();
        }

        @Override
        public ItemTransforms getTransforms() {
            return transforms;
        }

        @Override
        public ItemOverrides getOverrides() {
            return ItemOverrides.EMPTY;
        }
    }
}