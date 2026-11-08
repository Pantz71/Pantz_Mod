package pantz.mod.common.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.LockCode;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import pantz.mod.common.utils.lockable.ILockable;
import pantz.mod.core.registry.PMBlockEntityTypes;

import java.util.UUID;

public class LockBlockEntity extends BlockEntity implements ILockable {
    private Item keyItem;
    private LockCode lockCode = LockCode.NO_LOCK;
    private UUID owner;

    public LockBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(PMBlockEntityTypes.LOCK.get(), pPos, pBlockState);
    }

    @Override
    public ItemStack getItem() {
        return this.keyItem != null ? new ItemStack(this.keyItem) : ItemStack.EMPTY;
    }

    @Override
    public LockCode getLockCode() {
        return this.lockCode;
    }

    @Override
    public void setLockCode(LockCode code) {
        this.lockCode = code != null ? code : LockCode.NO_LOCK;
        setChanged();
    }

    public Item getKeyItem() {
        return this.keyItem;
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

    public boolean canUnlock(ItemStack stack) {
        if (this.keyItem == null || !stack.is(this.keyItem)) {
            return false;
        }
        return this.lockCode.unlocksWith(stack);
    }

    @Override
    public void setOwner(@Nullable UUID owner) {
        this.owner = owner;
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
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);

        if (this.keyItem != null) {
            tag.putString("KeyItem", BuiltInRegistries.ITEM.getKey(this.keyItem).toString());
        }
        this.lockCode.addToTag(tag);

        if (this.owner != null) {
            tag.putUUID("Owner", this.owner);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("KeyItem")) {
            this.keyItem = BuiltInRegistries.ITEM.get(ResourceLocation.parse(tag.getString("KeyItem")));
        }
        setLockCode(LockCode.fromTag(tag));
        if (tag.contains("Owner")) {
            setOwner(tag.getUUID("Owner"));
        } else {
            setOwner(null);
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
