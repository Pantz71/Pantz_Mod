package pantz.mod.common.item;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.SeededContainerLoot;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import pantz.mod.core.other.PMLootContextParamSets;

public abstract class ContainerItem extends Item {
    public ContainerItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int size = this.getContainerSize(stack);
        NonNullList<ItemStack> itemStorage = NonNullList.withSize(size, ItemStack.EMPTY);
        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        SimpleContainer container = new SimpleContainer(itemStorage.toArray(new ItemStack[0])) {
            @Override
            public boolean canPlaceItem(int index, ItemStack itemStack) {
                return mayPlace(index, itemStack);
            }

            @Override
            public void setChanged() {
                super.setChanged();
                stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(this.getItems()));
            }
        };

        if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) return InteractionResultHolder.success(stack);
        if (contents == null) return InteractionResultHolder.pass(stack);
        contents.copyInto(itemStorage);

        if (this.trySetLootTable(stack, container, serverPlayer)) return InteractionResultHolder.pass(stack);
        loadInventory(stack, container);
        serverPlayer.openMenu(new SimpleMenuProvider((id, inv, pl) -> this.createMenu(id, inv, container, this.closeSound()), stack.getHoverName()));

        if (this.openSound() == null) return InteractionResultHolder.pass(stack);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), openSound(), SoundSource.PLAYERS);

        return InteractionResultHolder.consume(stack);
    }

    protected boolean trySetLootTable(ItemStack stack, SimpleContainer container, ServerPlayer serverPlayer) {
        SeededContainerLoot containerLoot = stack.remove(DataComponents.CONTAINER_LOOT);
        if (containerLoot == null) return false;

        LootTable loot = serverPlayer.getServer().reloadableRegistries().getLootTable(containerLoot.lootTable());
        LootParams lootParams = new LootParams.Builder(serverPlayer.serverLevel())
                .withParameter(LootContextParams.ORIGIN, serverPlayer.position())
                .withParameter(LootContextParams.THIS_ENTITY, serverPlayer)
                .create(PMLootContextParamSets.CONTAINER_ITEM);

        SimpleContainer tempContainer = new SimpleContainer(container.getContainerSize());
        loot.fill(tempContainer, lootParams, containerLoot.seed());
        container.clearContent();

        for (int i = 0; i < tempContainer.getContainerSize(); i++) {
            ItemStack lootStack = tempContainer.getItem(i);
            if (lootStack.isEmpty()) continue;
            putItem(container, serverPlayer, i, lootStack);
        }

        saveInventory(stack, container);
        return true;
    }

    private void putItem(SimpleContainer container, ServerPlayer player, int preferredSlot, ItemStack stack) {
        if (!this.mayPlace(preferredSlot, stack)) return;
        container.setItem(preferredSlot, stack);

        for (int targetSlot = 0; targetSlot < container.getContainerSize(); targetSlot++) {
            if (!container.getItem(targetSlot).isEmpty() || !this.mayPlace(targetSlot, stack)) continue;
            container.setItem(targetSlot, stack);
            return;
        }

        player.drop(stack, false);
    }

    protected static void loadInventory(ItemStack stack, SimpleContainer container) {
        ItemContainerContents contents = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        container.clearContent();
        for (int i = 0; i < Math.min(contents.getSlots(), container.getContainerSize()); i++) {
            ItemStack item = contents.getStackInSlot(i);
            if (item.isEmpty()) continue;
            container.setItem(i, item);
        }
    }

    protected static void saveInventory(ItemStack stack, SimpleContainer container) {
        NonNullList<ItemStack> list = NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            list.set(slot, container.getItem(slot));
        }
        stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(list));
    }

    protected abstract boolean mayPlace(int index, ItemStack stack);

    protected abstract int getContainerSize(ItemStack stack);

    public abstract AbstractContainerMenu createMenu(int containerId, Inventory inv, SimpleContainer container, SoundEvent closeSound);


    protected abstract SoundEvent openSound();

    protected abstract SoundEvent closeSound();
}
