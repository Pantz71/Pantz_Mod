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

    private static final ResourceLocation AIR = ResourceLocation.withDefaultNamespace("air");

    public static final Map<ResourceKey<? extends Registry<?>>, List<Alias>> ALIASES = new HashMap<>();

    static {
        renameBlockAndItem("blue_sun_globe", "bellatrix_globe");
        renameBlockAndItem("power_displayer", "power_display");

        removeBlockAndItem("sulfur_ore");
        removeBlockAndItem("deepslate_sulfur_ore");
        removeBlockAndItem("nether_sulfur_ore");
        removeBlockAndItem("sulfur");
        removeBlockAndItem("sulfur_block");
        removeBlockAndItem("polished_sulfur");
        removeBlockAndItem("polished_sulfur_stairs");
        removeBlockAndItem("polished_sulfur_slab");
        removeBlockAndItem("polished_sulfur_wall");
        removeBlockAndItem("sulfur_bricks");
        removeBlockAndItem("sulfur_brick_stairs");
        removeBlockAndItem("sulfur_brick_slab");
        removeBlockAndItem("sulfur_brick_wall");
        removeBlockAndItem("chiseled_sulfur_bricks");
        removeBlockAndItem("sulfur_lamp");
        removeBlockAndItem("small_sulfur_bud");
        removeBlockAndItem("medium_sulfur_bud");
        removeBlockAndItem("large_sulfur_bud");
        removeBlockAndItem("sulfur_cluster");

        removeItem("sulfur_crystal");
        removeItem("sulfur_dust");
    }

    private static void rename(ResourceKey<? extends Registry<?>> registry, String from, String to) {
        replace(registry, from, PantzMod.location(to));
    }

    private static void replace(ResourceKey<? extends Registry<?>> registry, String from, ResourceLocation to) {
        ALIASES.computeIfAbsent(registry, key -> new ArrayList<>())
                .add(new Alias(PantzMod.location(from), to));
    }

    private static void removeBlock(String id) {
        replace(Registries.BLOCK, id, AIR);
    }

    private static void removeItem(String id) {
        replace(Registries.ITEM, id, AIR);
    }

    private static void removeBlockAndItem(String id) {
        removeBlock(id);
        removeItem(id);
    }

    private static void renameBlockAndItem(String from, String to) {
        rename(Registries.BLOCK, from, to);
        rename(Registries.ITEM, from, to);
    }
}
