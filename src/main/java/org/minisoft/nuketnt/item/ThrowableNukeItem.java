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
import org.minisoft.nuketnt.entity.NukeProjectile;

public class ThrowableNukeItem extends Item implements ProjectileItem {

    public ThrowableNukeItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.5F, 1.0F);

        if (!level.isClientSide()) {
            NukeProjectile proj = createNuke(level,
                    player.getX(), player.getEyeY() - 0.1, player.getZ(), stack);
            proj.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
            level.addFreshEntity(proj);
        }

        stack.consume(1, player);
        return InteractionResult.SUCCESS;
    }

    // 共享工厂：右键投掷和投掷器发射走同一份生成逻辑
    private NukeProjectile createNuke(Level level, double x, double y, double z, ItemStack stack) {
        NukeProjectile proj = new NukeProjectile(NukeMod.NUKE_PROJECTILE.get(), level);
        proj.setPos(x, y, z);
        proj.setItem(stack);
        return proj;
    }

    // 协变返回：返回具体类型 NukeProjectile，无需 import Projectile
    @Override
    public NukeProjectile asProjectile(Level level, Position position, ItemStack stack, Direction direction) {
        return createNuke(level, position.x(), position.y(), position.z(), stack);
    }
}
