package pantz.mod.core.other;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import pantz.mod.common.block.EnderporterBlock;
import pantz.mod.core.PantzMod;
import pantz.mod.core.registry.PMSoundEvents;
import pantz.mod.core.registry.PMSoundEvents.PMSoundTypes;

import java.util.function.ToIntFunction;

public class PMProperties {
    public static final BlockSetType STEEL = BlockSetType.register(new BlockSetType(PantzMod.MOD_ID + ":steel", false, false, false, BlockSetType.PressurePlateSensitivity.EVERYTHING, PMSoundTypes.STEEL, PMSoundEvents.STEEL_DOOR_CLOSE.get(), PMSoundEvents.STEEL_DOOR_OPEN.get(), PMSoundEvents.STEEL_TRAPDOOR_CLOSE.get(), PMSoundEvents.STEEL_TRAPDOOR_OPEN.get(), SoundEvents.METAL_PRESSURE_PLATE_CLICK_OFF, SoundEvents.METAL_PRESSURE_PLATE_CLICK_ON, SoundEvents.STONE_BUTTON_CLICK_OFF, SoundEvents.STONE_BUTTON_CLICK_ON));

    public static final BlockBehaviour.Properties STEEL_BLOCK = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.IRON_XYLOPHONE).requiresCorrectToolForDrops().sound(PMSoundTypes.STEEL).strength(3.0f, 6.0f);
    public static final BlockBehaviour.Properties STEEL_DOOR = BlockBehaviour.Properties.of().requiresCorrectToolForDrops().strength(5.0F).noOcclusion().pushReaction(PushReaction.DESTROY).mapColor(MapColor.COLOR_GRAY);
    public static final BlockBehaviour.Properties STEEL_TRAPDOOR = BlockBehaviour.Properties.of().requiresCorrectToolForDrops().strength(5.0F).noOcclusion().isValidSpawn(PMProperties::never).mapColor(MapColor.COLOR_GRAY);
    public static final BlockBehaviour.Properties STEEL_BARS = BlockBehaviour.Properties.of().requiresCorrectToolForDrops().strength(5.0F, 6.0F).sound(PMSoundTypes.STEEL).noOcclusion();
    public static final BlockBehaviour.Properties STEEL_CHAIN = BlockBehaviour.Properties.of().forceSolidOn().requiresCorrectToolForDrops().strength(5.0F, 6.0F).sound(PMSoundTypes.STEEL_CHAIN).noOcclusion();
    public static final BlockBehaviour.Properties STEEL_LANTERN = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).forceSolidOn().requiresCorrectToolForDrops().strength(3.5F).sound(PMSoundTypes.STEEL_LANTERN).lightLevel(litBlockEmission(15));
    public static final BlockBehaviour.Properties STEEL_PLATED_BRICKS = platedBricks(MapColor.COLOR_GRAY, PMSoundTypes.STEEL);

    public static final BlockBehaviour.Properties SULFUR = BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(5.0F, 6.0F).mapColor(MapColor.COLOR_YELLOW).sound(SoundType.STONE).lightLevel(litBlockEmission(12)).randomTicks();
    public static final BlockBehaviour.Properties SULFUR_BLOCK = BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(5.0F, 6.0F).mapColor(MapColor.COLOR_YELLOW).sound(SoundType.STONE);
    public static final BlockBehaviour.Properties SULFUR_LAMP = BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(5.0F, 6.0F).mapColor(MapColor.COLOR_YELLOW).sound(SoundType.STONE).lightLevel(light -> 15);

    public static final BlockBehaviour.Properties SULFUR_CLUSTER = BlockBehaviour.Properties.of().randomTicks().mapColor(MapColor.COLOR_YELLOW).forceSolidOn().noOcclusion().sound(SoundType.AMETHYST_CLUSTER).strength(1.5F).pushReaction(PushReaction.DESTROY).lightLevel(light -> 12);
    public static final BlockBehaviour.Properties SMALL_SULFUR_BUD = BlockBehaviour.Properties.of().randomTicks().mapColor(MapColor.COLOR_YELLOW).forceSolidOn().noOcclusion().sound(SoundType.SMALL_AMETHYST_BUD).strength(1.5F).pushReaction(PushReaction.DESTROY).lightLevel(light -> 3);
    public static final BlockBehaviour.Properties MEDIUM_SULFUR_BUD = BlockBehaviour.Properties.of().randomTicks().mapColor(MapColor.COLOR_YELLOW).forceSolidOn().noOcclusion().sound(SoundType.MEDIUM_AMETHYST_BUD).strength(1.5F).pushReaction(PushReaction.DESTROY).lightLevel(light -> 6);
    public static final BlockBehaviour.Properties LARGE_SULFUR_BUD = BlockBehaviour.Properties.of().randomTicks().mapColor(MapColor.COLOR_YELLOW).forceSolidOn().noOcclusion().sound(SoundType.LARGE_AMETHYST_BUD).strength(1.5F).pushReaction(PushReaction.DESTROY).lightLevel(light -> 9);

    public static final BlockBehaviour.Properties PEDESTAL = BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f).sound(SoundType.STONE);
    public static final BlockBehaviour.Properties DEEPSLATE_PEDESTAL = BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0f, 6.0f).sound(SoundType.DEEPSLATE);
    public static final BlockBehaviour.Properties BLACKSTONE_PEDESTAL = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f).sound(SoundType.STONE);
    public static final BlockBehaviour.Properties QUARTZ_PEDESTAL = BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f).sound(SoundType.STONE);
    public static final BlockBehaviour.Properties PURPUR_PEDESTAL = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_MAGENTA).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f).sound(SoundType.STONE);
    public static final BlockBehaviour.Properties PRISMARINE_PEDESTAL = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f).sound(SoundType.STONE);

    public static final BlockBehaviour.Properties ENDER_SCANNER = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0f, 1200.0f);
    public static final BlockBehaviour.Properties REDSTONE_CONFIGURATOR = BlockBehaviour.Properties.of().strength(3.5F, 6.0f).sound(PMSoundTypes.STEEL).instrument(NoteBlockInstrument.XYLOPHONE).mapColor(MapColor.METAL).isRedstoneConductor(PMProperties::never);
    public static final BlockBehaviour.Properties WEATHER_DETECTOR = BlockBehaviour.Properties.of().requiresCorrectToolForDrops().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(0.2F).sound(SoundType.STONE);
    public static final BlockBehaviour.Properties ENTITY_DETECTOR = BlockBehaviour.Properties.of().requiresCorrectToolForDrops().mapColor(MapColor.TERRACOTTA_LIGHT_BLUE).instrument(NoteBlockInstrument.BASEDRUM).strength(0.2F).sound(SoundType.STONE);
    public static final BlockBehaviour.Properties POWER_DISPLAYER = BlockBehaviour.Properties.of().strength(0.3F).sound(SoundType.TUFF).instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.TERRACOTTA_GRAY);
    public static final BlockBehaviour.Properties DIODE = BlockBehaviour.Properties.of().instabreak().sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY);
    public static final BlockBehaviour.Properties ADVANCED_DIODE = BlockBehaviour.Properties.of().instabreak().sound(PMSoundTypes.STEEL).pushReaction(PushReaction.DESTROY);
    public static final BlockBehaviour.Properties GLOBE = BlockBehaviour.Properties.of().sound(SoundType.METAL).strength(2.0f).noOcclusion();
    public static final BlockBehaviour.Properties METAL_GLOBE = BlockBehaviour.Properties.of().sound(PMSoundTypes.STEEL).strength(2.0f).noOcclusion();
    public static final BlockBehaviour.Properties COPPER_GLOBE = BlockBehaviour.Properties.of().sound(SoundType.COPPER).strength(2.0f).noOcclusion();
    public static final BlockBehaviour.Properties AMETHYST_GLOBE = BlockBehaviour.Properties.of().sound(SoundType.AMETHYST).strength(2.0f).noOcclusion();

    public static final BlockBehaviour.Properties REDSTONE_LAMP = BlockBehaviour.Properties.of().lightLevel(litBlockEmission(15)).strength(0.3F).sound(SoundType.GLASS).isValidSpawn(PMProperties::always);

    public static final BlockBehaviour.Properties ITEM_STAND = BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instabreak().noOcclusion();
    public static final BlockBehaviour.Properties TRASH_CAN = BlockBehaviour.Properties.of().strength(4.5f, 6f).sound(PMSoundTypes.STEEL).instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.METAL);
    public static final BlockBehaviour.Properties ENDERPORTER = BlockBehaviour.Properties.of().strength(2.0f, 6.0f).mapColor(MapColor.SAND).sound(SoundType.STONE).lightLevel(light -> EnderporterBlock.getScaledChargeLevel(light, 15));

    public static final BlockBehaviour.Properties CHORUS_GLASS = BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion().isValidSpawn(PMProperties::never).isRedstoneConductor(PMProperties::never).isSuffocating(PMProperties::never).isViewBlocking(PMProperties::never).strength(0.5f).mapColor(MapColor.QUARTZ).noCollission();
    public static final BlockBehaviour.Properties CHORUS_GLASS_PANE = BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion().strength(0.5f).mapColor(MapColor.COLOR_MAGENTA).noCollission();
    public static final BlockBehaviour.Properties SOUL_GLASS = BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(PMSoundTypes.SOUL_GLASS).noOcclusion().isValidSpawn(PMProperties::never).isRedstoneConductor(PMProperties::never).isSuffocating(PMProperties::never).isViewBlocking(PMProperties::never).strength(0.5f).mapColor(MapColor.LAPIS);
    public static final BlockBehaviour.Properties SOUL_GLASS_PANE = BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(PMSoundTypes.SOUL_GLASS).noOcclusion().strength(0.5f).mapColor(MapColor.COLOR_BROWN);
    public static final BlockBehaviour.Properties ECHO_GLASS = BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(PMSoundTypes.ECHO_GLASS).noOcclusion().isValidSpawn(PMProperties::never).isRedstoneConductor(PMProperties::never).isSuffocating(PMProperties::never).isViewBlocking(PMProperties::never).strength(0.5f).mapColor(MapColor.COLOR_RED);
    public static final BlockBehaviour.Properties ECHO_GLASS_PANE = BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(PMSoundTypes.ECHO_GLASS).noOcclusion().strength(0.5f).mapColor(MapColor.COLOR_BLACK);

    public static final BlockBehaviour.Properties PAPER_LANTERN = BlockBehaviour.Properties.of().lightLevel(light -> 15).strength(0.3f).sound(SoundType.WOOL).mapColor(MapColor.GOLD).forceSolidOn().ignitedByLava();
    public static final BlockBehaviour.Properties ORNAMENT = BlockBehaviour.Properties.of().instabreak().sound(SoundType.WOOL).mapColor(MapColor.COLOR_RED).ignitedByLava().isSuffocating(PMProperties::never).isViewBlocking(PMProperties::never).isRedstoneConductor(PMProperties::never).isValidSpawn(PMProperties::never).noCollission().pushReaction(PushReaction.DESTROY);

    public static final BlockBehaviour.Properties LOCK = BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(3.0f, 4.5f).instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD);
    public static final BlockBehaviour.Properties UNIVERSAL_LOCK = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(3.0f, 4.5f).instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD);
    public static final BlockBehaviour.Properties SAFE = BlockBehaviour.Properties.of().requiresCorrectToolForDrops().mapColor(MapColor.COLOR_BLACK).strength(50.0f, 2000.0f).pushReaction(PushReaction.BLOCK).instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE);
    public static final BlockBehaviour.Properties SPIKE = BlockBehaviour.Properties.of().requiresCorrectToolForDrops().mapColor(MapColor.COLOR_GRAY).strength(3.0f, 5.0f).sound(SoundType.STONE).isSuffocating(PMProperties::never).isViewBlocking(PMProperties::never).isRedstoneConductor(PMProperties::never).isValidSpawn(PMProperties::never);
    public static final BlockBehaviour.Properties SPRINKLER = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(3.0f, 4.5f).sound(SoundType.WOOD).isSuffocating(PMProperties::never).isViewBlocking(PMProperties::never).isRedstoneConductor(PMProperties::never).isValidSpawn(PMProperties::never).ignitedByLava();
    public static final BlockBehaviour.Properties TROUGH = BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(3.0f, 4.5f).sound(SoundType.WOOD).isSuffocating(PMProperties::never).isViewBlocking(PMProperties::never).isRedstoneConductor(PMProperties::never).isValidSpawn(PMProperties::never).ignitedByLava();

    public static final BlockBehaviour.Properties LEATHER_BLOCK = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(3.0f, 4.5f).sound(SoundType.WOOL).instrument(NoteBlockInstrument.GUITAR);
    public static final BlockBehaviour.Properties RABBIT_HIDE_BLOCK = BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(3.0f, 4.5f).sound(SoundType.WOOL).instrument(NoteBlockInstrument.GUITAR);
    public static final BlockBehaviour.Properties MEMBRANE_BLOCK = BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(3.0f, 4.5f).sound(SoundType.WOOL).instrument(NoteBlockInstrument.GUITAR);
    public static final BlockBehaviour.Properties SUGAR_BLOCK = BlockBehaviour.Properties.of().mapColor(DyeColor.WHITE).strength(0.5f).instrument(NoteBlockInstrument.SNARE).sound(SoundType.SAND).randomTicks();
    public static final BlockBehaviour.Properties FEATHER_BLOCK = BlockBehaviour.Properties.of().mapColor(DyeColor.WHITE).strength(0.8f).instrument(NoteBlockInstrument.GUITAR).sound(SoundType.WOOL).ignitedByLava();
    public static final BlockBehaviour.Properties SUGAR_CANE_BLOCK = BlockBehaviour.Properties.of().mapColor(DyeColor.LIME).strength(1f).instrument(NoteBlockInstrument.BANJO).sound(SoundType.GRASS);
    public static final BlockBehaviour.Properties FIERY_LAMP = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(3.0f, 4.5f).instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).requiresCorrectToolForDrops().lightLevel(light -> 15);

    public static boolean never(BlockState state, BlockGetter blockGetter, BlockPos pos) {
        return false;
    }

    public static boolean always(BlockState state, BlockGetter getter, BlockPos pos) {
        return true;
    }

    public static boolean always(BlockState state, BlockGetter blockGetter, BlockPos pos, EntityType<?> entityType) {
        return true;
    }

    public static boolean never(BlockState state, BlockGetter blockGetter, BlockPos pos, EntityType<?> entityType) {
        return false;
    }

    public static BlockBehaviour.Properties platedBricks(MapColor color, SoundType soundType) {
        return BlockBehaviour.Properties.of().mapColor(color).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0F, 6.0F).sound(soundType);
    }

    public static ToIntFunction<BlockState> litBlockEmission(int value) {
        return lit -> lit.getValue(BlockStateProperties.LIT) ? value : 0;
    }
}
