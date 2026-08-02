package pantz.mod.core.other;

import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.*;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArmorMaterial.Layer;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.SimpleTier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import pantz.mod.core.PantzMod;
import pantz.mod.core.other.tags.PMItemTags;
import pantz.mod.core.registry.PMSoundEvents;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

public class PMTiers {
    public static class PMItemTiers {
        public static final Tier STEEL = new SimpleTier(BlockTags.INCORRECT_FOR_IRON_TOOL, 780, 7.0f, 3f, 12, () -> Ingredient.of(PMItemTags.INGOTS_STEEL));
    }

    public static class PMArmorMaterials {
        public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, PantzMod.MOD_ID);

        public static final DeferredHolder<ArmorMaterial, ArmorMaterial> STEEL = register("steel", defense(2, 6, 7, 2, 6), 11, PMSoundEvents.ARMOR_EQUIP_STEEL, 0.0F, 0.0F, () -> Ingredient.of(PMItemTags.INGOTS_STEEL));

        public static EnumMap<Type, Integer> defense(int boots, int leggings, int chestplate, int helmet, int body) {
            return Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                map.put(ArmorItem.Type.BOOTS, boots);
                map.put(ArmorItem.Type.LEGGINGS, leggings);
                map.put(ArmorItem.Type.CHESTPLATE, chestplate);
                map.put(ArmorItem.Type.HELMET, helmet);
                map.put(ArmorItem.Type.BODY, body);
            });
        }

        private static DeferredHolder<ArmorMaterial, ArmorMaterial> register(String name, EnumMap<Type, Integer> defense, int enchantmentValue, Holder<SoundEvent> equipSound, float toughness, float knockbackResistance, Supplier<Ingredient> repairIngredient) {
            return register(name, defense, enchantmentValue, equipSound, toughness, knockbackResistance, repairIngredient, false);
        }

        private static DeferredHolder<ArmorMaterial, ArmorMaterial> register(String name, EnumMap<Type, Integer> defense, int enchantmentValue, Holder<SoundEvent> equipSound, float toughness, float knockbackResistance, Supplier<Ingredient> repairIngredient, boolean dyeable) {
            List<ArmorMaterial.Layer> list;
            if (dyeable) {
                list = List.of(new ArmorMaterial.Layer(PantzMod.location(name), "", true), new ArmorMaterial.Layer(PantzMod.location(name), "_overlay", false));
            } else {
                list = List.of(new ArmorMaterial.Layer(PantzMod.location(name)));
            }
            return register(name, defense, enchantmentValue, equipSound, toughness, knockbackResistance, repairIngredient, list);
        }

        private static DeferredHolder<ArmorMaterial, ArmorMaterial> register(String name, EnumMap<ArmorItem.Type, Integer> defense, int enchantmentValue, Holder<SoundEvent> equipSound, float toughness, float knockbackResistance, Supplier<Ingredient> repairIngridient, List<ArmorMaterial.Layer> layers) {
            EnumMap<Type, Integer> map = new EnumMap<>(ArmorItem.Type.class);

            for (ArmorItem.Type type : ArmorItem.Type.values()) {
                map.put(type, defense.get(type));
            }

            return ARMOR_MATERIALS.register(name, () -> new ArmorMaterial(map, enchantmentValue, equipSound, repairIngridient, layers, toughness, knockbackResistance));
        }
    }
}
