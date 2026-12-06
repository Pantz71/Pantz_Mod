package pantz.mod.core.other;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import pantz.mod.core.PantzMod;

import java.util.Optional;

@EventBusSubscriber(modid = PantzMod.MOD_ID)
public class PMDataMaps {
    public static final DataMapType<Item, CarpetColor> CARPET_COLOR = DataMapType.builder(PantzMod.location("carpet_color"), Registries.ITEM, CarpetColor.CODEC).synced(CarpetColor.CODEC, false).build();


    @SubscribeEvent
    public static void registerDataMaps(RegisterDataMapTypesEvent event) {
        event.register(CARPET_COLOR);
    }

    public record CarpetColor(ResourceLocation top, ResourceLocation side, Optional<Item> item) {

        public CarpetColor(ResourceLocation top, ResourceLocation side, Item item) {
            this(top, side, Optional.of(item));
        }

        public CarpetColor(ResourceLocation top, ResourceLocation side, Block block) {
            this(top, side, Optional.of(block.asItem()));
        }

        public static final Codec<CarpetColor> CODEC = RecordCodecBuilder.create(inst ->
                inst.group(
                        ResourceLocation.CODEC.fieldOf("top_texture").forGetter(CarpetColor::top),
                        ResourceLocation.CODEC.fieldOf("side_texture").forGetter(CarpetColor::side),
                        BuiltInRegistries.ITEM.byNameCodec().optionalFieldOf("item").forGetter(CarpetColor::item)
                ).apply(inst, CarpetColor::new));
    }
}
