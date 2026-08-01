package org.minisoft.nuketnt.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.minisoft.nuketnt.NukeEvents;

public class HydrogenBombBlock extends Block {

    public HydrogenBombBlock(Properties properties) {
        super(properties);
    }

    /**
     * 方块被放置时：如果已有红石信号则立即激活，否则启动计划刻轮询
     */
    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            if (level.hasNeighborSignal(pos)) {
                // 放置时已有红石信号 → 立即激活
                NukeEvents.activateHydrogenBomb(serverLevel, pos, null);
            } else {
                // 没有红石信号 → 启动计划刻轮询
                serverLevel.scheduleTick(pos, this, 2);
            }
        }
    }

    /**
     * 计划刻触发：检查红石信号
     */
    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // 检查红石信号
        if (level.hasNeighborSignal(pos)) {
            // 有信号 → 激活氢弹！
            NukeEvents.activateHydrogenBomb(level, pos, null);
            return;
        }

        // 没信号 → 2 tick 后再检查一次（持续轮询）
        level.scheduleTick(pos, this, 2);
    }
}