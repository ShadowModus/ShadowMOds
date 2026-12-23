package com.shadowsystem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ShadowSystem.ID, value = Dist.CLIENT)
public class ClientSetup {
    public static final KeyBinding OPEN_KEY =
            new KeyBinding("key.shadowsystem.open", GLFW.GLFW_KEY_K, "itemGroup.shadowsystem");

    public static void register() {
        ClientRegistry.registerKeyBinding(OPEN_KEY);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.SERPENT.get(),
                m -> new MobRender<>(m, new SerpentModel(), "venom_serpent", 1.5F));
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.KNIGHT.get(),
                m -> new MobRender<>(m, new KnightModel(), "crimson_knight", 1.25F));
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.ANT.get(),
                m -> new MobRender<>(m, new AntModel(), "ant_king", 1.35F));
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.SHADOW.get(),
                m -> new MobRender<>(m, new ShadowModel(), "shadow_soldier", 1.0F));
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
