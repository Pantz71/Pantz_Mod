package pantz.mod.core.data.server;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.data.DataMapProvider;
import pantz.mod.core.PantzMod;

import java.util.concurrent.CompletableFuture;

import static pantz.mod.core.other.PMDataMaps.*;

public class PMDataMapProvider extends DataMapProvider {
    public PMDataMapProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        this.builder(CARPET_COLOR)
                .add(Items.RED_CARPET.builtInRegistryHolder(), new CarpetColor(PantzMod.location("block/red_carpet_pedestal"), Blocks.RED_CARPET), false)
                .add(Items.ORANGE_CARPET.builtInRegistryHolder(), new CarpetColor(PantzMod.location("block/orange_carpet_pedestal"), Blocks.ORANGE_CARPET), false)
                .add(Items.YELLOW_CARPET.builtInRegistryHolder(), new CarpetColor(PantzMod.location("block/yellow_carpet_pedestal"), Blocks.YELLOW_CARPET), false)
                .add(Items.GREEN_CARPET.builtInRegistryHolder(), new CarpetColor(PantzMod.location("block/green_carpet_pedestal"), Blocks.GREEN_CARPET), false)
                .add(Items.LIME_CARPET.builtInRegistryHolder(), new CarpetColor(PantzMod.location("block/lime_carpet_pedestal"), Blocks.LIME_CARPET), false)
                .add(Items.BLUE_CARPET.builtInRegistryHolder(), new CarpetColor(PantzMod.location("block/blue_carpet_pedestal"), Blocks.BLUE_CARPET), false)
                .add(Items.LIGHT_BLUE_CARPET.builtInRegistryHolder(), new CarpetColor(PantzMod.location("block/light_blue_carpet_pedestal"), Blocks.LIGHT_BLUE_CARPET), false)
                .add(Items.CYAN_CARPET.builtInRegistryHolder(), new CarpetColor(PantzMod.location("block/cyan_carpet_pedestal"), Blocks.CYAN_CARPET), false)
                .add(Items.PURPLE_CARPET.builtInRegistryHolder(), new CarpetColor(PantzMod.location("block/white_carpet_pedestal"), Blocks.PURPLE_CARPET), false)
                .add(Items.MAGENTA_CARPET.builtInRegistryHolder(), new CarpetColor(PantzMod.location("block/magenta_carpet_pedestal"), Blocks.MAGENTA_CARPET), false)
                .add(Items.PINK_CARPET.builtInRegistryHolder(), new CarpetColor(PantzMod.location("block/white_carpet_pedestal"), Blocks.PINK_CARPET), false)
                .add(Items.BROWN_CARPET.builtInRegistryHolder(), new CarpetColor(PantzMod.location("block/brown_carpet_pedestal"), Blocks.BROWN_CARPET), false)
                .add(Items.BLACK_CARPET.builtInRegistryHolder(), new CarpetColor(PantzMod.location("block/white_carpet_pedestal"), Blocks.BROWN_CARPET), false)
                .add(Items.GRAY_CARPET.builtInRegistryHolder(), new CarpetColor(PantzMod.location("block/gray_carpet_pedestal"), Blocks.GRAY_CARPET), false)
                .add(Items.LIGHT_GRAY_CARPET.builtInRegistryHolder(), new CarpetColor(PantzMod.location("block/light_gray_carpet_pedestal"), Blocks.LIGHT_GRAY_CARPET), false)
                .add(Items.WHITE_CARPET.builtInRegistryHolder(), new CarpetColor(PantzMod.location("block/white_carpet_pedestal"), Blocks.WHITE_CARPET), false);
    }
}
