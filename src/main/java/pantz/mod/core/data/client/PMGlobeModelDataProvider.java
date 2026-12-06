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
        this.unchanged(MERCURY_GLOBE.get());
        this.unchanged(VENUS_GLOBE.get());
        this.unchanged(EARTH_GLOBE.get());
        this.unchanged(MARS_GLOBE.get());

        this.higher(JUPITER_GLOBE.get());
        this.higher(SATURN_GLOBE.get());
        this.higher(URANUS_GLOBE.get());
        this.higher(NEPTUNE_GLOBE.get());

        this.lower(MOON_GLOBE.get());
        this.lower(IO_GLOBE.get());
        this.lower(EUROPA_GLOBE.get());
        this.lower(CALLISTO_GLOBE.get());
        this.lower(GANYMEDE_GLOBE.get());

        this.evenLower(PLUTO_GLOBE.get());
        this.evenLower(CERES_GLOBE.get());
        this.evenLower(MAKEMAKE_GLOBE.get());

        this.unchanged(SUN_GLOBE.get());
        this.unchanged(BELLATRIX_GLOBE.get());
        this.unchanged(RIGEL_GLOBE.get());
        this.unchanged(SIRIUS_GLOBE.get());
        this.unchanged(POLARIS_GLOBE.get());
        this.unchanged(ARCTURUS_GLOBE.get());
        this.unchanged(BETELGEUSE_GLOBE.get());
        this.unchanged(MIRA_GLOBE.get());
        this.unchanged(SPICA_GLOBE.get());

        this.higher(IRIS_GLOBE.get());
    }

    public void evenLower(Block block) {
        this.add(block, PantzMod.location("block/" + name(block)), PantzMod.location("block/" + name(block) + "_stand"), -0.125f);
    }

    public void lower(Block block) {
        this.add(block, PantzMod.location("block/" + name(block)), PantzMod.location("block/" + name(block) + "_stand"), -0.0625f);
    }

    public void unchanged(Block block) {
        this.add(block, PantzMod.location("block/" + name(block)), PantzMod.location("block/" + name(block) + "_stand"));
    }

    public void higher(Block block) {
        this.add(block, PantzMod.location("block/" + name(block)), PantzMod.location("block/" + name(block) + "_stand"), 0.0625f);
    }

}
