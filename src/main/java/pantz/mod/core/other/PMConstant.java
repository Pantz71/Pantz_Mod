package pantz.mod.core.other;

import com.teamabnormals.caverns_and_chasms.common.block.IngotBlock;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import pantz.mod.core.PantzMod;
import pantz.mod.core.registry.PMBlocks;
import pantz.mod.core.registry.PMItems;

import java.util.function.Supplier;

public class PMConstant {
    public static final String CAVERNS_AND_CHASMS = "caverns_and_chasms";

    public static final Supplier<Block> STEEL_INGOT = () -> new IngotBlock(PMItems.STEEL_INGOT, BlockBehaviour.Properties.ofFullCopy(PMBlocks.STEEL_BLOCK.get()));

    public static final ResourceLocation DECORATE_CARPET = PantzMod.location("block/decorate_carpet");
    public static final ResourceLocation SPRINKLER_FILLED_1 = PantzMod.location("block/sprinkler_filled_1");
    public static final ResourceLocation SPRINKLER_FILLED_2 = PantzMod.location("block/sprinkler_filled_2");
    public static final ResourceLocation SPRINKLER_FILLED_3 = PantzMod.location("block/sprinkler_filled_3");
    public static final ResourceLocation SPRINKLER_FILLED_4 = PantzMod.location("block/sprinkler_filled_4");
}
