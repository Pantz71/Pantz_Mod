package pantz.mod.core.data.client;

import com.teamabnormals.blueprint.core.data.client.BlueprintBlockStateProvider;
import com.teamabnormals.blueprint.core.data.client.BlueprintItemModelProvider;
import com.teamabnormals.caverns_and_chasms.common.block.IngotBlock;
import com.teamabnormals.caverns_and_chasms.common.block.IngotLayer;
import com.teamabnormals.caverns_and_chasms.core.CavernsAndChasms;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;
import pantz.mod.common.block.*;
import pantz.mod.common.utils.PMBlockStateProperties;
import pantz.mod.common.utils.PMBlockStateProperties.RandomizerOutput;
import pantz.mod.common.utils.enums.PedestalPart;
import pantz.mod.core.PantzMod;
import pantz.mod.core.other.PMBlockFamilies;

import static pantz.mod.core.registry.PMBlocks.*;

public class PMBlockStateProvider extends BlueprintBlockStateProvider {
    public PMBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, PantzMod.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        this.block(STEEL_BLOCK);
        this.ironBarsBlock(STEEL_BARS);
        this.customChainBlock(STEEL_CHAIN, mcLoc("block/chain"));
        this.doorBlocks(STEEL_DOOR.get(), STEEL_TRAPDOOR.get());
        this.litableLanternBlock(STEEL_LANTERN, modLoc("block/template_steel_lantern"), modLoc("block/template_hanging_steel_lantern"));

        this.blockFamily(PMBlockFamilies.STEEL_BRICKS_FAMILY);
        this.block(CHISELED_STEEL_BRICKS);
        this.ingotBlock(STEEL_INGOT);

        this.litableBlock(SULFUR, "");
        this.block(SULFUR_BLOCK);
        this.blockFamily(PMBlockFamilies.POLISHED_SULFUR_FAMILY);
        this.blockFamily(PMBlockFamilies.SULFUR_BRICKS_FAMILY);
        this.block(SULFUR_ORE);
        this.block(DEEPSLATE_SULFUR_ORE);
        this.block(NETHER_SULFUR_ORE);
        this.block(CHISELED_SULFUR_BRICKS);
        this.block(SULFUR_LAMP);

        this.clusterBlock(SMALL_SULFUR_BUD);
        this.clusterBlock(MEDIUM_SULFUR_BUD);
        this.clusterBlock(LARGE_SULFUR_BUD);
        this.clusterBlock(SULFUR_CLUSTER);

        this.enderScannerBlock(ENDER_SCANNER);
        this.redstoneConfiguratorBlock(REDSTONE_CONFIGURATOR);
        this.weatherDetectorBlock(WEATHER_DETECTOR);
        this.entityDetectorBlock(ENTITY_DETECTOR);
        this.powerDisplayerBlock(POWER_DISPLAYER);

        this.notGateBlock(NOT_GATE);
        this.randomizerBlock(RANDOMIZER);
        this.equalizerBlock(EQUALIZER);

        this.globeBlock(MERCURY_GLOBE.get(), "normal_stand", "golden_stand", "normal_globe", "planets/mercury", "golden_stand_particle", false);
        this.globeBlock(VENUS_GLOBE.get(), "normal_stand", "golden_stand", "normal_globe", "planets/venus", "golden_stand_particle", false);
        this.globeBlock(EARTH_GLOBE.get(), "normal_stand", "golden_stand", "normal_globe", "planets/earth", "golden_stand_particle", false);
        this.globeBlock(MARS_GLOBE.get(), "normal_stand", "golden_stand", "normal_globe", "planets/mars", "golden_stand_particle", false);

        this.globeBlock(JUPITER_GLOBE.get(), "large_stand", "copper_stand", "large_globe", "giant_planets/jupiter", "copper_stand_particle", false);
        this.globeBlock(SATURN_GLOBE.get(), "large_stand", "copper_stand", "large_ring_globe", "giant_planets/saturn", "copper_stand_particle", true);
        this.globeBlock(URANUS_GLOBE.get(), "large_stand", "iron_stand", "large_globe", "giant_planets/uranus", "iron_stand_particle", false);
        this.globeBlock(NEPTUNE_GLOBE.get(), "large_stand", "iron_stand", "large_globe", "giant_planets/neptune", "iron_stand_particle", false);

        this.globeBlock(MOON_GLOBE.get(), "small_stand", "emerald_stand", "small_globe", "moons/moon", "emerald_stand_particle", false);
        this.globeBlock(IO_GLOBE.get(), "small_stand", "emerald_stand", "small_globe", "moons/io", "emerald_stand_particle", false);
        this.globeBlock(EUROPA_GLOBE.get(), "small_stand", "emerald_stand", "small_globe", "moons/europa", "emerald_stand_particle", false);
        this.globeBlock(GANYMEDE_GLOBE.get(), "small_stand", "emerald_stand", "small_globe", "moons/ganymede", "emerald_stand_particle", false);
        this.globeBlock(CALLISTO_GLOBE.get(), "small_stand", "emerald_stand", "small_globe", "moons/callisto", "emerald_stand_particle", false);

