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
        AABB box = new AABB(pos).inflate(PMConfig.Common.COMMON.enderScannerDetectionRadius.get());

        if (currentSignal == oldSignal) return;
        level.setBlock(pos, state.setValue(BlockStateProperties.POWER, currentSignal), 3);
        level.updateNeighborsAt(pos, state.getBlock());

        if (currentSignal != 15) return;
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, box)) {
            PMCriteriaTriggers.LOOK_AT_SCANNER.get().trigger(player);
        }
    }

    public int getPower(Level level, BlockPos pos) {
        AABB box = new AABB(pos).inflate(0.01);
        int distance = PMConfig.Common.COMMON.enderScannerDetectionRadius.get();
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, box.inflate(distance));

        if (entities.isEmpty()) return 0;
        double precision = 0.0;
        Vec3 blockCenter = Vec3.atCenterOf(pos);

        for (LivingEntity entity : entities) {
            boolean isImmune = Streams.stream(entity.getArmorSlots()).filter(Objects::nonNull).anyMatch(armor -> armor.is(PMItemTags.ENDER_SCANNER_IMMUNITIES));

            if (entity.getType().is(PMEntityTypeTags.ENDER_SCANNER_IMMUNE_TYPES)) continue;
            if (isImmune) continue;

            Vec3 eyePos = entity.getEyePosition(1.0f);
            Vec3 lookAngle = entity.getLookAngle();
            Vec3 endPoint = eyePos.add(lookAngle.scale(distance));
            Optional<Vec3> hitOptional = box.clip(eyePos, endPoint);

            if (hitOptional.isEmpty()) continue;

            Vec3 hit = hitOptional.get().subtract(blockCenter);
            Direction hitFace = Direction.getNearest(hit.x, hit.y, hit.z);
            Vec3 center = blockCenter.add(Vec3.atLowerCornerOf(hitFace.getNormal()).scale(0.5));

            double faceDistance = center.distanceTo(hitOptional.get());
            double maxDist = 0.65;
            double currentPrecision = (faceDistance <= 0.05d) ? 1.0 : Math.pow(Mth.clamp(1.0 - (faceDistance / maxDist), 0.0, 1.0), 1.2);
            precision = Math.max(precision, Mth.clamp(currentPrecision, 0.0, 1.0));

            if (precision >= 1.0) break;
        }

        return precision > 0.05 ? Mth.clamp(Math.round((float)(precision * 15)), 0, 15) : 0;
    }
}
