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

public class HydrogenProjectile extends ThrowableItemProjectile {

    public HydrogenProjectile(EntityType<? extends HydrogenProjectile> type, Level level) {
        super(type, level);
    }

    public HydrogenProjectile(Level level, LivingEntity thrower, ItemStack stack) {
        super(NukeMod.HYDROGEN_PROJECTILE.get(), thrower, level, stack);
    }

    @Override
    protected Item getDefaultItem() {
        return NukeMod.THROWABLE_HYDROGEN.get();
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide() && result.getType() != HitResult.Type.MISS) {
            Vec3 loc = result.getLocation();
            FallingHydrogenEntity h = new FallingHydrogenEntity(NukeMod.FALLING_HYDROGEN.get(), level());
            h.setPos(loc.x, loc.y + 0.1, loc.z);
            level().addFreshEntity(h);
            discard();
        }
    }
}
