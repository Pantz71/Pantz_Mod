package pantz.mod.common.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Collections;
import java.util.List;

public class AreaDiggerItem extends DiggerItem {
    private final TagKey<Block> blocksTag;

    public AreaDiggerItem(Tier tier, TagKey<Block> blocks, Properties properties) {
        super(tier, blocks, properties);
        this.blocksTag = blocks;
    }

    @Override
    public float getDestroySpeed(ItemStack pStack, BlockState pState) {
        return pState.is(this.blocksTag) ? this.getTier().getSpeed() : 1.0F;
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        if (!state.is(this.blocksTag)) {
            return false;
        }
        return super.canAttackBlock(state, level, pos, player);
    }

    public static List<BlockPos> mineArea(ServerLevel level, Player player, BlockPos pos, int range) {
        double reach = player.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE);
        Vec3 start = player.getEyePosition(1.0F);
        Vec3 end = start.add(player.getViewVector(1.0F).scale(reach));

        BlockHitResult result = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (result.getType() == HitResult.Type.MISS) {
            return Collections.emptyList();
        }

        Direction face = result.getDirection();
        int xOffset = face.getStepX() != 0 ? 0 : range;
        int yOffset = face.getStepY() != 0 ? 0 : range;
        int zOffset = face.getStepZ() != 0 ? 0 : range;

        return BlockPos.betweenClosedStream(pos.offset(-xOffset, -yOffset, -zOffset), pos.offset(xOffset, yOffset, zOffset)).map(BlockPos::immutable).toList();
    }

}
