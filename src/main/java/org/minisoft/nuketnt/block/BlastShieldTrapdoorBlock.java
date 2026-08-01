package org.minisoft.nuketnt.block;

import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import org.minisoft.nuketnt.NukeMod;

import java.util.List;

public class BlastShieldTrapdoorBlock extends TrapDoorBlock {

    public BlastShieldTrapdoorBlock(Properties properties) {
        super(BlockSetType.IRON, properties);
    }

    public ItemStack getCloneItemStack(BlockState state, BlockHitResult target, Level level, BlockPos pos, Player player) {
        return new ItemStack(NukeMod.BLAST_SHIELD_TRAPDOOR_ITEM.get());
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return List.of(new ItemStack(NukeMod.BLAST_SHIELD_TRAPDOOR_ITEM.get()));
    }
}