package pantz.mod.common.utils;

import net.minecraft.world.phys.shapes.CollisionContext;

public interface ICollidableBlock {
    boolean isAllowedToPass(CollisionContext context);
}
