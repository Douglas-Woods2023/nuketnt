package org.minisoft.nuketnt;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.minisoft.nuketnt.client.renderer.FallingNukeRenderer;
import org.minisoft.nuketnt.entity.FallingHydrogenEntity;
import org.minisoft.nuketnt.client.renderer.FallingHydrogenRenderer;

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

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // 原子弹渲染器
        event.registerEntityRenderer(NukeMod.FALLING_NUKE.get(), FallingNukeRenderer::new);

        // 氢弹渲染器（使用独立的渲染器）
        event.registerEntityRenderer(NukeMod.FALLING_HYDROGEN.get(), FallingHydrogenRenderer::new);
    }
}