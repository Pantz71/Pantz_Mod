package pantz.mod.common.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandler;
import pantz.mod.common.block.PedestalBlock;
import pantz.mod.common.block.entity.PedestalBlockEntity;

public class PedestalItemHandler implements IItemHandler {
    private final PedestalBlockEntity pedestal;

    public PedestalItemHandler(PedestalBlockEntity pedestal) {
        this.pedestal = pedestal;
    }

    private IItemHandler getHandler() {
        Level level = pedestal.getLevel();
        if (level != null) {
            BlockPos pos = pedestal.getBlockPos();
            PedestalBlockEntity top = PedestalBlock.topBlockEntity(level, pos);
            if (top != null) {
                return top.getItemHandler();
            }
        }
        return pedestal.getItemHandler();
    }

    @Override
    public int getSlots() {
        return 1;
    }

    @Override
    public ItemStack getStackInSlot(int i) {
        return getHandler().getStackInSlot(i);
    }

    @Override
    public ItemStack insertItem(int i, ItemStack itemStack, boolean b) {
        return getHandler().insertItem(i, itemStack, b);
    }

    @Override
    public ItemStack extractItem(int i, int i1, boolean b) {
        return getHandler().extractItem(i, i1, b);
    }

    @Override
    public int getSlotLimit(int i) {
        return getHandler().getSlotLimit(i);
    }

    @Override
    public boolean isItemValid(int i, ItemStack itemStack) {
        return getHandler().isItemValid(i, itemStack);
    }
}
