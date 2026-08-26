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
    public static final DataMapType<Item, CarpetColor> CARPET_COLOR = DataMapType.builder(PantzMod.location("carpet_color"), Registries.ITEM, CarpetColor.CODEC).build();

    @SubscribeEvent
    public static void registerDataMaps(RegisterDataMapTypesEvent event) {
        event.register(CARPET_COLOR);
    }

    public record CarpetColor(ResourceLocation texture, Optional<Item> item) {

        public CarpetColor(ResourceLocation texture, Item item) {
            this(texture, Optional.of(item));
        }

        public CarpetColor(ResourceLocation texture, Block block) {
            this(texture, Optional.of(block.asItem()));
        }

        public static final Codec<CarpetColor> CODEC = RecordCodecBuilder.create(inst ->
                inst.group(
                        ResourceLocation.CODEC.fieldOf("texture").forGetter(CarpetColor::texture),
                        BuiltInRegistries.ITEM.byNameCodec().optionalFieldOf("item").forGetter(CarpetColor::item)
                ).apply(inst, CarpetColor::new));
    }
}
