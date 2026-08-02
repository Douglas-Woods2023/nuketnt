package org.minisoft.nuketnt.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.phys.BlockHitResult;
import org.minisoft.nuketnt.NukeMod;

public class BlastShieldTrapdoorBlock extends TrapDoorBlock {

    public BlastShieldTrapdoorBlock(Properties properties) {
        super(BlockSetType.IRON, properties);
    }

    public ItemStack getCloneItemStack(BlockState state, BlockHitResult target, Level level, BlockPos pos, Player player) {
        return new ItemStack(NukeMod.BLAST_SHIELD_TRAPDOOR_ITEM.get());
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        // 创造模式不掉落
        if (!player.isCreative()) {
            // 检查工具是否为钻石镐或下界合金镐
            ItemStack tool = player.getMainHandItem();
            boolean isCorrectPickaxe = false;
            if (!tool.isEmpty()) {
                var itemId = BuiltInRegistries.ITEM.getKey(tool.getItem());
                if (itemId != null) {
                    String path = itemId.getPath();
                    isCorrectPickaxe = "diamond_pickaxe".equals(path) || "netherite_pickaxe".equals(path);
                }
            }

            // 只有正确工具才掉落
            if (isCorrectPickaxe) {
                if (!level.isClientSide()) {
                    level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(
                            level,
                            pos.getX() + 0.5,
                            pos.getY() + 0.5,
                            pos.getZ() + 0.5,
                            new ItemStack(NukeMod.BLAST_SHIELD_TRAPDOOR_ITEM.get())
                    ));
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}