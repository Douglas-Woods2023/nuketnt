package org.minisoft.nuketnt.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import org.minisoft.nuketnt.NukeMod;

import java.util.List;

public class BlastShieldDoorBlock extends DoorBlock {

    public BlastShieldDoorBlock(Properties properties) {
        super(BlockSetType.IRON, properties);
    }

    /**
     * 确保挖掘后掉落门的物品形式
     */
    public ItemStack getCloneItemStack(BlockState state, BlockHitResult target, Level level, BlockPos pos, Player player) {
        return new ItemStack(NukeMod.BLAST_SHIELD_DOOR_ITEM.get());
    }

    /**
     * 方块被破坏时掉落自身
     */
    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return List.of(new ItemStack(NukeMod.BLAST_SHIELD_DOOR_ITEM.get()));
    }
}