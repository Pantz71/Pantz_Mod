package pantz.mod.common.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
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
    private static final float STEP_ROTATION = 22.5f;
    private static final float MAX_SPIN_SPEED = 150f;
    private static final int SPIN_TICKS = 24;
    private static final int MAX_SPIN_TICKS = 72;
    private static final int TICKS_PER_CHAIN = 4;
    private static final int CLICKS_PER_EXTRA_TURN = 2;
    private static final int STEP_TICKS = 6;
    private static final int MAX_POWER = 15;
    private static final int BLOCK_UPDATE_NOTIFY = 3;
    private static final long NOT_SPINNING = -1L;
    private static final float MAX_SPIN_DISTANCE = MAX_SPIN_SPEED * MAX_SPIN_TICKS / 3f;

    private float rotation = 0f;
    private long spinTime = NOT_SPINNING;
    private float spinDistance = FULL_TURN;
    private int spinDuration = SPIN_TICKS;
    private int spinChain = 0;
    private ResourceLocation globeType = null;

    public GlobeBlockEntity(BlockPos pos, BlockState state) {
        super(PMBlockEntityTypes.GLOBE.get(), pos, state);
    }

    // ---- getters, setters, checkers ----

    public boolean hasLevel() {
        return this.level != null;
    }

    public boolean isClientSide() {
        return this.level != null && this.level.isClientSide();
    }

    public ResourceLocation getGlobeType() {
        if (this.globeType != null) {
            return this.globeType;
        }
        return BuiltInRegistries.BLOCK.getKey(getBlockState().getBlock());
    }

    public void setGlobeType(ResourceLocation globeType) {
        this.globeType = globeType;
        sync();
    }

    public ResourceLocation getGlobeModelData() {
        ResourceLocation type = getGlobeType();
        return ResourceLocation.fromNamespaceAndPath(type.getNamespace(), "globe_model_data/" + type.getPath());
    }

    public float getRotation() {
        return this.rotation;
    }

    public void setRotation(float rotation) {
        this.rotation = wrapAngle(rotation);
    }

    public long getSpinTime() {
        return this.spinTime;
    }

    public void setSpinTime(long spinTime) {
        this.spinTime = spinTime;
    }

    public float getSpinDistance() {
        return this.spinDistance;
    }

    public void setSpinDistance(float spinDistance) {
        this.spinDistance = Math.max(0f, spinDistance);
    }

    public int getSpinDuration() {
        return this.spinDuration;
    }

    public void setSpinDuration(int spinDuration) {
        this.spinDuration = Math.max(1, spinDuration);
    }

    public int getSpinChain() {
        return this.spinChain;
    }

    public void setSpinChain(int spinChain) {
        this.spinChain = Math.max(0, spinChain);
    }

    public boolean hasActiveSpin() {
        return this.spinTime != NOT_SPINNING;
    }

    public boolean isSpinning() {
        if (!hasActiveSpin()) {
            return false;
        }
        if (!hasLevel()) {
            return true;
        }
        return this.level.getGameTime() - this.spinTime < this.spinDuration;
    }

    public boolean hasSpinFinished(Level level) {
        return level != null && hasActiveSpin() && level.getGameTime() - this.spinTime >= this.spinDuration;
    }

    public boolean isPowered() {
        return getBlockState().getValue(GlobeBlock.POWERED);
    }

    public boolean isGlow() {
        return getBlockState().getValue(GlobeBlock.GLOWING);
    }

    public void setGlow(boolean value) {
        if (!hasLevel() || isClientSide()) {
            return;
        }

        BlockState current = getBlockState();
        if (current.getValue(GlobeBlock.GLOWING) == value) {
            return;
        }

        this.level.setBlockAndUpdate(this.worldPosition, current.setValue(GlobeBlock.GLOWING, value));
        setChanged();
    }

    public int getPower() {
        return (isGlow() || isSpinning()) ? MAX_POWER : 0;
    }

    public boolean canSpin() {
        return hasLevel() && !isPowered();
    }

    public boolean canRotateStep() {
        return hasLevel() && !isClientSide() && !isSpinning() && !isPowered();
    }

    // ---- spin, rotation ----

    private static float wrapAngle(float angle) {
        float wrapped = angle % FULL_TURN;
        return wrapped < 0f ? wrapped + FULL_TURN : wrapped;
    }

    private static float easeOutCubic(float t) {
        float inverse = 1f - t;
        return 1f - inverse * inverse * inverse;
    }

    private float getSpinAngle(float partialTicks) {
        if (!hasLevel() || !hasActiveSpin()) {
            return this.rotation;
        }
        float elapsed = (this.level.getGameTime() - this.spinTime) + partialTicks;
        float progress = Mth.clamp(elapsed / this.spinDuration, 0f, 1f);
        return this.rotation + easeOutCubic(progress) * this.spinDistance;
    }

    private void resetSpinState() {
        this.spinDistance = FULL_TURN;
        this.spinDuration = SPIN_TICKS;
        this.spinChain = 0;
        this.spinTime = NOT_SPINNING;
    }

    private boolean extendSpin() {
        float end = this.rotation + this.spinDistance;
        float current = getSpinAngle(0f);
        float remaining = Math.max(0f, end - current);

        int nextChain = this.spinChain + 1;
        int nextDuration = Math.min(SPIN_TICKS + nextChain * TICKS_PER_CHAIN, MAX_SPIN_TICKS);

        float distanceCap = MAX_SPIN_SPEED * nextDuration / 3f;
        int maxAdditionalTurns = (int) ((distanceCap - remaining) / FULL_TURN);
        int turns = Math.min(1 + nextChain / CLICKS_PER_EXTRA_TURN, maxAdditionalTurns);
        if (turns < 1) {
            return false;
        }

        setRotation(current);
        setSpinDistance(remaining + turns * FULL_TURN);
        setSpinDuration(nextDuration);
        setSpinChain(nextChain);
        return true;
    }

    private void finishSpin() {
        setRotation(this.rotation + this.spinDistance);
        resetSpinState();
    }

    private void abortSpin() {
        if (hasActiveSpin()) {
            setRotation(getSpinAngle(0f));
        }
        resetSpinState();
        if (hasLevel() && !isClientSide()) {
            setChanged();
        }
    }

    public void spin() {
        if (!canSpin()) {
            return;
        }

        if (isSpinning()) {
            if (!extendSpin()) {
                return;
            }
        } else {
            if (hasActiveSpin()) {
                finishSpin();
            }
            setSpinDistance(FULL_TURN);
            setSpinDuration(SPIN_TICKS);
            setSpinChain(1);
        }

        setSpinTime(this.level.getGameTime());
        sync();
    }

    public void rotateStep() {
        if (!canRotateStep()) {
            return;
        }

        if (hasActiveSpin()) {
            finishSpin();
        }
        setSpinDistance(STEP_ROTATION);
        setSpinDuration(STEP_TICKS);
        setSpinTime(this.level.getGameTime());
        sync();
    }

    public float getRotation(float partialTicks) {
        if (!hasLevel()) {
            return this.rotation;
        }
        if (isPowered()) {
            return wrapAngle(this.rotation + ROTATE_SPEED * partialTicks);
        }
        if (!hasActiveSpin()) {
            return this.rotation;
        }
        return wrapAngle(getSpinAngle(partialTicks));
    }

    public static void tick(Level level, BlockPos pos, BlockState state, GlobeBlockEntity be) {
        if (be.isPowered()) {
            if (be.hasActiveSpin()) {
                be.abortSpin();
            }
            be.setRotation(be.getRotation() + ROTATE_SPEED);
            return;
        }

        if (be.hasSpinFinished(level)) {
            be.finishSpin();
            if (!level.isClientSide()) {
                be.setChanged();
            }
        }
    }

    private void sync() {
        setChanged();
        if (hasLevel() && !isClientSide()) {
            BlockState state = getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, BLOCK_UPDATE_NOTIFY);
        }
    }

    // ---- networking ----

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        setRotation(tag.getFloat("Rotation"));
        setSpinDistance(tag.contains("SpinDistance", Tag.TAG_FLOAT)
                ? Mth.clamp(tag.getFloat("SpinDistance"), 0f, MAX_SPIN_DISTANCE)
                : FULL_TURN);
        setSpinDuration(tag.contains("SpinDuration", Tag.TAG_INT)
                ? Mth.clamp(tag.getInt("SpinDuration"), 1, MAX_SPIN_TICKS)
                : SPIN_TICKS);
        setSpinChain(tag.contains("SpinChain", Tag.TAG_INT)
                ? Math.max(0, tag.getInt("SpinChain"))
                : 0);
        setSpinTime(tag.contains("SpinTime", Tag.TAG_LONG)
                ? tag.getLong("SpinTime")
                : NOT_SPINNING);
        this.globeType = tag.contains("GlobeType", Tag.TAG_STRING)
                ? ResourceLocation.tryParse(tag.getString("GlobeType"))
                : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putFloat("Rotation", getRotation());
        tag.putFloat("SpinDistance", getSpinDistance());
        tag.putInt("SpinDuration", getSpinDuration());
        tag.putInt("SpinChain", getSpinChain());
        tag.putLong("SpinTime", getSpinTime());
        if (this.globeType != null) {
            tag.putString("GlobeType", this.globeType.toString());
        }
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