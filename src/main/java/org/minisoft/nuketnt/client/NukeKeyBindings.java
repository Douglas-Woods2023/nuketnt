package org.minisoft.nuketnt.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.minisoft.nuketnt.NukeMod;
import org.minisoft.nuketnt.item.ThrowableHydrogenItem;
import org.minisoft.nuketnt.item.ThrowableNukeItem;

@EventBusSubscriber(modid = NukeMod.MODID, value = Dist.CLIENT)
public final class NukeKeyBindings {

    private NukeKeyBindings() {}

    public static final KeyMapping.Category NUKE_CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath(NukeMod.MODID, "main"));

    // 保留注册（控制菜单里显示/改键用），但触发不靠它，靠 InputEvent.Key
    public static final KeyMapping THROW_BOMB = new KeyMapping(
            "key.nuketnt.throw_bomb",
            51,
            NUKE_CATEGORY
    );

    @SubscribeEvent
    static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        NukeMod.LOGGER.info("[NukeKeyBind] ① RegisterKeyMappingsEvent 已触发");
        event.registerCategory(NUKE_CATEGORY);
        event.register(THROW_BOMB);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        NukeMod.LOGGER.info("[NukeKeyBind] ⓪ 注册 onKeyInput 到 game bus");
        NeoForge.EVENT_BUS.addListener(NukeKeyBindings::onKeyInput);
    }

    // 这条通路在您环境里实证工作过（② key=51 action=1）
    // GUI 屏蔽用 26.2 迁移指南钦定的 mc.gui.screen()（官方文档原文）
    public static void onKeyInput(InputEvent.Key event) {
        // NukeMod.LOGGER.info("[NukeKeyBind] ② 物理按键 key={} action={}", event.getKey(), event.getAction());

        if (event.getAction() != 1) return;   // GLFW_PRESS
        if (event.getKey() != 51) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null) return;

        if (mc.gui.screen() != null) {
            NukeMod.LOGGER.info("[NukeKeyBind] ②X Screen 打开中，忽略");
            return;
        }

        if (!tryThrow(mc, InteractionHand.MAIN_HAND)) {
            tryThrow(mc, InteractionHand.OFF_HAND);
        }
    }

    private static boolean tryThrow(Minecraft mc, InteractionHand hand) {
        ItemStack stack = mc.player.getItemInHand(hand);
        if (!(stack.getItem() instanceof ThrowableNukeItem)
                && !(stack.getItem() instanceof ThrowableHydrogenItem)) {
            NukeMod.LOGGER.info("[NukeKeyBind] ④X {} 不是投掷弹，跳过", hand);
            return false;
        }

        InteractionResult result = mc.gameMode.useItem(mc.player, hand);
        NukeMod.LOGGER.info("[NukeKeyBind] ④ useItem({}) 返回 {}", hand, result);
        return result.consumesAction();
    }
}
