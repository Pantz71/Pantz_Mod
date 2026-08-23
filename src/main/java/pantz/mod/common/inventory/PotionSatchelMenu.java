package pantz.mod.common.inventory;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.UseAnim;
import pantz.mod.core.registry.PMMenuTypes;

public class PotionSatchelMenu extends ItemContainerMenu {
    private final Container container;

    public PotionSatchelMenu(int id, Inventory inv) {
        this(id, inv, new SimpleContainer(23), null);
    }

    public PotionSatchelMenu(int id, Inventory inv, Container container, SoundEvent closeSound) {
        super(PMMenuTypes.POTION_SATCHEL.get(), id, closeSound);
        this.container = container;
        checkContainerSize(container, 23);

        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 5; ++col) {
                this.addSlot(new PotionSlot(container, col + row * 5, 44 + col * 18, 18 + row * 18));
            }
        }

        for (int row = 0; row < 8; ++row) {
            this.addSlot(new DrinkablePotionSlot(container, 15 + row, -24, 8 + row * 18));
        }

        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }

        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(inv, col, 8 + col * 18, 142));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);

        if (slot.hasItem()) return ItemStack.EMPTY;

        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        int containerSize = this.container.getContainerSize();

        if (index < containerSize) {
            if (!this.moveItemStackTo(stack, containerSize, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!(stack.getItem() instanceof PotionItem)) return ItemStack.EMPTY;

            if (stack.getUseAnimation() == UseAnim.DRINK && this.moveItemStackTo(stack, 15, 23, false)) {
                updateSlot(slot, stack);
                return copy;
            }

            if (!this.moveItemStackTo(stack, 0, 15, false)) return ItemStack.EMPTY;

        }

        return copy;
    }

    private void updateSlot(Slot slot, ItemStack itemstack) {
        if (itemstack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    private static class PotionSlot extends Slot {
        public PotionSlot(Container pContainer, int pSlot, int pX, int pY) {
            super(pContainer, pSlot, pX, pY);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.getItem() instanceof PotionItem;
        }
    }
    
    private static class DrinkablePotionSlot extends Slot {
        public DrinkablePotionSlot(Container pContainer, int pSlot, int pX, int pY) {
            super(pContainer, pSlot, pX, pY);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.is(Items.POTION);
        }
    }
}