        this.globeBlock(PLUTO_GLOBE.get(), "tiny_stand", "quartz_stand", "tiny_globe", "dwarf_planets/pluto", "quartz_stand_particle", false);
        this.globeBlock(CERES_GLOBE.get(), "tiny_stand", "quartz_stand", "tiny_globe", "dwarf_planets/ceres", "quartz_stand_particle", false);
        this.globeBlock(MAKEMAKE_GLOBE.get(), "tiny_stand", "quartz_stand", "tiny_globe", "dwarf_planets/makemake", "quartz_stand_particle", false);

        this.globeBlock(SUN_GLOBE.get(), "giant_stand", "amethyst_stand", "giant_globe", "stars/sun", "amethyst_stand_particle", false);
        this.globeBlock(BELLATRIX_GLOBE.get(), "giant_stand", "amethyst_stand", "giant_globe", "stars/bellatrix", "amethyst_stand_particle", false);
        this.globeBlock(RIGEL_GLOBE.get(), "giant_stand", "amethyst_stand", "giant_globe", "stars/rigel", "amethyst_stand_particle", false);
        this.globeBlock(SIRIUS_GLOBE.get(), "giant_stand", "amethyst_stand", "giant_globe", "stars/sirius", "amethyst_stand_particle", false);
        this.globeBlock(POLARIS_GLOBE.get(), "giant_stand", "amethyst_stand", "giant_globe", "stars/polaris", "amethyst_stand_particle", false);
        this.globeBlock(ARCTURUS_GLOBE.get(), "giant_stand", "amethyst_stand", "giant_globe", "stars/arcturus", "amethyst_stand_particle", false);
        this.globeBlock(BETELGEUSE_GLOBE.get(), "giant_stand", "amethyst_stand", "giant_globe", "stars/betelgeuse", "amethyst_stand_particle", false);
        this.globeBlock(MIRA_GLOBE.get(), "giant_stand", "amethyst_stand", "giant_globe", "stars/mira", "amethyst_stand_particle", false);
        this.globeBlock(SPICA_GLOBE.get(), "giant_stand", "amethyst_stand", "giant_globe", "stars/spica", "amethyst_stand_particle", false);

        this.globeBlock(IRIS_GLOBE.get(), "large_stand", "diamond_stand", "large_globe", "giant_planets/iris", "diamond_stand_particle", false);

        this.itemStandBlock(ITEM_STAND);
        this.itemStandBlock(GLOW_ITEM_STAND);
        this.trashCanBlock(TRASH_CAN);
        this.enderporterBlock(ENDERPORTER);
        this.ropeLadderBlock(ROPE_LADDER);

        this.block(CHORUS_GLASS);
        this.block(SOUL_GLASS);
        this.block(ECHO_GLASS);
        this.glassPaneBlock(CHORUS_GLASS_PANE, CHORUS_GLASS);
        this.glassPaneBlock(SOUL_GLASS_PANE, SOUL_GLASS);
        this.glassPaneBlock(ECHO_GLASS_PANE, ECHO_GLASS);

        this.doubleOrnamentBlock(ORNAMENT_FIRECRACKERS, modLoc("block/ornament_firecrackers"));
        this.doubleOrnamentBlock(ORNAMENT_LUCKY_COINS, modLoc("block/ornament_lucky_coins"));

        this.lockBlock(LOCK);
        this.lockBlock(UNIVERSAL_LOCK);
        this.safeBlock(SAFE);
        this.blockItem(SPRINKLER);
        this.spikeBlock(SPIKE);
        this.feedingTroughBlock(FEEDING_TROUGH);

        this.block(LEATHER_BLOCK);
        this.block(RABBIT_HIDE_BLOCK);
        this.block(PHANTOM_MEMBRANE_BLOCK);
        this.block(SUGAR_BLOCK);
        this.block(FEATHER_BLOCK);
        this.sugarCaneBlock(SUGAR_CANE_BLOCK);
        this.block(FIERY_LAMP);

