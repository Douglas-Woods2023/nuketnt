package org.minisoft.nuketnt.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;

import java.util.List;

public class FallingNukeEntity extends Entity {

    private BlockState blockState = Blocks.TNT.defaultBlockState();
    private int fallTime = 0;
    private double fallSpeed = 0.0;

    public FallingNukeEntity(EntityType<? extends FallingNukeEntity> entityType, Level level) {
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
        if (!this.level().isClientSide()) {
            ServerLevel serverLevel = (ServerLevel) this.level();

            // 粒子效果
            this.spawnParticles(serverLevel);

            // 爆炸
            serverLevel.explode(this, this.getX(), this.getY(), this.getZ(),
                    50.0F, Level.ExplosionInteraction.TNT);

            // ★ 新增：爆炸后留下零星火焰
            this.spawnFire(serverLevel);

            // 辐射效果
            this.applyRadiation();

            // 移除实体
            this.discard();
        }
    }

    /**
     * 对爆炸范围内的玩家施加辐射效果
     */
    private void applyRadiation() {
        double radius = 200.0;
        AABB area = new AABB(
                this.getX() - radius, this.getY() - radius, this.getZ() - radius,
                this.getX() + radius, this.getY() + radius, this.getZ() + radius
        );

        List<Entity> entities = this.level().getEntities(null, area);
        for (Entity entity : entities) {
            // 改为 LivingEntity，覆盖所有生物（玩家、怪物、动物等）
            if (entity instanceof LivingEntity living) {
                // 铜甲免疫只对玩家有效
                if (living instanceof Player player && hasFullCopperArmor(player)) {
                    continue;
                }

                double distance = living.distanceTo(this);
                int duration = Math.max(100, 1200 - (int)(distance * 10));

                living.addEffect(new MobEffectInstance(MobEffects.POISON, duration, 1, false, false, true));
                living.addEffect(new MobEffectInstance(MobEffects.NAUSEA, duration, 0, false, false, true));
                living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duration, 0, false, false, true));
                living.addEffect(new MobEffectInstance(MobEffects.WITHER, duration, 0, false, false, true));

                // 只有玩家才发送提示消息
                if (living instanceof Player player) {
                    player.sendSystemMessage(
                            net.minecraft.network.chat.Component.translatable("message.nuketnt.radiation")
                    );
                }
            }
        }
    }

    /**
     * 检查玩家是否穿着全套铜甲
     */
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

    public AABB getDimensions() {
        return new AABB(0, 0, 0, 0.98, 0.98, 0.98);
    }

    public BlockState getBlockState() {
        return this.blockState;
    }

    public void setBlockState(BlockState state) {
        this.blockState = state;
    }

    /**
     * 核弹爆炸粒子效果（三阶段：蘑菇云、冲击波、辐射尘）
     */
    private void spawnParticles(ServerLevel level) {
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();

        // ===== 第一阶段：蘑菇云核心 =====
        for (int i = 0; i < 300; i++) {
            double offsetX = (level.getRandom().nextDouble() - 0.5) * 12;
            double offsetZ = (level.getRandom().nextDouble() - 0.5) * 12;
            double offsetY = level.getRandom().nextDouble() * 20;

            level.sendParticles(ParticleTypes.FLAME,
                    x + offsetX, y + offsetY, z + offsetZ,
                    1, 0, 0, 0, 0.1);

            level.sendParticles(ParticleTypes.LARGE_SMOKE,
                    x + offsetX * 1.5, y + offsetY * 1.2, z + offsetZ * 1.5,
                    1, 0, 0, 0, 0.3);
        }

        // ===== 第二阶段：冲击波环 =====
        for (int ring = 0; ring < 8; ring++) {
            double radius = 5 + ring * 5;
            int count = 30 + ring * 10;

            for (int i = 0; i < count; i++) {
                double angle = level.getRandom().nextDouble() * 2 * Math.PI;
                double offsetX = Math.cos(angle) * radius * (0.8 + level.getRandom().nextDouble() * 0.4);
                double offsetZ = Math.sin(angle) * radius * (0.8 + level.getRandom().nextDouble() * 0.4);
                double offsetY = level.getRandom().nextDouble() * 3;

                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                        x + offsetX, y + offsetY, z + offsetZ,
                        1, 0, 0, 0, 0.2);
            }
        }

        // ===== 第三阶段：辐射尘 =====
        for (int i = 0; i < 200; i++) {
            double offsetX = (level.getRandom().nextDouble() - 0.5) * 50;
            double offsetZ = (level.getRandom().nextDouble() - 0.5) * 50;
            double offsetY = level.getRandom().nextDouble() * 8;

            level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                    x + offsetX, y + offsetY, z + offsetZ,
                    0, 0, 0, 0, 0);
        }

        // ===== 第四阶段：闪光（改用 WHITE_SMOKE 和 ELECTRIC_SPARK） =====
        for (int i = 0; i < 500; i++) {
            double offsetX = (level.getRandom().nextDouble() - 0.5) * 30;
            double offsetZ = (level.getRandom().nextDouble() - 0.5) * 30;
            double offsetY = (level.getRandom().nextDouble() - 0.5) * 30;

            level.sendParticles(ParticleTypes.WHITE_SMOKE,
                    x + offsetX, y + offsetY, z + offsetZ,
                    1, 0, 0, 0, 0.01);
        }

        // 核心强闪光用 ELECTRIC_SPARK 替代
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                x, y + 2, z,
                1, 0, 0, 0, 0);
    }
    /**
     * 爆炸后在弹坑周围生成零星火焰
     */
    private void spawnFire(ServerLevel level) {
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();

        // 火焰范围：半径 35 格（弹坑边缘一带）
        double fireRadius = 35.0;
        int fireCount = 100; // 火焰数量

        for (int i = 0; i < fireCount; i++) {
            // 随机位置，集中在弹坑边缘（距离中心 15~35 格之间）
            double distance = 15 + level.getRandom().nextDouble() * 20;
            double angle = level.getRandom().nextDouble() * 2 * Math.PI;
            double offsetX = Math.cos(angle) * distance * (0.8 + level.getRandom().nextDouble() * 0.4);
            double offsetZ = Math.sin(angle) * distance * (0.8 + level.getRandom().nextDouble() * 0.4);
            double offsetY = level.getRandom().nextDouble() * 6 - 3; // -3 ~ +3 格高度

            BlockPos firePos = new BlockPos(
                    (int)(x + offsetX),
                    (int)(y + offsetY),
                    (int)(z + offsetZ)
            );

            // 检查：该位置必须是空气，且下方的方块可以点火
            if (level.getBlockState(firePos).isAir() &&
                    level.getBlockState(firePos.below()).isSolid()) {

                // 放火
                level.setBlock(firePos, Blocks.FIRE.defaultBlockState(), 3);
            }
        }
    }

}