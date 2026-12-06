package pantz.mod.integration;

import com.teamabnormals.caverns_and_chasms.common.block.IngotBlock;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Supplier;

public class CavernsAndChasmsCompatibility {
    public static Block ingotBlock(Supplier<Item> ingot, BlockBehaviour.Properties properties) {
        return new IngotBlock(ingot, properties);
    }
}
