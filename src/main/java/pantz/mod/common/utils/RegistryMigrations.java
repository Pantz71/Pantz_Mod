package pantz.mod.common.utils;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import pantz.mod.core.PantzMod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RegistryMigrations {
    public record Alias(ResourceLocation from, ResourceLocation to) {}

    public static final Map<ResourceKey<? extends Registry<?>>, List<Alias>> ALIASES = new HashMap<>();

    static {
        add(Registries.BLOCK, "blue_sun_globe", "bellatrix_globe");
        add(Registries.ITEM, "blue_sun_globe", "bellatrix_globe");
    }

    private static void add(ResourceKey<? extends Registry<?>> registry, String from, String to) {
        ALIASES.computeIfAbsent(registry, key -> new ArrayList<>())
                .add(new Alias(PantzMod.location(from), PantzMod.location(to)));
    }
}
