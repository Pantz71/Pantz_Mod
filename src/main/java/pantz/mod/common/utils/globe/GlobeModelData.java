package pantz.mod.common.utils.globe;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;
import pantz.mod.core.PantzMod;

import java.util.Optional;

public record GlobeModelData(ResourceLocation globeModel, ResourceLocation standModel, float globeRenderingHeight, boolean useDynamicItemModel) {
    public static final float DEFAULT_RENDERING_HEIGHT = 0f;
    public static final boolean DEFAULT_USE_DYNAMIC_ITEM_MODEL = true;

    public static final Codec<GlobeModelData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            ResourceLocation.CODEC.fieldOf("globe_model").forGetter(GlobeModelData::globeModel),
            ResourceLocation.CODEC.fieldOf("stand_model").forGetter(GlobeModelData::standModel),
            Codec.FLOAT.optionalFieldOf("globe_rendering_height", 0f).forGetter(GlobeModelData::globeRenderingHeight),
            Codec.BOOL.optionalFieldOf("use_dynamic_item_model", true).forGetter(GlobeModelData::useDynamicItemModel)
    ).apply(inst, GlobeModelData::new));

    public static Optional<GlobeModelData> parse(ResourceLocation source, JsonElement json) {
        return CODEC.parse(JsonOps.INSTANCE, json)
                .resultOrPartial(error -> PantzMod.LOGGER.error("Invalid globe_model_data {}: {}", source, error));
    }
}
