package pantz.mod.core.data.server;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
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
                .add(Items.RED_CARPET.builtInRegistryHolder(), carpetColor(PantzMod.location("block/carpets/red_pedestal_carpet"), Blocks.RED_CARPET), false)
                .add(Items.ORANGE_CARPET.builtInRegistryHolder(), carpetColor(PantzMod.location("block/carpets/orange_pedestal_carpet"), Blocks.ORANGE_CARPET), false)
                .add(Items.YELLOW_CARPET.builtInRegistryHolder(), carpetColor(PantzMod.location("block/carpets/yellow_pedestal_carpet"), Blocks.YELLOW_CARPET), false)
                .add(Items.GREEN_CARPET.builtInRegistryHolder(), carpetColor(PantzMod.location("block/carpets/green_pedestal_carpet"), Blocks.GREEN_CARPET), false)
                .add(Items.LIME_CARPET.builtInRegistryHolder(), carpetColor(PantzMod.location("block/carpets/lime_pedestal_carpet"), Blocks.LIME_CARPET), false)
                .add(Items.BLUE_CARPET.builtInRegistryHolder(), carpetColor(PantzMod.location("block/carpets/blue_pedestal_carpet"), Blocks.BLUE_CARPET), false)
                .add(Items.LIGHT_BLUE_CARPET.builtInRegistryHolder(), carpetColor(PantzMod.location("block/carpets/light_blue_pedestal_carpet"), Blocks.LIGHT_BLUE_CARPET), false)
                .add(Items.CYAN_CARPET.builtInRegistryHolder(), carpetColor(PantzMod.location("block/carpets/cyan_pedestal_carpet"), Blocks.CYAN_CARPET), false)
                .add(Items.PURPLE_CARPET.builtInRegistryHolder(), carpetColor(PantzMod.location("block/carpets/purple_pedestal_carpet"), Blocks.PURPLE_CARPET), false)
                .add(Items.MAGENTA_CARPET.builtInRegistryHolder(), carpetColor(PantzMod.location("block/carpets/magenta_pedestal_carpet"), Blocks.MAGENTA_CARPET), false)
                .add(Items.PINK_CARPET.builtInRegistryHolder(), carpetColor(PantzMod.location("block/carpets/pink_pedestal_carpet"), Blocks.PINK_CARPET), false)
                .add(Items.BROWN_CARPET.builtInRegistryHolder(), carpetColor(PantzMod.location("block/carpets/brown_pedestal_carpet"), Blocks.BROWN_CARPET), false)
                .add(Items.BLACK_CARPET.builtInRegistryHolder(), carpetColor(PantzMod.location("block/carpets/black_pedestal_carpet"), Blocks.BROWN_CARPET), false)
                .add(Items.GRAY_CARPET.builtInRegistryHolder(), carpetColor(PantzMod.location("block/carpets/gray_pedestal_carpet"), Blocks.GRAY_CARPET), false)
                .add(Items.LIGHT_GRAY_CARPET.builtInRegistryHolder(), carpetColor(PantzMod.location("block/carpets/light_gray_pedestal_carpet"), Blocks.LIGHT_GRAY_CARPET), false)
                .add(Items.WHITE_CARPET.builtInRegistryHolder(), carpetColor(PantzMod.location("block/carpets/white_pedestal_carpet"), Blocks.WHITE_CARPET), false);
    }


    private CarpetColor carpetColor(ResourceLocation texture, Block block) {
        return new CarpetColor(ResourceLocation.fromNamespaceAndPath(texture.getNamespace(), texture.getPath() + "_top"), ResourceLocation.fromNamespaceAndPath(texture.getNamespace(), texture.getPath() + "_side"), block);
    }
}
