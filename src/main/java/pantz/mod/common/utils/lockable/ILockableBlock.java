package pantz.mod.common.utils.lockable;

import net.minecraft.world.item.ItemStack;

public interface ILockableBlock {
    boolean isValidItem(ItemStack stack);
}
