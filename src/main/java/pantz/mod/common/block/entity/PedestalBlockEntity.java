package pantz.mod.common.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import pantz.mod.common.block.PedestalBlock;
import pantz.mod.common.utils.PedestalItemHandler;
import pantz.mod.common.utils.enums.PedestalPart;
import pantz.mod.core.other.PMDataMaps;
import pantz.mod.core.other.PMDataMaps.CarpetColor;
import pantz.mod.core.registry.PMBlockEntityTypes;

public class PedestalBlockEntity extends BlockEntity {
    private final ItemStackHandler itemHandler = new ItemStackHandler(1) {
        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        protected int getStackLimit(int slot, ItemStack stack) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null && !level.isClientSide()) {
                notifyColumnOutputSignal();
                syncToClient();
            }
        }
    };

    private final PedestalItemHandler handler = new PedestalItemHandler(this);

    private @Nullable ResourceLocation carpetTop;
    private @Nullable ResourceLocation carpetSide;
    private ItemStack carpetItem = ItemStack.EMPTY;
    private boolean legacyCarpet;

    public PedestalBlockEntity(BlockPos pos, BlockState state) {
        super(PMBlockEntityTypes.PEDESTAL.get(), pos, state);
    }

    public PedestalItemHandler getHandler() {
        return this.handler;
    }

    public @Nullable ResourceLocation getCarpetTop() {
        return this.carpetTop;
    }

    public @Nullable ResourceLocation getCarpetSide() {
        return this.carpetSide;
    }


    public ItemStack getCarpetItem() {
        return this.carpetItem.copy();
    }

    public boolean hasCarpet() {
        return !this.carpetItem.isEmpty();
    }

    public void setCarpet(@Nullable CarpetColor carpet, ItemStack stack) {
        boolean decorated = carpet != null;
        this.carpetTop = decorated ? carpet.top() : null;
        this.carpetSide = decorated ? carpet.side() : null;
        this.carpetItem = decorated ? stack.copyWithCount(1) : ItemStack.EMPTY;
        setChanged();

        if (this.level == null || this.level.isClientSide()) return;
        PedestalBlock.setColumnValue(this.level, this.worldPosition, PedestalBlock.DECORATED, decorated);
        syncToClient();
    }

    public void removeCarpet() {
        setCarpet(null, ItemStack.EMPTY);
    }

    public ItemStack getItem() {
        return this.itemHandler.getStackInSlot(0);
    }

    public void setItem(ItemStack stack) {
        this.itemHandler.setStackInSlot(0, stack);
    }

    public ItemStackHandler getItemHandler() {
        return this.itemHandler;
    }

    public void takeOver(PedestalBlockEntity lower) {
        if (level == null || level.isClientSide()) return;

        if (getItem().isEmpty() && !lower.getItem().isEmpty()) {
            ItemStack moved = lower.getItem();
            lower.setItem(ItemStack.EMPTY);
            setItem(moved);
        }
        if (!hasCarpet() && lower.hasCarpet()) {
            carpetTop = lower.carpetTop;
            carpetSide = lower.carpetSide;
            carpetItem = lower.carpetItem;
            lower.carpetTop = lower.carpetSide = null;
            lower.carpetItem = ItemStack.EMPTY;
            setChanged();
            lower.setChanged();
            syncToClient();
            lower.syncToClient();
        }
    }

    public boolean isSpinning() {
        return getBlockState().getValue(PedestalBlock.SPINNING);
    }

    public void setSpinning(boolean value) {
        if (this.level == null || this.level.isClientSide() || isSpinning() == value) return;
        PedestalBlock.setColumnValue(this.level, this.worldPosition, PedestalBlock.SPINNING, value);
    }

    public int getPower() {
        if (!getItem().isEmpty()) return 15;
        if (this.level == null) return 0;

        for (BlockPos.MutableBlockPos cursor = columnBottom(); isPedestalAt(cursor); cursor.move(Direction.UP)) {
            if (this.level.getBlockEntity(cursor) instanceof PedestalBlockEntity other && !other.getItem().isEmpty()) {
                return 15;
            }
        }
        return 0;
    }

    private void notifyColumnOutputSignal() {
        if (this.level == null) return;
        Block block = getBlockState().getBlock();
        for (BlockPos.MutableBlockPos cursor = columnBottom(); isPedestalAt(cursor); cursor.move(Direction.UP)) {
            this.level.updateNeighbourForOutputSignal(cursor, block);
        }
    }

    private BlockPos.MutableBlockPos columnBottom() {
        BlockPos.MutableBlockPos cursor = this.worldPosition.mutable();
        do {
            cursor.move(Direction.DOWN);
        } while (isPedestalAt(cursor));
        return cursor.move(Direction.UP);
    }


    private boolean isPedestalAt(BlockPos pos) {
        return PedestalBlock.isPedestal(this.level.getBlockState(pos));
    }

    public void drops() {
        if (this.level == null || this.level.isClientSide()) return;
        Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), getItem());
        if (hasCarpet()) {
            Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), this.carpetItem);
        }
    }

    private void syncToClient() {
        BlockState state = getBlockState();
        this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        tag.put("Item", itemHandler.serializeNBT(provider));
        if (hasCarpet() && carpetTop != null && carpetSide != null) {
            tag.putString("CarpetTopTexture", carpetTop.toString());
            tag.putString("CarpetSideTexture", carpetSide.toString());
            tag.put("Carpet", carpetItem.save(provider));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        this.itemHandler.deserializeNBT(provider, tag.getCompound("Item"));

        this.carpetTop = null;
        this.carpetSide = null;
        this.carpetItem = ItemStack.EMPTY;

        if (tag.contains("CarpetTopTexture", Tag.TAG_STRING) && tag.contains("CarpetSideTexture", Tag.TAG_STRING)) {
            this.carpetTop = ResourceLocation.tryParse(tag.getString("CarpetTopTexture"));
            this.carpetSide = ResourceLocation.tryParse(tag.getString("CarpetSideTexture"));
        } else if (tag.contains("CarpetTexture", Tag.TAG_STRING)) {
            this.carpetTop = this.carpetSide = ResourceLocation.tryParse(tag.getString("CarpetTexture"));
            this.legacyCarpet = true;
        } else {
            return;
        }

        this.carpetItem = ItemStack.parse(provider, tag.getCompound("Carpet")).orElse(ItemStack.EMPTY);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider registries) {
        super.onDataPacket(net, pkt, registries);
        refreshColumnMeshes();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel server) {
            server.getServer().execute(this::adjustAfterLoad);
        }
    }

    private void adjustAfterLoad() {
        if (this.level == null || isRemoved()) return;
        BlockState state = this.getBlockState();
        if (!PedestalBlock.isPedestal(state)) return;
        resolveLegacyCarpet();

        PedestalPart part = PedestalBlock.part(this.level, this.worldPosition);
        if (state.getValue(PedestalBlock.PART) != part) {
            level.setBlockAndUpdate(this.worldPosition, state.setValue(PedestalBlock.PART, part));
        }

        BlockPos above = this.worldPosition.above();
        if (this.level.getBlockEntity(above) instanceof PedestalBlockEntity pedestal && PedestalBlock.isPedestal(this.level.getBlockState(above))) {
            pedestal.takeOver(this);
        }

    }

    private void resolveLegacyCarpet() {
        if (!legacyCarpet) return;
        legacyCarpet = false;
        if (!hasCarpet()) return;

        CarpetColor color = carpetItem.getItemHolder().getData(PMDataMaps.CARPET_COLOR);
        if (color != null) {
            carpetTop = color.top();
            carpetSide = color.side();
        }
        setChanged();
        syncToClient();
    }

    private void refreshColumnMeshes() {
        if (level == null || !level.isClientSide()) return;

        BlockPos.MutableBlockPos cursor = worldPosition.mutable();
        BlockState state;
        while (PedestalBlock.isPedestal(state = level.getBlockState(cursor))) {
            level.sendBlockUpdated(cursor, state, state, Block.UPDATE_IMMEDIATE);
            cursor.move(Direction.DOWN);
        }
    }

}