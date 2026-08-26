package pantz.mod.common.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import pantz.mod.common.block.PedestalBlock;
import pantz.mod.core.other.PMDataMaps.CarpetColor;
import pantz.mod.core.registry.PMBlockEntityTypes;

public class PedestalBlockEntity extends BlockEntity {
    private final ItemStackHandler itemHandler = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null) {
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            }
        }
    };
    private ResourceLocation carpetTexture = null;
    private ItemStack carpetItem = ItemStack.EMPTY;

    public PedestalBlockEntity(BlockPos pos, BlockState state) {
        super(PMBlockEntityTypes.PEDESTAL.get(), pos, state);
    }

    public @Nullable ResourceLocation getCarpetTexture() {
        return this.carpetTexture;
    }

    public ItemStack getCarpetItem() {
        return this.carpetItem.copy();
    }

    public boolean hasCarpet() {
        return !this.carpetItem.isEmpty();
    }

    public void setCarpet(CarpetColor carpet, ItemStack stack) {
        if (carpet == null) {
            this.carpetTexture = null;
            this.carpetItem = ItemStack.EMPTY;
        } else {
            this.carpetTexture = carpet.texture();
            this.carpetItem = stack.copyWithCount(1);
        }
        setChanged();
        if (this.level == null) return;
        this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), 3);
    }

    public void removeCarpet() {
        setCarpet(null, ItemStack.EMPTY);
    }

    public ItemStack getItem() {
        return itemHandler.getStackInSlot(0);
    }

    public void setItem(ItemStack stack) {
        itemHandler.setStackInSlot(0, stack);
        setChanged();
        BlockState state = this.getBlockState();

        if (this.level == null) return;
        this.level.updateNeighborsAt(this.worldPosition, state.getBlock());
        this.level.updateNeighbourForOutputSignal(this.worldPosition, state.getBlock());
        this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_ALL);
    }

    public boolean isSpinning() {
        return getBlockState().getValue(PedestalBlock.SPINNING);
    }

    public void setSpinning(boolean value) {
        if (getBlockState().getValue(PedestalBlock.SPINNING) == value) return;
        getBlockState().setValue(PedestalBlock.SPINNING, value);
        setChanged();
    }

    public int getPower() {
        return !getItem().isEmpty() ? 15 : 0;
    }

    public void drops() {
        SimpleContainer inv = new SimpleContainer(itemHandler.getSlots());
        for (int i = 0; i < itemHandler.getSlots(); i++) {
            inv.setItem(i, itemHandler.getStackInSlot(i));
        }
        if (this.level == null) return;
        Containers.dropContents(this.level, this.worldPosition, inv);
    }

    public ItemStackHandler getItemHandler() {
        return this.itemHandler;
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        tag.put("Item", itemHandler.serializeNBT(provider));
        if (this.carpetTexture != null) {
            tag.putString("CarpetTexture", this.carpetTexture.toString());
            tag.put("Carpet", this.carpetItem.save(provider));
        }
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        itemHandler.deserializeNBT(provider, tag.getCompound("Item"));
        if (tag.contains("CarpetTexture")) {
            this.carpetTexture = ResourceLocation.parse(tag.getString("CarpetTexture"));
            this.carpetItem = ItemStack.parse(provider, tag.getCompound("Carpet")).orElse(ItemStack.EMPTY);
        } else {
            this.carpetTexture = null;
            this.carpetItem = ItemStack.EMPTY;
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider lookupProvider) {
        loadAdditional(tag, lookupProvider);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider lookupProvider) {
        loadAdditional(pkt.getTag(), lookupProvider);
    }
}