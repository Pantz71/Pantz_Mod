package pantz.mod.common.utils.globe;

import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.Nullable;
import pantz.mod.core.PantzMod;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class GlobeModelRegistry extends SimpleJsonResourceReloadListener {
    public static final String DIRECTORY = "globe_model_data";

    private static final Gson GSON = new GsonBuilder().setLenient().create();
    private static final FileToIdConverter FILES = FileToIdConverter.json(DIRECTORY);

    private static volatile Map<ResourceLocation, GlobeModelData> registry = Map.of();

    public GlobeModelRegistry() {
        super(GSON, "globe_model_data");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> resourceMap, ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        Map<ResourceLocation, GlobeModelData> parsed = new HashMap<>();
        resourceMap.forEach((id, json) -> GlobeModelData.parse(id, json).ifPresent(data -> parsed.put(id, data)));
        registry = Map.copyOf(parsed);
    }


    public static @Nullable GlobeModelData get(@Nullable ResourceLocation location) {
        return location == null ? null : registry.get(location);
    }

    public static Map<ResourceLocation, GlobeModelData> getAll() {
        return registry;
    }

    public static Set<ResourceLocation> readReferencedModels(ResourceManager resourceManager) {
        Set<ResourceLocation> models = new HashSet<>();

        FILES.listMatchingResources(resourceManager).forEach((file, resource) -> {
            try (BufferedReader reader = resource.openAsReader()) {
                GlobeModelData.parse(file, JsonParser.parseReader(reader)).ifPresent(data -> {
                    models.add(data.standModel());
                    models.add(data.globeModel());
                });
            } catch (IOException | JsonParseException e) {
                PantzMod.LOGGER.error("Failed reading globe_model_data file {}", file, e);
            }
        });

        return models;
    }
}
