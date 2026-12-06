package pantz.mod.core.other;

import net.minecraft.data.BlockFamily;

import static pantz.mod.core.registry.PMBlocks.*;

public class PMBlockFamilies {
    public static final BlockFamily STEEL_BRICKS_FAMILY = new BlockFamily.Builder(STEEL_BRICKS.get()).stairs(STEEL_BRICK_STAIRS.get()).slab(STEEL_BRICK_SLAB.get()).wall(STEEL_BRICK_WALL.get()).chiseled(CHISELED_STEEL_BRICKS.get()).getFamily();

}
