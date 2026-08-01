package org.minisoft.nuketnt.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.minisoft.nuketnt.NukeEvents;

public class NukeTNTBlock extends Block {

    public NukeTNTBlock(Properties properties) {
        super(properties);
    }

    /**
     * 方块被放置时：启动计划刻循环
     */
    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            // 如果放置时就有红石信号，立即激活
            if (level.hasNeighborSignal(pos)) {
                NukeEvents.activateNuke(serverLevel, pos, null);
            } else {
                // 否则安排第一个计划刻
                serverLevel.scheduleTick(pos, this, 2);
            }
        }
    }

    /**
     * 计划刻触发：检查红石 → 有则炸，无则继续
     */
    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // ★ 检查红石信号
        if (level.hasNeighborSignal(pos)) {
            // 有红石 → 激活！
            NukeEvents.activateNuke(level, pos, null);
            return;
        }

        // 没红石 → 2 tick 后再检查一次
        level.scheduleTick(pos, this, 2);
    }
}