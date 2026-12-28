package org.minisoft.nuketnt;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import org.minisoft.nuketnt.client.renderer.FallingNukeRenderer;
import org.minisoft.nuketnt.client.renderer.FallingHydrogenRenderer;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.minisoft.nuketnt.entity.HydrogenProjectile;
import org.minisoft.nuketnt.entity.NukeProjectile;

@Mod(value = NukeMod.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = NukeMod.MODID, value = Dist.CLIENT)
public class NukeModClient {

    public NukeModClient(ModContainer container) {
        // 配置屏幕代码保持不变
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        NukeMod.LOGGER.info("HELLO FROM CLIENT SETUP");
    }

    @SuppressWarnings("unchecked")
    private static <E extends Entity> EntityRendererProvider<Entity> adapt(EntityRendererProvider<E> provider) {
        return (EntityRendererProvider<Entity>) provider;
    }

    @SubscribeEvent
    static void onRegisterRenderers(RegisterEvent event) {
        event.register(
                BuiltInClientRegistries.ENTITY_RENDERER.key(),
                Identifier.fromNamespaceAndPath(NukeMod.MODID, "falling_nuke"),
                () -> adapt(FallingNukeRenderer::new)
        );
        event.register(
                BuiltInClientRegistries.ENTITY_RENDERER.key(),
                Identifier.fromNamespaceAndPath(NukeMod.MODID, "falling_hydrogen"),
                () -> adapt(FallingHydrogenRenderer::new)
        );
        event.register(
                BuiltInClientRegistries.ENTITY_RENDERER.key(),
                Identifier.fromNamespaceAndPath(NukeMod.MODID, "nuke_projectile"),
                () -> adapt(ThrownItemRenderer<NukeProjectile>::new)
        );
        event.register(
                BuiltInClientRegistries.ENTITY_RENDERER.key(),
                Identifier.fromNamespaceAndPath(NukeMod.MODID, "hydrogen_projectile"),
                () -> adapt(ThrownItemRenderer<HydrogenProjectile>::new)
        );
    }
}
