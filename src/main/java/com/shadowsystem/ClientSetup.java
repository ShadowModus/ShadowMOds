package com.shadowsystem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ShadowSystem.ID, value = Dist.CLIENT)
public class ClientSetup {
    public static final KeyBinding OPEN_KEY =
            new KeyBinding("key.shadowsystem.open", GLFW.GLFW_KEY_K, "itemGroup.shadowsystem");

    public static void register() {
        ClientRegistry.registerKeyBinding(OPEN_KEY);
    }

    @SubscribeEvent
    public static void onKey(InputEvent.KeyInputEvent e) {
        Minecraft mc = Minecraft.getInstance();
        while (OPEN_KEY.consumeClick()) {
            if (mc.player != null && mc.screen == null) {
                Network.CHANNEL.sendToServer(new Network.Action(Network.OPEN, 0));
            }
        }
    }
}
