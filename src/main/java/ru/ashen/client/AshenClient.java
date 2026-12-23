package ru.ashen.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendereregistry.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.network.PacketByteBuf;
import org.lwjgl.glfw.GLFW;
import ru.ashen.AshenMod;
import ru.ashen.Stamina;

public class AshenClient implements ClientModInitializer {
    private static float stamina = Stamina.MAX;

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.INSTANCE.register(AshenMod.WARDEN, (dispatcher, context) -> new WardenRenderer(dispatcher));

        KeyBinding dodge = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.ashen.dodge", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.ashen"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (dodge.wasPressed()) {
                if (client.player == null) continue;
                PacketByteBuf buf = PacketByteBufs.create();
                buf.writeFloat(client.player.input.movementForward);
                buf.writeFloat(client.player.input.movementSideways);
                ClientPlayNetworking.send(Stamina.DODGE, buf);
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(Stamina.SYNC, (client, handler, buf, sender) -> {
            float value = buf.readFloat();
            client.execute(() -> stamina = value);
        });

        HudRenderCallback.EVENT.register((matrices, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.player.isCreative() || client.player.isSpectator()) return;
            int x = 8, y = client.getWindow().getScaledHeight() - 16, width = 100;
            DrawableHelper.fill(matrices, x - 1, y - 1, x + width + 1, y + 6, 0xAA000000);
            DrawableHelper.fill(matrices, x, y, x + (int) (width * stamina / Stamina.MAX), y + 5, 0xFF4CAF50);
        });
    }
}
