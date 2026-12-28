package org.minisoft.nuketnt.item;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;
import org.minisoft.nuketnt.NukeMod;
import org.minisoft.nuketnt.entity.HydrogenProjectile;

public class ThrowableHydrogenItem extends Item implements ProjectileItem {

    public ThrowableHydrogenItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.5F, 1.0F);

        if (!level.isClientSide()) {
            HydrogenProjectile proj = createHydrogen(level,
                    player.getX(), player.getEyeY() - 0.1, player.getZ(), stack);
            proj.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
            level.addFreshEntity(proj);
        }

        stack.consume(1, player);
        return InteractionResult.SUCCESS;
    }

    private HydrogenProjectile createHydrogen(Level level, double x, double y, double z, ItemStack stack) {
        HydrogenProjectile proj = new HydrogenProjectile(NukeMod.HYDROGEN_PROJECTILE.get(), level);
        proj.setPos(x, y, z);
        proj.setItem(stack);
        return proj;
    }

    @Override
    public HydrogenProjectile asProjectile(Level level, Position position, ItemStack stack, Direction direction) {
        return createHydrogen(level, position.x(), position.y(), position.z(), stack);
    }
}
