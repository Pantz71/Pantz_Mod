package pantz.mod.common.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import pantz.mod.common.block.GlobeBlock;
import pantz.mod.core.registry.PMBlockEntityTypes;

public class GlobeBlockEntity extends BlockEntity {
    private static final float FULL_TURN = 360f;
    private static final float ROTATE_SPEED = 1f;
    private static final float ADDITIONAL_ROTATION = 22.5f;
    private static final int SPIN_TICKS = 24;
    private static final int MAX_POWER = 15;
    private static final long NOT_SPINNING = -1L;

    private float rotation = 0;
    private long spinTime = NOT_SPINNING;
    private float spinDistance = FULL_TURN;
    private ResourceLocation globeType = null;

    public GlobeBlockEntity(BlockPos pos, BlockState state) {
        super(PMBlockEntityTypes.GLOBE.get(), pos, state);
    }

    public ResourceLocation getGlobeType() {
        return this.globeType != null ? this.globeType : BuiltInRegistries.BLOCK.getKey(getBlockState().getBlock());
    }

    public void setGlobeType(ResourceLocation globeType) {
        this.globeType = globeType;
        sync();
    }

    public ResourceLocation getGlobeModelData() {
        ResourceLocation loc = getGlobeType();
        return ResourceLocation.fromNamespaceAndPath(loc.getNamespace(), "globe_model_data/" + loc.getPath());
    }



    private boolean hasActiveSpin() {
        return this.spinTime != NOT_SPINNING;
    }

    private void extendSpin() {
        float target = this.rotation + this.spinDistance + ADDITIONAL_ROTATION;
        float current = getSpinAngle(0f);

        this.rotation = current;
        this.spinDistance = target - current;
    }

    private boolean hasSpinFinished(Level level) {
        return hasActiveSpin() && level.getGameTime() - this.spinTime >= SPIN_TICKS;
    }

    private void finishSpin() {
        this.rotation = (this.rotation + this.spinDistance) % FULL_TURN;
        this.spinDistance = FULL_TURN;
        this.spinTime = NOT_SPINNING;
    }

    private float getSpinAngle(float partialTicks) {
        float elapsed = (this.level.getGameTime() - this.spinTime) + partialTicks;
        float progress = Mth.clamp(elapsed / SPIN_TICKS, 0f, 1f);
        return this.rotation + easeOutCubic(progress) * this.spinDistance;
    }

    private static float easeOutCubic(float t) {
        float inverse = 1f - t;
        return 1f - inverse * inverse * inverse;
    }

    public boolean isSpinning() {
        return hasActiveSpin() && (this.level == null || this.level.getGameTime() - this.spinTime < SPIN_TICKS);
    }

    public void spin() {
        if (this.level == null) return;

        if (isSpinning()) {
            extendSpin();
        } else if (hasActiveSpin()) {
            finishSpin();
        }

        this.spinTime = this.level.getGameTime();
        sync();
    }

    public static void tick(Level level, BlockPos pos, BlockState state, GlobeBlockEntity be) {
        if (state.getValue(GlobeBlock.POWERED)) {
            be.rotation = (be.rotation + ROTATE_SPEED) % FULL_TURN;
            return;
        }

        if (be.hasSpinFinished(level)) {
            be.finishSpin();
            if (!level.isClientSide()) {
                be.setChanged();
            }
        }
    }

    public float getRotation(float partialTicks) {
        if (this.level == null) return this.rotation;

        if (getBlockState().getValue(GlobeBlock.POWERED)) {
            return (this.rotation + ROTATE_SPEED * partialTicks) % FULL_TURN;
        }
        if (!hasActiveSpin()) return this.rotation;

        return getSpinAngle(partialTicks) % FULL_TURN;
    }

    public float getRotation() {
        return this.rotation;
    }

    public long getSpinTime() {
        return this.spinTime;
    }



    public int getPower() {
        return isGlow() ? MAX_POWER : this.getSpinTime() != -1 ? MAX_POWER : 0;
    }

    public boolean isGlow() {
        return getBlockState().getValue(GlobeBlock.GLOWING);
    }

    public void setGlow(boolean value) {
        if (this.level == null || this.level.isClientSide()) return;

        BlockState current = getBlockState();
        if (current.getValue(GlobeBlock.GLOWING) == value) return;

        this.level.setBlockAndUpdate(this.worldPosition, current.setValue(GlobeBlock.GLOWING, value));
        setChanged();
    }



    private void sync() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.rotation = tag.getFloat("Rotation");
        this.spinDistance = tag.contains("SpinDistance") ? tag.getFloat("SpinDistance") : 360f;
        if (tag.contains("SpinTime")) {
            this.spinTime = tag.getLong("SpinTime");
        }
        if (tag.contains("GlobeType")) {
            this.globeType = ResourceLocation.parse(tag.getString("GlobeType"));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putFloat("Rotation", getRotation());
        tag.putFloat("SpinDistance", this.spinDistance);
        tag.putLong("SpinTime", getSpinTime());
        if (this.globeType != null) {
            tag.putString("GlobeType", this.globeType.toString());
        }
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider lookupProvider) {
        loadAdditional(pkt.getTag(), lookupProvider);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}
