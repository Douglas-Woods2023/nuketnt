package org.minisoft.nuketnt.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.minisoft.nuketnt.NukeEvents;

import java.util.List;

public class FallingHydrogenEntity extends Entity {

    private BlockState blockState = Blocks.TNT.defaultBlockState();
    private int fallTime = 0;
    private double fallSpeed = 0.0;
    private boolean hasExploded = false;

    public FallingHydrogenEntity(EntityType<? extends FallingHydrogenEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) return;

        this.fallSpeed += 0.04;
        this.setDeltaMovement(new Vec3(0, -this.fallSpeed, 0));
        this.move(MoverType.SELF, this.getDeltaMovement());

        if (this.onGround()) {
            this.explode();
            return;
        }

        if (this.getY() < this.level().getMinY() - 64) {
            this.explode();
        }

        this.fallTime++;
    }

    private void explode() {
        if (this.hasExploded) return;
        this.hasExploded = true;

        if (!this.level().isClientSide()) {
            ServerLevel serverLevel = (ServerLevel) this.level();

            this.spawnParticles(serverLevel);

            serverLevel.explode(this, this.getX(), this.getY(), this.getZ(),
                    120.0F, Level.ExplosionInteraction.TNT);

            this.spawnFire(serverLevel);
            this.applyRadiation();

            // ★ 改用 double 坐标
            NukeEvents.registerSecondExplosion(
                    this.getX() + 0.5,
                    this.getY() + 0.5,
                    this.getZ() + 0.5,
                    30
            );

            this.discard();
        }
    }

    private void scheduleSecondExplosion(ServerLevel level) {
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();

        // 用 TickTask 实现延迟执行
        int delayTicks = 30; // 1.5 秒
        int targetTick = level.getServer().getTickCount() + delayTicks;
        level.getServer().schedule(new TickTask(targetTick, () -> {
            if (!level.isClientSide()) {
                level.explode(null, x, y, z,
                        80.0F, Level.ExplosionInteraction.TNT);

                for (int i = 0; i < 200; i++) {
                    double angle = level.getRandom().nextDouble() * 2 * Math.PI;
                    double radius = 10 + level.getRandom().nextDouble() * 30;
                    double offsetX = Math.cos(angle) * radius;
                    double offsetZ = Math.sin(angle) * radius;
                    double offsetY = level.getRandom().nextDouble() * 10;

                    level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                            x + offsetX, y + offsetY, z + offsetZ,
                            1, 0, 0, 0, 0.3);
                }
            }
        }));
    }

    // ========== 粒子效果 ==========

    private void spawnParticles(ServerLevel level) {
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();

        for (int i = 0; i < 450; i++) {
            double offsetX = (level.getRandom().nextDouble() - 0.5) * 18;
            double offsetZ = (level.getRandom().nextDouble() - 0.5) * 18;
            double offsetY = level.getRandom().nextDouble() * 30;

            level.sendParticles(ParticleTypes.FLAME,
                    x + offsetX, y + offsetY, z + offsetZ,
                    1, 0, 0, 0, 0.1);

            level.sendParticles(ParticleTypes.LARGE_SMOKE,
                    x + offsetX * 1.5, y + offsetY * 1.3, z + offsetZ * 1.5,
                    1, 0, 0, 0, 0.3);
        }

        for (int ring = 0; ring < 10; ring++) {
            double radius = 8 + ring * 8;
            int count = 40 + ring * 15;

            for (int i = 0; i < count; i++) {
                double angle = level.getRandom().nextDouble() * 2 * Math.PI;
                double offsetX = Math.cos(angle) * radius * (0.8 + level.getRandom().nextDouble() * 0.4);
                double offsetZ = Math.sin(angle) * radius * (0.8 + level.getRandom().nextDouble() * 0.4);
                double offsetY = level.getRandom().nextDouble() * 4;

                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                        x + offsetX, y + offsetY, z + offsetZ,
                        1, 0, 0, 0, 0.2);
            }
        }

        for (int i = 0; i < 300; i++) {
            double offsetX = (level.getRandom().nextDouble() - 0.5) * 70;
            double offsetZ = (level.getRandom().nextDouble() - 0.5) * 70;
            double offsetY = level.getRandom().nextDouble() * 12;

            level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                    x + offsetX, y + offsetY, z + offsetZ,
                    0, 0, 0, 0, 0);
        }

        for (int i = 0; i < 700; i++) {
            double offsetX = (level.getRandom().nextDouble() - 0.5) * 45;
            double offsetZ = (level.getRandom().nextDouble() - 0.5) * 45;
            double offsetY = (level.getRandom().nextDouble() - 0.5) * 45;

            level.sendParticles(ParticleTypes.WHITE_SMOKE,
                    x + offsetX, y + offsetY, z + offsetZ,
                    1, 0, 0, 0, 0.01);
        }

        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                x, y + 2, z,
                1, 0, 0, 0, 0);
    }

    // ========== 火焰 ==========

    private void spawnFire(ServerLevel level) {
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();

        double fireRadius = 50.0;
        int fireCount = 150;

        for (int i = 0; i < fireCount; i++) {
            double distance = 20 + level.getRandom().nextDouble() * 30;
            double angle = level.getRandom().nextDouble() * 2 * Math.PI;
            double offsetX = Math.cos(angle) * distance * (0.8 + level.getRandom().nextDouble() * 0.4);
            double offsetZ = Math.sin(angle) * distance * (0.8 + level.getRandom().nextDouble() * 0.4);
            double offsetY = level.getRandom().nextDouble() * 8 - 4;

            BlockPos firePos = new BlockPos(
                    (int) (x + offsetX),
                    (int) (y + offsetY),
                    (int) (z + offsetZ)
            );

            if (level.getBlockState(firePos).isAir() &&
                    level.getBlockState(firePos.below()).isSolid()) {
                level.setBlock(firePos, Blocks.FIRE.defaultBlockState(), 3);
            }
        }
    }

    // ========== 辐射 ==========

    private void applyRadiation() {
        double radius = 300.0;
        AABB area = new AABB(
                this.getX() - radius, this.getY() - radius, this.getZ() - radius,
                this.getX() + radius, this.getY() + radius, this.getZ() + radius
        );

        List<Entity> entities = this.level().getEntities(null, area);
        for (Entity entity : entities) {
            if (entity instanceof LivingEntity living) {
                if (living instanceof Player player && hasFullCopperArmor(player)) {
                    continue;
                }

                double distance = living.distanceTo(this);
                int duration = Math.max(100, 1200 - (int) (distance * 10));

                living.addEffect(new MobEffectInstance(MobEffects.POISON, duration, 1, false, false, true));
                living.addEffect(new MobEffectInstance(MobEffects.NAUSEA, duration, 0, false, false, true));
                living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duration, 0, false, false, true));
                living.addEffect(new MobEffectInstance(MobEffects.WITHER, duration, 0, false, false, true));

                if (living instanceof Player player) {
                    player.sendSystemMessage(
                            net.minecraft.network.chat.Component.translatable("message.nuketnt.hydrogen_radiation")
                    );
                }
            }
        }
    }

    private boolean hasFullCopperArmor(Player player) {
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

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput valueInput) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput valueOutput) {
    }

    // ★ 修复 2：去掉 @Override，因为父类没有这个方法
    public AABB getDimensions() {
        return new AABB(0, 0, 0, 0.98, 0.98, 0.98);
    }

    public BlockState getBlockState() {
        return this.blockState;
    }

    public void setBlockState(BlockState state) {
        this.blockState = state;
    }
}