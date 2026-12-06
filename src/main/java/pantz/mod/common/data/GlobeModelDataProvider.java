package pantz.mod.common.data;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import pantz.mod.common.utils.globe.GlobeModelData;
import pantz.mod.common.utils.globe.GlobeModelRegistry;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public abstract class GlobeModelDataProvider implements DataProvider {
    private final PackOutput.PathProvider pathProvider;
    private final CompletableFuture<HolderLookup.Provider> registries;
    private final Map<ResourceLocation, GlobeModelData> entries = new LinkedHashMap<>();

    protected GlobeModelDataProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        this(output, registries, PackOutput.Target.RESOURCE_PACK);
    }

    protected GlobeModelDataProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, PackOutput.Target target) {
        this.pathProvider = output.createPathProvider(target, GlobeModelRegistry.DIRECTORY);
        this.registries = registries;
    }

    protected abstract void generate(HolderLookup.Provider registries);

    protected GlobeModelDataProvider add(Block block, GlobeModelData data) {
        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(block);
        if (entries.put(blockId, data) != null) {
            throw new IllegalStateException("Duplicate globe_data entry for block '" + blockId + "'");
        }
        return this;
    }

    protected GlobeModelDataProvider add(Block block, ResourceLocation globeModel, ResourceLocation standModel, float globeRenderingHeight, boolean useDynamicItemModel) {
        return add(block, new GlobeModelData(globeModel, standModel, globeRenderingHeight, useDynamicItemModel));
    }

    protected GlobeModelDataProvider add(Block block, ResourceLocation globeModel, ResourceLocation standModel, float globeRenderingHeight) {
        return add(block, globeModel, standModel, globeRenderingHeight, GlobeModelData.DEFAULT_USE_DYNAMIC_ITEM_MODEL);
    }

    protected GlobeModelDataProvider add(Block block, ResourceLocation globeModel, ResourceLocation standModel) {
        return add(block, globeModel, standModel, GlobeModelData.DEFAULT_RENDERING_HEIGHT);

    }

    protected static String name(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getPath();
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return registries.thenCompose(provider -> {
            entries.clear();
            generate(provider);

            return CompletableFuture.allOf(entries.entrySet().stream().map(entry -> save(cache, entry.getKey(), entry.getValue())).toArray(CompletableFuture[]::new));
        });
    }

    private CompletableFuture<?> save(CachedOutput cache, ResourceLocation id, GlobeModelData data) {
        JsonElement json = GlobeModelData.CODEC.encodeStart(JsonOps.INSTANCE, data).getOrThrow(error -> new IllegalStateException("Failed to encode globe_model_data '" + id + "': " + error));
        return DataProvider.saveStable(cache, json, pathProvider.json(id));
    }

    @Override
    public String getName() {
        return "Globe Model Data";
    }
}
