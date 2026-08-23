package pantz.mod.common.entity.projectile;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import pantz.mod.common.item.DynamiteItem;
import pantz.mod.common.utils.DynamiteType;
import pantz.mod.core.registry.PMEntityTypes;
import pantz.mod.core.registry.PMItems;

public class Dynamite extends ThrowableItemProjectile {
    private static final EntityDataAccessor<Integer> DYNAMITE_TYPE = SynchedEntityData.defineId(Dynamite.class, EntityDataSerializers.INT);

    public Dynamite(EntityType<? extends ThrowableItemProjectile> entity, Level level) {
        super(entity, level);
    }

    public Dynamite(Level level, LivingEntity shooter, DynamiteType type) {
        super(PMEntityTypes.DYNAMITE.get(), shooter, level);
        setDynamiteType(type);
    }

    public Dynamite(Level level, double x, double y, double z, DynamiteType type) {
        super(PMEntityTypes.DYNAMITE.get(), x, y, z, level);
        setDynamiteType(type);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DYNAMITE_TYPE, DynamiteType.GENERIC.ordinal());
    }

    public void setDynamiteType(DynamiteType type) {
        this.entityData.set(DYNAMITE_TYPE, type.ordinal());
        this.setItem(type.getItem().getDefaultInstance());
    }

    public DynamiteType getDynamiteType() {
        int typeId = this.entityData.get(DYNAMITE_TYPE);
        DynamiteType[] values = DynamiteType.values();
        if (typeId >= 0 && typeId < values.length) {
            return values[typeId];
        }
        return DynamiteType.GENERIC;
    }

    @Override
    protected Item getDefaultItem() {
        return PMItems.DYNAMITE.get();
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide()) {
            switch (getDynamiteType()) {
                case COMBAT -> level().explode(this, getX(), getY(), getZ(), 3.0F, Level.ExplosionInteraction.NONE);
                case FIERY -> level().explode(this, getX(), getY(), getZ(), 3.0F, true, Level.ExplosionInteraction.BLOCK);
                case GENERIC -> level().explode(this, getX(), getY(), getZ(), 3.0F, Level.ExplosionInteraction.BLOCK);
            }
            discard();
        }
    }
}
