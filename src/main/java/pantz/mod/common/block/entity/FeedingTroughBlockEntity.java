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
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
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

    private void updateLayers() {
        if (this.level == null || level.isClientSide()) return;
        int layers = getLayers();

        if (getBlockState().hasProperty(FeedingTroughBlock.LAYERS) && getBlockState().getValue(FeedingTroughBlock.LAYERS) != layers) {
            this.level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(FeedingTroughBlock.LAYERS, layers));
        }

    }

    private int getLayers() {
        int containerSize = this.getContainerSize();
        if (containerSize == 0) return 0;

        boolean hasItems = false;
        float filled = 0.0f;

        for (int i = 0; i < containerSize; ++i) {
            ItemStack stack = this.getItem(i);

            if (stack.isEmpty()) continue;
            int maxStack = Math.min(this.getMaxStackSize(), stack.getMaxStackSize());
            filled += (float) stack.getCount() / (float) maxStack;
            hasItems = true;

        }

        if (!hasItems) return 0;
        float averageFill = filled / containerSize;
        return Mth.clamp(Mth.ceil(averageFill * 4.0F), 1, 4);
    }

    public void tryFeedingAnimals(Animal animal, boolean isAdult) {
        this.unpackLootTable(null);

        for (int i = 0; i < this.getContainerSize(); i++) {
            ItemStack stack = this.getItem(i);
            if (stack.isEmpty() || !animal.isFood(stack)) continue;

            stack.shrink(1);
            this.setChanged();

            if (this.level == null || this.level.isClientSide()) continue;
            this.level.broadcastEntityEvent(animal, (byte) 18);
            animal.playSound(SoundEvents.GENERIC_EAT);


            if (isAdult) {
                animal.setInLove(null);
            } else {
                int ageBonus = (int) ((-animal.getAge() / 20.0F) * 0.1F);
                animal.ageUp(ageBonus, true);
            }

            this.updateLayers();
            break;
        }
    }

    public boolean isFood(Animal animal) {
        this.unpackLootTable(null);
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty() && animal.isFood(stack)) {
                return true;
            }
        }
        return false;
    }

    public void drops() {
        this.unpackLootTable(null);
        if (this.level != null) {
            Containers.dropContents(this.level, this.worldPosition, this);
        }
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
