package pantz.mod.common.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import pantz.mod.common.block.FeedingTroughBlock;
import pantz.mod.common.inventory.FeedingTroughMenu;
import pantz.mod.core.registry.PMBlockEntityTypes;

public class FeedingTroughBlockEntity extends RandomizableContainerBlockEntity {
    private NonNullList<ItemStack> items = NonNullList.withSize(24, ItemStack.EMPTY);

    public FeedingTroughBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(PMBlockEntityTypes.FEEDING_TROUGH.get(), pPos, pBlockState);
    }


    public boolean isFood(Animal animal) {
        return findFoodSlot(animal) >= 0;
    }

    public boolean tryFeedingAnimals(Animal animal, boolean isAdult) {
        if (this.level == null || this.level.isClientSide()) return false;

        int slot = findFoodSlot(animal);
        if (slot < 0) return false;

        this.items.get(slot).shrink(1);
        setChanged();

        this.level.broadcastEntityEvent(animal, (byte) 18);
        animal.playSound(SoundEvents.GENERIC_EAT);

        if (isAdult) {
            animal.setInLove(null);
        } else {
            animal.ageUp(AgeableMob.getSpeedUpSecondsWhenFeeding(-animal.getAge()), true);
        }
        return true;
    }

    private int findFoodSlot(Animal animal) {
        unpackLootTable(null);
        for (int i = 0; i < this.items.size(); i++) {
            ItemStack stack = this.items.get(i);
            if (!stack.isEmpty() && animal.isFood(stack)) return i;
        }
        return -1;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        updateLayers();
    }

    private void updateLayers() {
        if (this.level == null || this.level.isClientSide()) return;

        BlockState state = getBlockState();
        if (!state.hasProperty(FeedingTroughBlock.LAYERS)) return;

        int layers = getLayer();
        if (state.getValue(FeedingTroughBlock.LAYERS) != layers) {
            this.level.setBlock(this.worldPosition, state.setValue(FeedingTroughBlock.LAYERS, layers), Block.UPDATE_CLIENTS);
        }
    }

    private int getLayer() {
        int limit = getMaxStackSize();
        double filled = 0;
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                filled += (double) stack.getCount() / Math.min(limit, stack.getMaxStackSize());
            }
        }
        if (filled == 0) return 0;
        return Mth.clamp(Mth.ceil(filled * 4 / 24), 1, 4);
    }

    public void drops() {
        if (this.level == null || this.level.isClientSide()) return;
        unpackLootTable(null);
        Containers.dropContents(this.level, this.worldPosition, this);
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack result = super.removeItem(slot, amount);
        this.updateLayers();
        return result;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
        setChanged();
        updateLayers();
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.unpackLootTable(null);
        this.getItems().set(slot, stack);
        if (stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
        }
        this.setChanged();
        this.updateLayers();
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.pantz_mod.feeding_trough");
    }

    @Override
    protected AbstractContainerMenu createMenu(int pContainerId, Inventory pInventory) {
        return new FeedingTroughMenu(pContainerId, pInventory, this);
    }

    @Override
    public int getContainerSize() {
        return 24;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level != null && !this.level.isClientSide()) {
            this.unpackLootTable(null);
        }
        updateLayers();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        if (!this.tryLoadLootTable(tag)) {
            ContainerHelper.loadAllItems(tag, this.items, registries);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!this.trySaveLootTable(tag)) {
            ContainerHelper.saveAllItems(tag, this.items, registries);
        }
    }
}
