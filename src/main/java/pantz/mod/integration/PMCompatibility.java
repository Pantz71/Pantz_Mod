package pantz.mod.integration;

import com.teamabnormals.caverns_and_chasms.common.block.IngotBlock;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.fml.ModList;
import pantz.mod.core.registry.PMBlocks;
import pantz.mod.core.registry.PMItems;

import java.util.List;
import java.util.function.Supplier;

public class PMCompatibility {
    public static final Supplier<Block> STEEL_INGOT = () -> new IngotBlock(PMItems.STEEL_INGOT, BlockBehaviour.Properties.ofFullCopy(PMBlocks.STEEL_BLOCK.get()));

    public static <T> Supplier<? extends T> compatible(List<String> modIds, Supplier<? extends T> compat, Supplier<? extends T> fallback) {
        for (String modId : modIds) {
            if (ModList.get().isLoaded(modId)) {
                return compat;
            }
        }
        return fallback;
    }

    public Supplier<? extends Item> item(List<String> modIds, Supplier<? extends Item> compat, Supplier<? extends Item> fallback) {
        return compatible(modIds, compat, fallback);
    }

    public static Supplier<? extends Block> block(List<String> modIds, Supplier<? extends Block> compat, Supplier<? extends Block> fallback) {
        return compatible(modIds, compat, fallback);
    }
}
