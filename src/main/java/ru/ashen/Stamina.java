package ru.ashen;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Стамина, перекат и кадры неуязвимости. Всё считается на сервере. */
public final class Stamina {
    public static final float MAX = 100f;
    public static final float DODGE_COST = 30f;
    public static final float ATTACK_COST = 15f;
    public static final Identifier DODGE = AshenMod.id("dodge");
    public static final Identifier SYNC = AshenMod.id("stamina");

    private static final class State {
        float value = MAX;
        float sent = -1;
        int regenDelay;
        int iframes;
        int cooldown;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();

    private static State of(PlayerEntity player) {
        return STATES.computeIfAbsent(player.getUuid(), k -> new State());
    }

    public static boolean isInvulnerable(PlayerEntity player) {
        return of(player).iframes > 0;
    }

    public static boolean spend(PlayerEntity player, float cost) {
        if (player.isCreative()) return true;
        State s = of(player);
        if (s.value <= 0) return false;
        s.value = Math.max(0, s.value - cost);
        s.regenDelay = 20;
        return true;
    }

    private static void dodge(ServerPlayerEntity player, float forward, float side) {
        State s = of(player);
        if (s.cooldown > 0 || !player.isOnGround() || !spend(player, DODGE_COST)) return;
        if (forward == 0 && side == 0) forward = -1; // без направления: отскок назад
        double yaw = Math.toRadians(player.yaw);
        Vec3d dir = new Vec3d(
                side * Math.cos(yaw) - forward * Math.sin(yaw),
                0,
                forward * Math.cos(yaw) + side * Math.sin(yaw)).normalize().multiply(0.9);
        player.setVelocity(dir.x, 0.25, dir.z);
        player.velocityModified = true;
        s.iframes = 8;
        s.cooldown = 14;
        player.world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ITEM_ARMOR_EQUIP_LEATHER, SoundCategory.PLAYERS, 1f, 0.7f);
    }

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(DODGE, (server, player, handler, buf, sender) -> {
            float forward = MathHelper.clamp(buf.readFloat(), -1f, 1f);
            float side = MathHelper.clamp(buf.readFloat(), -1f, 1f);
            server.execute(() -> dodge(player, forward, side));
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                State s = of(player);
                if (s.iframes > 0) s.iframes--;
                if (s.cooldown > 0) s.cooldown--;
                if (s.regenDelay > 0) s.regenDelay--;
                else s.value = Math.min(MAX, s.value + 2f);
                if (s.value != s.sent) {
                    PacketByteBuf buf = PacketByteBufs.create();
                    buf.writeFloat(s.value);
                    ServerPlayNetworking.send(player, SYNC, buf);
                    s.sent = s.value;
                }
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> STATES.remove(handler.player.getUuid()));
    }
}
