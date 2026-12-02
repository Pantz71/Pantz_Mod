package pantz.mod.core.data.client;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import pantz.mod.common.data.GlobeModelDataProvider;
import pantz.mod.core.PantzMod;

import java.util.concurrent.CompletableFuture;

import static pantz.mod.core.registry.PMBlocks.*;

public class PMGlobeModelDataProvider extends GlobeModelDataProvider {
    public PMGlobeModelDataProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void generate(HolderLookup.Provider registries) {
        this.normal(MERCURY_GLOBE.get());
        this.normal(VENUS_GLOBE.get());
        this.normal(EARTH_GLOBE.get());
        this.normal(MARS_GLOBE.get());

        this.large(JUPITER_GLOBE.get());
        this.large(SATURN_GLOBE.get());
        this.large(URANUS_GLOBE.get());
        this.large(NEPTUNE_GLOBE.get());

        this.small(MOON_GLOBE.get());
        this.small(IO_GLOBE.get());
        this.small(EUROPA_GLOBE.get());
        this.small(CALLISTO_GLOBE.get());
        this.small(GANYMEDE_GLOBE.get());

        this.tiny(PLUTO_GLOBE.get());
        this.tiny(CERES_GLOBE.get());
        this.tiny(MAKEMAKE_GLOBE.get());

        this.giant(SUN_GLOBE.get());
        this.giant(BELLATRIX_GLOBE.get());
        this.giant(RIGEL_GLOBE.get());
        this.giant(SIRIUS_GLOBE.get());
        this.giant(POLARIS_GLOBE.get());
        this.giant(ARCTURUS_GLOBE.get());
        this.giant(BETELGEUSE_GLOBE.get());

        this.large(IRIS_GLOBE.get());
    }

    public void tiny(Block block) {
        this.add(block, PantzMod.location("block/" + name(block) + "_stand"), PantzMod.location("block/" + name(block)), -0.125f);
    }

    public void small(Block block) {
        this.add(block, PantzMod.location("block/" + name(block) + "_stand"), PantzMod.location("block/" + name(block)), -0.0625f);
    }

    public void normal(Block block) {
        this.add(block, PantzMod.location("block/" + name(block) + "_stand"), PantzMod.location("block/" + name(block)));
    }

    public void large(Block block) {
        this.add(block, PantzMod.location("block/" + name(block) + "_stand"), PantzMod.location("block/" + name(block)), 0.0625f);
    }

    public void giant(Block block) {
        this.add(block, PantzMod.location("block/" + name(block) + "_stand"), PantzMod.location("block/" + name(block)), 0.125f);
    }

}
