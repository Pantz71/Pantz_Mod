package pantz.mod.common.block.entity;

import com.google.common.collect.Streams;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import pantz.mod.core.PMConfig;
import pantz.mod.core.other.PMCriteriaTriggers;
import pantz.mod.core.other.tags.PMEntityTypeTags;
import pantz.mod.core.other.tags.PMItemTags;
import pantz.mod.core.registry.PMBlockEntityTypes;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class EnderScannerBlockEntity extends BlockEntity {
    public EnderScannerBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(PMBlockEntityTypes.ENDER_SCANNER.get(), pPos, pBlockState);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, EnderScannerBlockEntity be) {
        int currentSignal = be.getPower(level, pos);
        int oldSignal = state.getValue(BlockStateProperties.POWER);
        AABB area = new AABB(pos).inflate(PMConfig.Common.COMMON.enderScannerDetectionRange.get());

        if (currentSignal == oldSignal) return;
        level.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.POWER, currentSignal));
        level.updateNeighborsAt(pos, state.getBlock());

        if (currentSignal != 15) return;
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, area)) {
            PMCriteriaTriggers.LOOK_AT_SCANNER.get().trigger(player);
        }
    }

    public int getPower(Level level, BlockPos pos) {
        AABB area = new AABB(pos).inflate(0.01);
        int distance = PMConfig.Common.COMMON.enderScannerDetectionRange.get();

        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, area.inflate(distance));
        if (entities.isEmpty()) return 0;

        double maxPrecision = 0.0;
        Vec3 blockCenter = Vec3.atCenterOf(pos);

        for (LivingEntity entity : entities) {

            if (isEntityImmune(entity)) continue;
            double precision = calculatePrecision(entity, area, blockCenter, distance);
            maxPrecision = Math.max(maxPrecision, precision);

            if (maxPrecision >= 1.0) break;
        }

        return maxPrecision > 0.05 ? Mth.clamp(Math.round((float)(maxPrecision * 15)), 0, 15) : 0;
    }

    private boolean isEntityImmune(LivingEntity entity) {
        boolean hasArmor = Streams.stream(entity.getArmorSlots())
                .filter(Objects::nonNull)
                .anyMatch(armor -> armor.is(PMItemTags.ENDER_SCANNER_IMMUNITIES));

        return entity.getType().is(PMEntityTypeTags.ENDER_SCANNER_IMMUNE_TYPES) || hasArmor;
    }

    private double calculatePrecision(LivingEntity entity, AABB area, Vec3 blockCenter, int distance) {
        Vec3 eyePos = entity.getEyePosition(1.0f);
        Vec3 lookAngle = entity.getLookAngle();
        Vec3 endPoint = eyePos.add(lookAngle.scale(distance));
        Optional<Vec3> hitOptional = area.clip(eyePos, endPoint);

        if (hitOptional.isEmpty()) return 0;

        Vec3 hit = hitOptional.get().subtract(blockCenter);
        Direction hitFace = Direction.getNearest(hit.x, hit.y, hit.z);
        Vec3 center = blockCenter.add(Vec3.atLowerCornerOf(hitFace.getNormal()).scale(0.5));

        double faceDistance = center.distanceTo(hitOptional.get());
        double maxDistance = 0.65;
        double currentPrecision = (faceDistance <= 0.05d) ? 1.0 : Math.pow(Mth.clamp(1.0 - (faceDistance / maxDistance), 0.0, 1.0), 1.2);
        return Mth.clamp(currentPrecision, 0.0, 1.0);
    }
}