        BLOCKS.getDeferredRegister().getEntries().forEach(registry -> {
            Block block = registry.get();
            DeferredBlock<Block> defBlock = DeferredBlock.createBlock(registry.getKey());
            if (block instanceof LogicGateBlock) {
                this.logicGateBlock(defBlock);
            }
            if (block instanceof AdvancedLogicGateBlock) {
                this.advancedLogicGateBlock(defBlock);
            }
            if (block instanceof RedstoneLampBlock) {
                this.redstoneLampBlock(defBlock);
            }
            if (block instanceof PaperLanternBlock) {
                this.paperLanternBlock(defBlock);
            }
            if (block instanceof PedestalBlock) {
                this.pedestalBlock(defBlock);
            }
        });
    }

    private void redstoneConfiguratorBlock(DeferredBlock<Block> block) {
        String name = name(block.get());
        ResourceLocation texture = blockTexture(block.get());

        getVariantBuilder(block.get()).forAllStates(state -> {
            Direction direction = state.getValue(RedstoneConfiguratorBlock.FACING);
            int power = state.getValue(RedstoneConfiguratorBlock.POWER);

            int rotX = direction == Direction.UP ? 90 : direction == Direction.DOWN ? 270 : 0;
            int rotY = switch (direction) {
                case NORTH -> 180;
                case WEST -> 90;
                case EAST -> 270;
                default -> 0;
            };

            String modelName = power == 0 ? name : name + "_" + power;
            ResourceLocation frontTexture = power == 0 ? texture : suffix(texture, "_" + power);

            ModelFile model = models()
                    .withExistingParent(modelName, modLoc("block/template_redstone_configurator"))
                    .texture("front", frontTexture);

            return ConfiguredModel.builder().modelFile(model).rotationX(rotX).rotationY(rotY).build();
        });
        blockItem(block);
    }

    private void enderScannerBlock(DeferredBlock<Block> block) {
        getVariantBuilder(block.get()).forAllStates(state -> {
            int power = state.getValue(EnderScannerBlock.POWER);
            String modelName = power == 0 ? name(block.get()) : name(block.get()) + "_" + power;
            ResourceLocation texture = modLoc("block/" + modelName);

            return ConfiguredModel.builder().modelFile(models().cubeAll(modelName, texture)).build();
        });
        blockItem(block.get());
    }

    private void weatherDetectorBlock(DeferredBlock<Block> block) {
        String name = name(block.get());
        ResourceLocation texture = blockTexture(block.get());

        getVariantBuilder(block.get()).forAllStatesExcept(state -> {
            boolean inverted = state.getValue(WeatherDetectorBlock.INVERTED);
            String suffix = inverted ? "_inverted" : "";

            ModelFile modelFile = models().withExistingParent(name + suffix, mcLoc("block/template_daylight_detector"))
                    .texture("side", suffix(texture, "_side"))
                    .texture("top", suffix(texture, suffix + "_top"));

            return ConfiguredModel.builder().modelFile(modelFile).build();
        }, BlockStateProperties.POWER);
        blockItem(block.get());
    }

    private void entityDetectorBlock(DeferredBlock<Block> block) {
        String name = name(block.get());
        ResourceLocation texture = blockTexture(block.get());

        getVariantBuilder(block.get()).forAllStatesExcept(state -> {
            boolean inverted = state.getValue(EntityDetectorBlock.INVERTED);
            boolean filtered = state.getValue(EntityDetectorBlock.FILTERED);
            String suffix = inverted ? "_inverted" : filtered ? "_filtered" : "";

            ModelFile modelFile = models().withExistingParent(name + suffix, mcLoc("block/template_daylight_detector"))
                    .texture("side", suffix(texture, "_side"))
                    .texture("top", suffix(texture, suffix + "_top"));

            return ConfiguredModel.builder().modelFile(modelFile).build();
        }, BlockStateProperties.POWERED);
        blockItem(block.get());
    }

    private void trashCanBlock(DeferredBlock<Block> block) {
        String name = name(block.get());

        getVariantBuilder(block.get()).forAllStatesExcept(state -> {
            boolean open = state.getValue(TrashCanBlock.OPEN);
            ModelFile modelFile = models().getExistingFile(open ? modLoc("block/" + name + "_open") : modLoc("block/" + name));

            return ConfiguredModel.builder().modelFile(modelFile).build();
        }, BlockStateProperties.POWERED);
        blockItem(block.get());
    }

    private void itemStandBlock(DeferredBlock<Block> block) {
        String name = name(block.get());

        getVariantBuilder(block.get()).forAllStatesExcept(state -> {
            Direction direction = state.getValue(ItemStandBlock.FACING);
            boolean glass = state.getValue(ItemStandBlock.GLASS);

            ModelFile modelFile = models().getExistingFile(modLoc("block/" + (glass ? name + "_glass" : name)));
            return ConfiguredModel.builder().modelFile(modelFile).rotationY((int) direction.toYRot()).build();
        }, BlockStateProperties.WATERLOGGED);
        generatedItem(block.get(), BlueprintItemModelProvider.itemTexture(block));
    }

    private void redstoneLampBlock(DeferredBlock<Block> block) {
        litableBlock(block, "_on");
    }

    private void litableBlock(DeferredBlock<Block> block) {
        litableBlock(block, "_lit");
    }

    private void litableBlock(DeferredBlock<Block> block, String suffix) {
        String name = name(block.get());
        ResourceLocation texture = blockTexture(block.get());
        getVariantBuilder(block.get())
                .partialState().with(BlockStateProperties.LIT, false)
                .modelForState().modelFile(models().cubeAll(name, texture)).addModel()
                .partialState().with(BlockStateProperties.LIT, true)
                .modelForState().modelFile(models().cubeAll(name + suffix, suffix(texture, suffix))).addModel();
        blockItem(block);
    }

    private void pedestalBlock(DeferredBlock<Block> block) {
        String name = name(block.get());
        ResourceLocation texture = blockTexture(block.get());

        getVariantBuilder(block.get()).forAllStatesExcept(state -> {
            Direction direction = state.getValue(PedestalBlock.FACING);
            boolean decorated = state.getValue(PedestalBlock.DECORATED);
            PedestalPart part = state.getValue(PedestalBlock.PART);

            ResourceLocation topTexture = suffix(texture, "_top");
            ResourceLocation topDecoratedTexture = suffix(topTexture, "_decorated");
            ResourceLocation baseTexture = suffix(texture, "_base");
            ResourceLocation baseDecoratedTexture = suffix(baseTexture, "_decorated");
            ResourceLocation sideTexture = suffix(texture, "_side");


            ModelFile model = models()
                    .withExistingParent(name, modLoc("block/template_pedestal")).texture("top", topTexture).texture("top_decorated", topTexture).texture("side", sideTexture).texture("base", baseTexture).texture("base_decorated", baseTexture);
            ModelFile decoratedModel = models()
                    .withExistingParent(name + "_decorated", modLoc("block/template_pedestal")).texture("top", topTexture).texture("top_decorated", topDecoratedTexture).texture("side", sideTexture).texture("base", baseTexture).texture("base_decorated", baseDecoratedTexture);
            ModelFile bottomModel = models()
                    .withExistingParent(name + "_bottom", modLoc("block/template_pedestal_bottom")).texture("top", topTexture).texture("side", sideTexture).texture("base", baseTexture);
            ModelFile topModel = models()
                    .withExistingParent(name + "_top", modLoc("block/template_pedestal_top")).texture("top", topTexture).texture("top_decorated", topTexture).texture("side", sideTexture).texture("base", baseTexture);
            ModelFile topDecoratedModel = models()
                    .withExistingParent(name + "_top_decorated", modLoc("block/template_pedestal_top")).texture("top", topTexture).texture("top_decorated", topDecoratedTexture).texture("side", sideTexture).texture("base", baseDecoratedTexture);
            ModelFile middleModel = models()
                    .withExistingParent(name + "_middle", modLoc("block/template_pedestal_middle")).texture("side", sideTexture)
;
            ModelFile modelFile;
            if (decorated) {
                modelFile = switch (part) {
                    case TOP -> topDecoratedModel;
                    case MIDDLE -> middleModel;
                    case BOTTOM -> bottomModel;
                    case NONE -> decoratedModel;
                };
            } else {
                modelFile = switch (part) {
                    case TOP -> topModel;
                    case MIDDLE -> middleModel;
                    case BOTTOM -> bottomModel;
                    case NONE -> model;
                };
            }

            return ConfiguredModel.builder().modelFile(modelFile).rotationY((int) direction.toYRot()).build();
        }, PMBlockStateProperties.SPINNING, BlockStateProperties.WATERLOGGED);
        blockItem(block);
    }

    public void clusterBlock(DeferredBlock<Block> block) {
        String name = name(block.get());

        getVariantBuilder(block.get()).forAllStatesExcept(state -> {
            Direction direction = state.getValue(BlockStateProperties.FACING);

            ModelFile model = models().cross(name, blockTexture(block.get()));

            int rotX = direction == Direction.DOWN ? 180 : direction == Direction.UP ? 0 : 90;
            int rotY = switch (direction) {
                case SOUTH -> 180;
                case EAST -> 90;
                case WEST -> 270;
                default -> 0;
            };

            return ConfiguredModel.builder().modelFile(model).rotationX(rotX).rotationY(rotY).build();

        }, BlockStateProperties.WATERLOGGED);
        generatedItem(block.get(), blockTexture(block.get()));
    }

    private void powerDisplayerBlock(DeferredBlock<Block> block) {
        String name = name(block.get());
        ResourceLocation texture = blockTexture(block.get());
        getVariantBuilder(block.get()).forAllStatesExcept(state -> {
            Direction direction = state.getValue(PowerDisplayerBlock.FACING);
            int power = state.getValue(PowerDisplayerBlock.POWER);

            String modelName = power == 0 ? name : name + "_" + power;
            ResourceLocation frontTexture = power == 0 ? texture : suffix(texture, "_" + power);

            ModelFile model = models()
                    .withExistingParent(modelName, modLoc("block/template_power_displayer"))
                    .texture("front", frontTexture);

            int rotX = switch (direction) {
                case UP -> 90;
                case DOWN -> 270;
                default -> 0;
            };

            int rotY = switch (direction) {
                case NORTH -> 180;
                case WEST -> 90;
                case EAST -> 270;
                default -> 0;
            };

            return ConfiguredModel.builder().modelFile(model).rotationX(rotX).rotationY(rotY).build();
        }, BlockStateProperties.WATERLOGGED);
        generatedItem(block.get(), texture);
    }

    private void notGateBlock(DeferredBlock<Block> block) {
        ResourceLocation texture = blockTexture(block.get());

        getVariantBuilder(block.get()).forAllStates(state -> {
            Direction direction = state.getValue(NotGateBlock.FACING);
            boolean powered = state.getValue(NotGateBlock.POWERED);

            ModelFile off = models().getExistingFile(texture);
            ModelFile on = models().getExistingFile(suffix(texture, "_on"));
            ModelFile modelFile = powered ? on : off;

            return ConfiguredModel.builder().modelFile(modelFile).rotationY((int) direction.toYRot()).build();
        });
        generatedItem(block.get(), BlueprintItemModelProvider.itemTexture(block));
    }

    private void logicGateBlock(DeferredBlock<Block> block) {
        ResourceLocation name = modLoc("block/" + name(block.get()));

        ModelFile base = models().getExistingFile(modLoc("block/logic_gate"));

        ModelFile off = models().getExistingFile(name);
        ModelFile on = models().getExistingFile(suffix(name, "_on"));

        ModelFile left = models().getExistingFile(suffix(name, "_left"));
        ModelFile leftOn = models().getExistingFile(suffix(name, "_left_on"));

        ModelFile right = models().getExistingFile(suffix(name, "_right"));
        ModelFile rightOn = models().getExistingFile(suffix(name, "_right_on"));

        MultiPartBlockStateBuilder builder = getMultipartBuilder(block.get());


        for (Direction direction : Direction.Plane.HORIZONTAL) {
            int rotY = (int) direction.toYRot();
            logicGatePart(builder, base, direction, rotY);
            logicGatePart(builder, off, direction, rotY).condition(LogicGateBlock.POWERED, false);
            logicGatePart(builder, on, direction, rotY).condition(LogicGateBlock.POWERED, true);
            logicGatePart(builder, left, direction, rotY).condition(LogicGateBlock.INPUT_LEFT, false);
            logicGatePart(builder, leftOn, direction, rotY).condition(LogicGateBlock.INPUT_LEFT, true);
            logicGatePart(builder, right, direction, rotY).condition(LogicGateBlock.INPUT_RIGHT, false);
            logicGatePart(builder, rightOn, direction, rotY).condition(LogicGateBlock.INPUT_RIGHT, true);
        }
        generatedItem(block.get(), BlueprintItemModelProvider.itemTexture(block));
    }

    private void advancedLogicGateBlock(DeferredBlock<Block> block) {
        ResourceLocation name = modLoc("block/" + name(block.get()));

        ModelFile base = models().getExistingFile(modLoc("block/advanced_logic_gate"));

        ModelFile off = models().getExistingFile(name);
        ModelFile on = models().getExistingFile(suffix(name, "_on"));

        ModelFile left = models().getExistingFile(suffix(name, "_left"));
        ModelFile leftOn = models().getExistingFile(suffix(name, "_left_on"));

        ModelFile right = models().getExistingFile(suffix(name, "_right"));
        ModelFile rightOn = models().getExistingFile(suffix(name, "_right_on"));

        ModelFile back = models().getExistingFile(suffix(name, "_back"));
        ModelFile backOn = models().getExistingFile(suffix(name, "_back_on"));

        MultiPartBlockStateBuilder builder = getMultipartBuilder(block.get());

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            int rotY = (int) direction.toYRot();
            logicGatePart(builder, base, direction, rotY);
            logicGatePart(builder, off, direction, rotY).condition(AdvancedLogicGateBlock.POWERED, false);
            logicGatePart(builder, on, direction, rotY).condition(AdvancedLogicGateBlock.POWERED, true);
            logicGatePart(builder, left, direction, rotY).condition(AdvancedLogicGateBlock.INPUT_LEFT, false);
            logicGatePart(builder, leftOn, direction, rotY).condition(AdvancedLogicGateBlock.INPUT_LEFT, true);
            logicGatePart(builder, right, direction, rotY).condition(AdvancedLogicGateBlock.INPUT_RIGHT, false);
            logicGatePart(builder, rightOn, direction, rotY).condition(AdvancedLogicGateBlock.INPUT_RIGHT, true);
            logicGatePart(builder, back, direction, rotY).condition(AdvancedLogicGateBlock.INPUT_BACK, false);
            logicGatePart(builder, backOn, direction, rotY).condition(AdvancedLogicGateBlock.INPUT_BACK, true);
        }
        generatedItem(block.get(), BlueprintItemModelProvider.itemTexture(block));
    }

    private MultiPartBlockStateBuilder.PartBuilder logicGatePart(MultiPartBlockStateBuilder builder, ModelFile modelFile, Direction direction, int rotY) {
        return builder.part().modelFile(modelFile).rotationY(rotY).addModel().condition(BlockStateProperties.HORIZONTAL_FACING, direction);
    }

    private void globeBlock(Block block, ResourceLocation stand, ResourceLocation standTexture, ResourceLocation globe, ResourceLocation globeTexture, ResourceLocation particle, boolean ring) {
        String name = name(block);

        if (ring) {
            models().withExistingParent(name, globe)
                    .texture("north", suffix(globeTexture, "_north"))
                    .texture("east", suffix(globeTexture, "_east"))
                    .texture("south", suffix(globeTexture, "_south"))
                    .texture("west", suffix(globeTexture, "_west"))
                    .texture("up", suffix(globeTexture, "_top"))
                    .texture("down", suffix(globeTexture, "_bottom"))
                    .texture("ring", suffix(globeTexture, "_ring"));
        } else {
            models().withExistingParent(name, globe)
                    .texture("north", suffix(globeTexture, "_north"))
                    .texture("east", suffix(globeTexture, "_east"))
                    .texture("south", suffix(globeTexture, "_south"))
                    .texture("west", suffix(globeTexture, "_west"))
                    .texture("up", suffix(globeTexture, "_top"))
                    .texture("down", suffix(globeTexture, "_bottom"));
        }

        getVariantBuilder(block).forAllStatesExcept(state -> {
            Direction direction = state.getValue(GlobeBlock.FACING);

            ModelFile model = models().withExistingParent(name + "_stand", stand).texture("texture", standTexture).texture("particle", particle);

            return ConfiguredModel.builder().modelFile(model).rotationY(((int) direction.toYRot() + 180) % 360).build();
        }, GlobeBlock.GLOWING, GlobeBlock.POWERED, GlobeBlock.WATERLOGGED);
        if (ring) {
            itemModels().withExistingParent(name, globe)
                    .texture("north", suffix(globeTexture, "_north"))
                    .texture("east", suffix(globeTexture, "_east"))
                    .texture("south", suffix(globeTexture, "_south"))
                    .texture("west", suffix(globeTexture, "_west"))
                    .texture("up", suffix(globeTexture, "_top"))
                    .texture("down", suffix(globeTexture, "_bottom"))
                    .texture("ring", suffix(globeTexture, "_ring"));
        } else {
            itemModels().withExistingParent(name, globe)
                    .texture("north", suffix(globeTexture, "_north"))
                    .texture("east", suffix(globeTexture, "_east"))
                    .texture("south", suffix(globeTexture, "_south"))
                    .texture("west", suffix(globeTexture, "_west"))
                    .texture("up", suffix(globeTexture, "_top"))
                    .texture("down", suffix(globeTexture, "_bottom"));
        }
    }

    private void globeBlock(Block block, String stand, String standTexture, String globe, String globeTexture, String particle, boolean ring) {
        globeBlock(block, modLoc("block/" + stand), modLoc("block/" + standTexture), modLoc("block/" + globe), modLoc("block/globes/" + globeTexture), modLoc("block/" + particle), ring);
    }

    private void enderporterBlock(DeferredBlock<Block> block) {
        String name = name(block.get());
        for (int charge = 0; charge <= 4; charge++) {
            String textureName = name + "_side" + charge;
            String topTextureName = charge > 0 ? "" : "_off";
            String modelName = charge == 0 ? name : name + charge;
            ResourceLocation texture = modLoc("block/" + textureName);
            ResourceLocation topTexture = modLoc("block/" + "enderporter_top" + topTextureName);

            ModelFile model = models()
                    .withExistingParent(modelName, modLoc("block/template_enderporter"))
                    .texture("top", topTexture)
                    .texture("side", texture);

            getVariantBuilder(block.get()).partialState()
                    .with(EnderporterBlock.CHARGE, charge)
                    .modelForState().modelFile(model).addModel();

        }
        blockItem(block.get());
    }

    private void ropeLadderBlock(DeferredBlock<Block> block) {
        String name = name(block.get());
        ResourceLocation texture = blockTexture(block.get());

        getVariantBuilder(block.get()).forAllStatesExcept(state -> {
            Direction direction = state.getValue(RopeLadderBlock.FACING);
            boolean isTop = state.getValue(RopeLadderBlock.TOP);
            boolean isBottom = state.getValue(RopeLadderBlock.BOTTOM);

            ModelFile model = models()
                    .withExistingParent(name, mcLoc("block/ladder"))
                    .texture("particle", texture)
                    .texture("texture", texture);

            ModelFile topModel = models()
                    .withExistingParent(name + "_top", mcLoc("block/ladder"))
                    .texture("particle", suffix(texture, "_top"))
                    .texture("texture", suffix(texture, "_top"));

            ModelFile bottomModel = models()
                    .withExistingParent(name + "_bottom", mcLoc("block/ladder"))
                    .texture("particle", suffix(texture, "_bottom"))
                    .texture("texture", suffix(texture, "_bottom"));

            ModelFile modelFile = isTop ? topModel : isBottom ? bottomModel : model;

            return ConfiguredModel.builder().modelFile(modelFile).rotationY(((int) direction.toYRot() + 180) % 360).build();
        }, BlockStateProperties.WATERLOGGED);

        generatedItem(block.get(), texture);
    }

    public void glassPaneBlock(DeferredBlock<Block> pane, DeferredBlock<Block> glass) {
        Block block = pane.get();
        String name = name(block);

        ResourceLocation texture = blockTexture(glass.get());
        ResourceLocation edgeTexture = texture.withSuffix("_pane_top");

        ModelFile post = glassPaneBlock(name, "post").texture("pane", texture).texture("edge", edgeTexture);
        ModelFile side = glassPaneBlock(name, "side").texture("pane", texture).texture("edge", edgeTexture);
        ModelFile sideAlt = glassPaneBlock(name, "side_alt").texture("pane", texture).texture("edge", edgeTexture);
        ModelFile noSide = glassPaneBlock(name, "noside").texture("pane", texture);
        ModelFile noSideAlt = glassPaneBlock(name, "noside_alt").texture("pane", texture);

        this.glassPaneBlock(block, post, side, sideAlt, noSide, noSideAlt);
        this.generatedItem(block, prefix("block/", BlueprintItemModelProvider.key(glass.get())));
    }

    public void glassPaneBlock(Block block, ModelFile post, ModelFile side, ModelFile sideAlt, ModelFile noSide, ModelFile noSideAlt) {
        MultiPartBlockStateBuilder builder = getMultipartBuilder(block).part().modelFile(post).addModel().end();
        PipeBlock.PROPERTY_BY_DIRECTION.forEach((dir, value) -> {
            if (dir.getAxis().isHorizontal()) {
                builder.part().modelFile(dir == Direction.SOUTH || dir == Direction.WEST ? sideAlt : side).rotationY(dir.getAxis() == Axis.X ? 90 : 0).addModel().condition(value, true).end();
                builder.part().modelFile(dir == Direction.SOUTH || dir == Direction.EAST ? noSideAlt : noSide).rotationY(dir == Direction.WEST ? 270 : dir == Direction.SOUTH ? 90 : 0).addModel().condition(value, false).end();
            }
        });
    }

    public BlockModelBuilder glassPaneBlock(String name, String suffix) {
        return models().getBuilder(name + "_" + suffix).parent(new ModelFile.UncheckedModelFile(ResourceLocation.parse("block/template_glass_pane_" + suffix)));
    }

    private void litableLanternBlock(DeferredBlock<Block> block, ResourceLocation baseParent, ResourceLocation hangingParent) {
        String name = name(block.get());
        ResourceLocation baseTexture = blockTexture(block.get()), litTexture = suffix(baseTexture, "_on");

        getVariantBuilder(block.get()).forAllStates(state -> {
            boolean hanging = state.getValue(BlockStateProperties.HANGING);
            boolean lit = state.getValue(BlockStateProperties.LIT);

            ResourceLocation parent = hanging ? hangingParent : baseParent;
            ResourceLocation texture = lit ? litTexture : baseTexture;
            String modelName = hanging ? name + "_hanging" : lit ? name + "_on" : name;
            ModelFile model = models().withExistingParent(modelName, parent).texture("texture", texture);

            return ConfiguredModel.builder().modelFile(model).build();
        });

        generatedItem(block.get(), "item");
    }

    private void doubleOrnamentBlock(DeferredBlock<Block> block, ResourceLocation model) {
        String name = name(block.get());

        getVariantBuilder(block.get()).forAllStatesExcept(state -> {
            DoubleBlockHalf half = state.getValue(DoubleOrnamentBlock.HALF);
            Direction direction = state.getValue(DoubleOrnamentBlock.FACING);

            ModelFile lowerModel = models().withExistingParent(name + "_bottom", suffix(model, "_lower"));
            ModelFile upperModel = models().withExistingParent(name + "_top", suffix(model, "_upper"));

            ModelFile modelFile = half == DoubleBlockHalf.UPPER ? upperModel : lowerModel;

            return ConfiguredModel.builder().modelFile(modelFile).rotationY((int) direction.toYRot()).build();
        }, BlockStateProperties.WATERLOGGED);
        generatedItem(block.get(), "item");
    }

    private void paperLanternBlock(DeferredBlock<Block> block) {
        String name = name(block.get());
        ResourceLocation texture = blockTexture(block.get());

        getVariantBuilder(block.get()).forAllStatesExcept(state -> {
            boolean hanging = state.getValue(PaperLanternBlock.HANGING);

            ModelFile baseModel = models().withExistingParent(name, modLoc("block/template_paper_lantern")).texture("texture", texture);
            ModelFile hangingModel = models().withExistingParent(name + "_hanging", modLoc("block/template_hanging_paper_lantern")).texture("texture", texture);
            ModelFile modelFile = hanging ? hangingModel : baseModel;

            return ConfiguredModel.builder().modelFile(modelFile).build();
        }, BlockStateProperties.WATERLOGGED);
        generatedItem(block.get(), "item");
    }

    private void lockBlock(DeferredBlock<Block> block) {
        String name = name(block.get());
        ResourceLocation texture = blockTexture(block.get());

        getVariantBuilder(block.get()).forAllStates(state -> {
            boolean powered = state.getValue(LockBlock.POWERED);

            ModelFile baseModel = models().cubeAll(name, texture);
            ModelFile poweredModel = models().cubeAll(name + "_on", suffix(texture, "_on"));
            ModelFile modelFile = powered ? poweredModel : baseModel;

            return ConfiguredModel.builder().modelFile(modelFile).build();
        });
        blockItem(block);
    }

    private void safeBlock(DeferredBlock<Block> block) {
        String name = name(block.get());
        ResourceLocation texture = blockTexture(block.get());
        ResourceLocation frontTexture = suffix(texture, "_front");
        ResourceLocation sideTexture = suffix(texture, "_side");

        getVariantBuilder(block.get()).forAllStates(state -> {
            Direction direction = state.getValue(SafeBlock.FACING);
            boolean open = state.getValue(SafeBlock.OPEN);

            ModelFile baseModel = models().orientable(name, sideTexture, frontTexture, sideTexture);
            ModelFile openModel = models().orientable(name + "_open", sideTexture, suffix(frontTexture, "_open"), sideTexture);
            ModelFile modelFile = open ? openModel : baseModel;

            return ConfiguredModel.builder().modelFile(modelFile).rotationY((int) direction.toYRot()).build();
        });
        blockItem(block.get());
    }

    private void spikeBlock(DeferredBlock<Block> block) {
        String name = name(block.get());

        getVariantBuilder(block.get()).forAllStates(state -> {
            boolean powered = state.getValue(SpikeBlock.POWERED);
            ModelFile modelFile = models().getExistingFile(powered ? modLoc("block/" + name + "_on") : modLoc("block/" + name));

            return ConfiguredModel.builder().modelFile(modelFile).build();
        });
        generatedItem(block.get(), BlueprintItemModelProvider.itemTexture(block));
    }

    private void randomizerBlock(DeferredBlock<Block> block) {
        String name = name(block.get());

        getVariantBuilder(block.get()).forAllStatesExcept(state -> {
            Direction direction = state.getValue(RandomizerBlock.FACING);
            RandomizerOutput output = state.getValue(RandomizerBlock.OUTPUT);

            String suffix = output == RandomizerOutput.NONE ? "" : "_" + output.getSerializedName();

            ModelFile modelFile = models().getExistingFile(modLoc("block/" + name + suffix));

            return ConfiguredModel.builder().modelFile(modelFile).rotationY((int) direction.toYRot()).build();
        }, BlockStateProperties.POWERED);
        generatedItem(block.get(), BlueprintItemModelProvider.itemTexture(block));
    }

    private void equalizerBlock(DeferredBlock<Block> block) {
        String name = name(block.get());

        getVariantBuilder(block.get()).forAllStates(state -> {
            Direction direction = state.getValue(EqualizerBlock.FACING);
            int power = state.getValue(EqualizerBlock.POWER);
            boolean powered = state.getValue(EqualizerBlock.POWERED);
            String modelName = power == 0 ? name : name + "_" + power;
            String on = powered ? "_on" : "";

            ModelFile modelFile = models().getExistingFile(modLoc("block/" + modelName + on));

            return ConfiguredModel.builder().modelFile(modelFile).rotationY((int) direction.toYRot()).build();
        });
        generatedItem(block.get(), BlueprintItemModelProvider.itemTexture(block));
    }

    private void feedingTroughBlock(DeferredBlock<Block> block) {
        String name = name(block.get());

        getVariantBuilder(block.get()).forAllStates(state -> {
            int layer = state.getValue(FeedingTroughBlock.LAYERS);

            ModelFile modelFile = models().getExistingFile(modLoc("block/" + (layer == 0 ? name : name + layer)));
            return ConfiguredModel.builder().modelFile(modelFile).build();
        });
        blockItem(block.get());
    }

    public void customChainBlock(DeferredBlock<Block> chainBlock, ResourceLocation parent) {
        Block block = chainBlock.get();
        ModelFile chain = models().withExistingParent(name(block), parent).texture("all", blockTexture(block)).renderType("cutout");
        this.getVariantBuilder(block).forAllStatesExcept(state -> {
            Axis axis = state.getValue(BlockStateProperties.AXIS);

            int rotX = axis.isHorizontal() ? 90 : 0;
            int rotY = axis == Axis.X ? 90 : 0;

            return ConfiguredModel.builder().modelFile(chain).rotationX(rotX).rotationY(rotY).build();
        }, BlockStateProperties.WATERLOGGED);
        this.generatedItem(block, "item");
    }

    public void ingotBlock(DeferredBlock<Block> registryObject) {
        Block block = registryObject.get();

        MultiPartBlockStateBuilder builder = this.getMultipartBuilder(block);
        this.addIngotLayer(builder, block, 1, 1, 2, 3);
        this.addIngotLayer(builder, block, 2, 2, 3);
        this.addIngotLayer(builder, block, 3, 3);
        this.addIngotLayer(builder, block, 4);

        this.placedItemModel(block);
    }

    public void placedItemModel(Block block) {
        this.itemModels().withExistingParent(BuiltInRegistries.BLOCK.getKey(block).withSuffix("_placed").getPath(), "item/generated").texture("layer0", BuiltInRegistries.ITEM.getKey(Items.BARRIER).withPrefix("item/"));
    }

    public void addIngotLayer(MultiPartBlockStateBuilder builder, Block block, int i, Integer... nums) {
        this.addIngotModel(builder, block, IngotLayer.LEFT, Axis.X, i, nums);
        this.addIngotModel(builder, block, IngotLayer.RIGHT, Axis.X, i, nums);
        this.addIngotModel(builder, block, IngotLayer.LEFT, Axis.Z, i, nums);
        this.addIngotModel(builder, block, IngotLayer.RIGHT, Axis.Z, i, nums);
    }

    public void addIngotModel(MultiPartBlockStateBuilder builder, Block block, IngotLayer ingotLayer, Axis axis, int layer, Integer... nums) {
        Axis visualAxis = IngotBlock.getAxisForLayer(layer, axis);
        String name = "_" + ingotLayer.getSerializedName() + "_" + visualAxis.getSerializedName() + "_layer" + layer;

        ResourceLocation parentLocation = CavernsAndChasms.location("block/template_ingot" + name);

        BlockModelBuilder model = models().getBuilder(name(block) + name)
                .parent(new ModelFile.UncheckedModelFile(parentLocation))
                .texture("ingot", blockTexture(block).toString().replace("waxed_", ""));

        if (nums.length > 0) {
            builder.part().modelFile(model).addModel().useOr()
                    .nestedGroup().condition(IngotBlock.AXIS, axis).condition(IngotBlock.LAYERS, layer - 1).condition(IngotBlock.TOP_INGOT, ingotLayer, IngotLayer.BOTH).end()
                    .nestedGroup().condition(IngotBlock.AXIS, axis).condition(IngotBlock.LAYERS, nums).end();
        } else {
            builder.part().modelFile(model).addModel()
                    .condition(IngotBlock.AXIS, axis).condition(IngotBlock.LAYERS, layer - 1).condition(IngotBlock.TOP_INGOT, ingotLayer, IngotLayer.BOTH);
        }
    }

    public void sugarCaneBlock(DeferredBlock<Block> block) {
        String name = name(block.get());
        ResourceLocation texture = blockTexture(block.get());

        axisBlock((RotatedPillarBlock) block.get(),
                tintedCubeColumn(name, texture, suffix(texture, "_top")),
                tintedCubeColumnHorizontal(name + "_horizontal", texture, suffix(texture, "_top")));
        blockItem(block);

    }

    public BlockModelBuilder tintedCubeColumn(String name, ResourceLocation side, ResourceLocation end) {
        return models().withExistingParent(name, PantzMod.location("block/tinted_cube_column"))
                .texture("side", side)
                .texture("end", end);
    }

    public BlockModelBuilder tintedCubeColumnHorizontal(String name, ResourceLocation side, ResourceLocation end) {
        return models().withExistingParent(name, PantzMod.location("block/tinted_cube_column_horizontal"))
                .texture("side", side)
                .texture("end", end);
    }
}
