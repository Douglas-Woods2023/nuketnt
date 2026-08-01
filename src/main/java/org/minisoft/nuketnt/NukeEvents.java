package org.minisoft.nuketnt;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.minisoft.nuketnt.entity.FallingHydrogenEntity;
import org.minisoft.nuketnt.entity.FallingNukeEntity;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = NukeMod.MODID)
public class NukeEvents {

    // ========== 氢弹二次爆炸管理（用简单 ArrayList） ==========
    private static final List<SecondExplosionData> SECOND_EXPLOSIONS = new ArrayList<>();

    private static class SecondExplosionData {
        final double x, y, z;
        int remainingTicks;

        SecondExplosionData(double x, double y, double z, int delayTicks) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.remainingTicks = delayTicks;
        }
    }

    // ========== 核弹相关 ==========

    public static void activateNuke(ServerLevel level, BlockPos pos, Player player) {
        level.removeBlock(pos, false);
        FallingNukeEntity nukeEntity = new FallingNukeEntity(NukeMod.FALLING_NUKE.get(), level);
        nukeEntity.setPos(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        level.addFreshEntity(nukeEntity);

        if (player != null) {
            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.translatable("message.nuketnt.nuke_activated")
            );
        }
    }

    public static void activateHydrogenBomb(ServerLevel level, BlockPos pos, Player player) {
        level.removeBlock(pos, false);
        FallingHydrogenEntity hEntity = new FallingHydrogenEntity(NukeMod.FALLING_HYDROGEN.get(), level);
        hEntity.setPos(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        level.addFreshEntity(hEntity);

        if (player != null) {
            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.translatable("message.nuketnt.hydrogen_activated")
            );
        }
    }

    /**
     * 注册二次爆炸（由氢弹实体调用）
     */
    public static void registerSecondExplosion(double x, double y, double z, int delayTicks) {
        SECOND_EXPLOSIONS.add(new SecondExplosionData(x, y, z, delayTicks));
    }

    @SubscribeEvent
    public static void onBlockBreak(BreakBlockEvent event) {
        Block block = event.getState().getBlock();

        if (block == NukeMod.NUKE_TNT_BLOCK.get()) {
            event.setCanceled(true);
            if (!(event.getLevel() instanceof ServerLevel serverLevel)) return;
            activateNuke(serverLevel, event.getPos(), event.getPlayer());
            return;
        }

        if (block == NukeMod.HYDROGEN_BOMB_BLOCK.get()) {
            event.setCanceled(true);
            if (!(event.getLevel() instanceof ServerLevel serverLevel)) return;
            activateHydrogenBomb(serverLevel, event.getPos(), event.getPlayer());
            return;
        }

        /**
        // ★ 爆炸屏蔽门保护
        if (block == NukeMod.BLAST_SHIELD_DOOR.get()) {
            // 如果破坏者不是玩家（即爆炸或环境破坏），则取消
            if (event.getPlayer() == null) {
                event.setCanceled(true);
                NukeMod.LOGGER.info("爆炸屏蔽门被保护（BreakEvent拦截）");
            }
        }
         */
    }

    // ========== 辐射相关 ==========

    private static void addRadiationEffects(Player player, int durationTicks) {
        if (!player.isAlive()) return;
        player.addEffect(new MobEffectInstance(MobEffects.POISON, durationTicks, 1, false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, durationTicks, 0, false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, durationTicks, 0, false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.WITHER, durationTicks, 0, false, false, true));
    }

    private static void applyExternalRadiation(Player player, int durationTicks) {
        if (!player.isAlive()) return;
        if (hasFullCopperArmor(player)) return;
        addRadiationEffects(player, durationTicks);
    }

    private static void applyInternalRadiation(Player player, int durationTicks) {
        if (!player.isAlive()) return;
        addRadiationEffects(player, durationTicks);
    }

    private static boolean hasFullCopperArmor(Player player) {
        var inventory = player.getInventory();
        ItemStack boots = inventory.getItem(36);
        ItemStack leggings = inventory.getItem(37);
        ItemStack chestplate = inventory.getItem(38);
        ItemStack helmet = inventory.getItem(39);

        return helmet.getItem() == Items.COPPER_HELMET &&
                chestplate.getItem() == Items.COPPER_CHESTPLATE &&
                leggings.getItem() == Items.COPPER_LEGGINGS &&
                boots.getItem() == Items.COPPER_BOOTS;
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        if (!player.isAlive()) return;
        if (player.tickCount % 20 != 0) return;

        boolean hasUranium = false;
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (stack.getItem() == NukeMod.URANIUM_ITEM.get()) {
                hasUranium = true;
                break;
            }
        }

        if (hasUranium) {
            applyExternalRadiation(player, 100);
        }
    }

    @SubscribeEvent
    public static void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (event.getItem().getItem() != NukeMod.URANIUM_ITEM.get()) return;
        if (!(event.getEntity() instanceof Player player)) return;

        applyInternalRadiation(player, 600);
        player.sendSystemMessage(
                net.minecraft.network.chat.Component.translatable("message.nuketnt.ate_uranium")
        );
    }

    // ========== 氢弹二次爆炸 tick 处理 ==========

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (SECOND_EXPLOSIONS.isEmpty()) return;

        ServerLevel level = event.getServer().overworld();
        List<SecondExplosionData> toRemove = new ArrayList<>();

        for (SecondExplosionData data : SECOND_EXPLOSIONS) {
            data.remainingTicks--;
            if (data.remainingTicks <= 0) {
                // 二次爆炸！
                level.explode(null,
                        data.x, data.y, data.z,
                        80.0F,
                        Level.ExplosionInteraction.TNT
                );

                // 二次爆炸粒子效果
                for (int i = 0; i < 200; i++) {
                    double angle = level.getRandom().nextDouble() * 2 * Math.PI;
                    double radius = 10 + level.getRandom().nextDouble() * 30;
                    double offsetX = Math.cos(angle) * radius;
                    double offsetZ = Math.sin(angle) * radius;
                    double offsetY = level.getRandom().nextDouble() * 10;

                    level.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME,
                            data.x + offsetX, data.y + offsetY, data.z + offsetZ,
                            1, 0, 0, 0, 0.3);
                }

                toRemove.add(data);
            }
        }

        // 移除已爆炸的
        SECOND_EXPLOSIONS.removeAll(toRemove);
    }
}