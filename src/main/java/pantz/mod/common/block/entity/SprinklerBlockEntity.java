package pantz.mod.common.block.entity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.common.FarmlandWaterManager;
import net.neoforged.neoforge.common.ticket.AABBTicket;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;
import pantz.mod.client.particle.FluidDropParticle;
import pantz.mod.common.block.SprinklerBlock;
import pantz.mod.common.utils.FluidParticleOptions;
import pantz.mod.core.PMConfig;
import pantz.mod.core.registry.PMBlockEntityTypes;

public class SprinklerBlockEntity extends BlockEntity {
    private AABBTicket waterTicket;
    private static final int VERTICAL_RANGE = 5;
    private final FluidTank fluidTank = new FluidTank(this.getMaxCapacity()) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            if (level != null && !level.isClientSide()) {
                updateBlockState();
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }

        @Override
        public boolean isFluidValid(FluidStack stack) {
            return stack.is(FluidTags.WATER);
        }
    };

    public SprinklerBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(PMBlockEntityTypes.SPRINKLER.get(), pPos, pBlockState);
    }

    public int getMaxCapacity() {
        return PMConfig.Common.COMMON.sprinklerFluidTankCapactiy.get();
    }

    public int getRange() {
        return PMConfig.Common.COMMON.sprinklerBoostRange.get();
    }
    public FluidTank getFluidTank() {
        return this.fluidTank;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, SprinklerBlockEntity be) {
        if (level.isClientSide()) {
            clientTick(level, pos, state, be);
            return;
        }
        serverTick(level, pos, state, be);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SprinklerBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        boolean powered = state.getValue(SprinklerBlock.POWERED);
        boolean hasFluid = !be.fluidTank.getFluid().isEmpty();

        if (!powered || !hasFluid) {
            be.removeTicket();
            return;
        }

        if (be.waterTicket == null || !be.waterTicket.isValid()) {
            be.refreshTicket();
        }
        boolean farmlandWetted = be.moistenFarmlandArea(serverLevel, pos);
        boolean cropsBoosted = be.accelerateCropArea(serverLevel, pos);

        if (farmlandWetted || cropsBoosted) {
            be.fluidTank.drain(1, IFluidHandler.FluidAction.EXECUTE);
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, SprinklerBlockEntity be) {
        if (state.getValue(SprinklerBlock.POWERED) && state.getValue(SprinklerBlock.FILLED) > 0 && level.getGameTime() % 2 == 0) {
            be.spawnParticles(level, pos, level.getRandom());
        }
    }

    private void spawnParticles(Level level, BlockPos pos, RandomSource random) {
        FluidStack fluidStack = this.fluidTank.getFluid();
        if (fluidStack.isEmpty()) return;

        FluidParticleOptions particleOptions = new FluidParticleOptions(fluidStack.getFluid());

        int count = 50 + random.nextInt(45);
        for (int i = 0; i < count; i++) {
            double offsetX = (random.nextDouble() - 0.5) * (this.getRange() * 2);
            double offsetZ = (random.nextDouble() - 0.5) * (this.getRange() * 2);

            double x = pos.getX() + 0.5 + offsetX;
            double z = pos.getZ() + 0.5 + offsetZ;
            double y = pos.getY() + 0.9;

            level.addParticle(particleOptions, x, y, z, 0.0, 0.0, 0.0);
        }
    }

    private void refreshTicket() {
        if (this.level == null || this.level.isClientSide()) return;
        removeTicket();
        AABB area = new AABB(this.worldPosition).inflate(this.getRange(), 0, this.getRange()).expandTowards(0, -VERTICAL_RANGE, 0);
        this.waterTicket = FarmlandWaterManager.addAABBTicket(this.level, area);
    }

    private boolean moistenFarmlandArea(ServerLevel level, BlockPos pos) {
        int range = this.getRange();
        boolean success = false;

        for (BlockPos targetPos : BlockPos.betweenClosed(pos.offset(-range, -VERTICAL_RANGE, -range), pos.offset(range, 0, range))) {
            BlockState targetState = level.getBlockState(targetPos);
            if (targetState.is(Blocks.FARMLAND) && targetState.getValue(FarmBlock.MOISTURE) > 0) {
                success = true;
                break;
            }
        }
        return success;
    }

    private boolean accelerateCropArea(ServerLevel level, BlockPos pos) {
        RandomSource random = level.getRandom();
        double boostChance = PMConfig.Common.COMMON.sprinklerBoostChance.get();
        boolean success = false;

        for (int i = 0; i < 3; i++) {
            if (random.nextDouble() > boostChance) continue;
            int dx = random.nextInt(this.getRange() * 2 + 1) - this.getRange();
            int dz = random.nextInt(this.getRange() * 2 + 1) - this.getRange();
            int dy = -random.nextInt(VERTICAL_RANGE + 1);

            BlockPos targetPos = pos.offset(dx, dy, dz);
            BlockState state = level.getBlockState(targetPos);

            if (!(state.getBlock() instanceof BonemealableBlock growable &&
                    growable.isValidBonemealTarget(level, targetPos, state))) continue;

            state.randomTick(level, targetPos, random);
            success = true;
        }
        return success;
    }

    public void removeTicket() {
        if (this.waterTicket != null) {
            this.waterTicket.invalidate();
            this.waterTicket = null;
        }
    }

    private void updateBlockState() {
        if (this.level == null) return;
        int amount = this.fluidTank.getFluidAmount();

        double each = this.getMaxCapacity() / 4.0;
        int filledLevel = Math.min(4, (int) Math.ceil(amount / each));

        BlockState currentState = getBlockState();
        if (currentState.hasProperty(SprinklerBlock.FILLED) && currentState.getValue(SprinklerBlock.FILLED) != filledLevel) {
            this.level.setBlock(this.worldPosition, currentState.setValue(SprinklerBlock.FILLED, filledLevel), 3);
        }
    }

    @Override
    public void setRemoved() {
        removeTicket();
        super.setRemoved();
    }

    @Override
    public void onChunkUnloaded() {
        removeTicket();
        super.onChunkUnloaded();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("FluidTank", this.fluidTank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.fluidTank.readFromNBT(registries, tag.getCompound("FluidTank"));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(net.minecraft.network.Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider lookupProvider) {
        super.onDataPacket(net, pkt, lookupProvider);
        loadAdditional(pkt.getTag(), lookupProvider);
    }
}
