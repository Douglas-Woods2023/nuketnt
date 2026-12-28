package org.minisoft.nuketnt.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.minisoft.nuketnt.NukeMod;

public class NukeProjectile extends ThrowableItemProjectile {

    public NukeProjectile(EntityType<? extends NukeProjectile> type, Level level) {
        super(type, level);
    }

    public NukeProjectile(Level level, LivingEntity thrower, ItemStack stack) {
        super(NukeMod.NUKE_PROJECTILE.get(), thrower, level, stack);
    }

    @Override
    protected Item getDefaultItem() {
        return NukeMod.THROWABLE_NUKE.get();
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide() && result.getType() != HitResult.Type.MISS) {
            Vec3 loc = result.getLocation();
            FallingNukeEntity nuke = new FallingNukeEntity(NukeMod.FALLING_NUKE.get(), level());
            nuke.setPos(loc.x, loc.y + 0.1, loc.z);   // 略微抬高，避免卡进方块里
            level().addFreshEntity(nuke);
            discard();
        }
    }
}
