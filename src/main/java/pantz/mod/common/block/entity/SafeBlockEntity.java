package pantz.mod.common.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.LockCode;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import pantz.mod.common.block.SafeBlock;
import pantz.mod.common.block.TrashCanBlock;
import pantz.mod.common.utils.lockable.ILockable;
import pantz.mod.core.registry.PMBlockEntityTypes;
import pantz.mod.core.registry.PMSoundEvents;

import java.util.UUID;

public class SafeBlockEntity extends RandomizableContainerBlockEntity implements ILockable {
    private Item keyItem;
    private UUID owner;
    private NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
    private final ContainerOpenersCounter openers = new ContainerOpenersCounter() {
        @Override
        protected void onOpen(Level pLevel, BlockPos pPos, BlockState pState) {
            setOpen(true);
        }

        @Override
        protected void onClose(Level pLevel, BlockPos pPos, BlockState pState) {
            setOpen(false);
        }

        @Override
        protected void openerCountChanged(Level level, BlockPos pos, BlockState pState, int oldCount, int newCount) {
            if (oldCount == 0 && newCount > 0) {
                level.playSound(null, pos, PMSoundEvents.SAFE_OPEN.get(), SoundSource.BLOCKS);
            }
            if (oldCount > 0 && newCount == 0) {
                level.playSound(null, pos, PMSoundEvents.SAFE_CLOSE.get(), SoundSource.BLOCKS);
            }
        }

        @Override
        protected boolean isOwnContainer(Player player) {
            if (player.containerMenu instanceof ChestMenu menu) {
                return menu.getContainer() == SafeBlockEntity.this;
            }
            return false;
        }
    };

    public SafeBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(PMBlockEntityTypes.SAFE.get(), pPos, pBlockState);
    }

    private void setOpen(boolean open) {
        if (this.level != null && getBlockState().getValue(TrashCanBlock.OPEN) != open) {
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(SafeBlock.OPEN, open));
        }
    }

    public void drops() {
        this.unpackLootTable(null);
        if (this.level != null) {
            Containers.dropContents(this.level, this.worldPosition, this);
        }
    }

    @Override
    public boolean canOpen(Player player) {
        if (player.isSpectator() || this.keyItem == null) return true;

        ItemStack held = player.getMainHandItem();
        if (held.is(this.keyItem)) return true;
        player.displayClientMessage(Component.translatable("container.isLocked", getDisplayName()), true);

        if (this.level == null) return false;
        this.level.playSound(null, this.worldPosition, PMSoundEvents.SAFE_LOCKED.get(), SoundSource.BLOCKS, 1.0F, 1.0F);

        return false;
    }

    @Override
    public ItemStack getItem() {
        return this.keyItem != null ? new ItemStack(this.keyItem) : ItemStack.EMPTY;
    }

    @Override
    public UUID getOwner() {
        return this.owner;
    }

    @Override
    public void setItem(ItemStack stack, UUID owner) {

        this.keyItem = stack.getItem();
        Component component = stack.get(DataComponents.CUSTOM_NAME);

        setLockCode(component != null ? new LockCode(stack.getHoverName().getString()) : LockCode.NO_LOCK);
        setOwner(owner);
        setChanged();
    }

    @Override
    public void removeItem(UUID owner) {
        if (this.owner == null || !this.owner.equals(owner)) return;
        this.keyItem = null;
        setLockCode(LockCode.NO_LOCK);
        setOwner(null);
        setChanged();

    }

    @Override
    public LockCode getLockCode() {
        return LockCode.fromTag(this.saveWithoutMetadata(this.level.registryAccess()));
    }

    @Override
    public void setLockCode(LockCode code) {
        CompoundTag tag = new CompoundTag();
        code.addToTag(tag);
        this.loadAdditional(tag, this.level.registryAccess());
        setChanged();
    }

    @Override
    public void setOwner(@Nullable UUID owner) {
        this.owner = owner;
    }


    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.pantz_mod.safe");
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inv) {
        return new ShulkerBoxMenu(id, inv);
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    public void startOpen(Player player) {
        if (!this.remove && !player.isSpectator()) {
            this.openers.incrementOpeners(player, this.getLevel(), this.getBlockPos(), this.getBlockState());
        }
    }

    @Override
    public void stopOpen(Player player) {
        if (!this.remove && !player.isSpectator()) {
            this.openers.decrementOpeners(player, this.getLevel(), this.getBlockPos(), this.getBlockState());
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);

        if (this.keyItem != null) {
            tag.putString("KeyItem", BuiltInRegistries.ITEM.getKey(this.keyItem).toString());
        }

        if (this.owner != null) {
            tag.putUUID("Owner", this.owner);
        }

        if (!this.trySaveLootTable(tag)) {
            ContainerHelper.saveAllItems(tag, this.items, registries);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        if (tag.contains("KeyItem")) {
            this.keyItem = BuiltInRegistries.ITEM.get(ResourceLocation.parse(tag.getString("KeyItem")));
        }
        if (tag.contains("Owner")) {
            this.owner = tag.getUUID("Owner");
        }

        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        if (!this.tryLoadLootTable(tag)) {
            ContainerHelper.loadAllItems(tag, this.items, registries);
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
}
