package pantz.mod.client.model;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import org.jetbrains.annotations.Nullable;
import pantz.mod.core.registry.PMDataComponents;

public class DynamicGlobeItemModel extends BakedModelWrapper<BakedModel> {
    private static final ItemOverrides GLOBE_OVERRIDES = new ItemOverrides() {
        @Override
        public @Nullable BakedModel resolve(BakedModel baseModel, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
            return GlobeBakedModelCache.getOrBake(getGlobeType(stack), baseModel);
        }
    };

    public DynamicGlobeItemModel(BakedModel model) {
        super(model);
    }

    private static ResourceLocation getGlobeType(ItemStack stack) {
        ResourceLocation type = stack.get(PMDataComponents.GLOBE_TYPE.get());
        return type != null ? type : BuiltInRegistries.ITEM.getKey(stack.getItem());
    }

    @Override
    public ItemOverrides getOverrides() {
        return GLOBE_OVERRIDES;
    }

}
