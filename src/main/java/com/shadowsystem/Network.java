package com.shadowsystem;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;

import java.util.function.Supplier;

/** Клиент шлёт действие, сервер выполняет его и возвращает свежие данные. */
public final class Network {
    public static final int OPEN = 0, STR = 1, AGI = 2, VIT = 3, ARISE = 4, DISMISS = 5, CLOSE_GATE = 6, REFRESH = 7;

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ShadowSystem.ID, "main"), () -> "1", "1"::equals, "1"::equals);

    public static void register() {
        CHANNEL.registerMessage(0, Action.class, Action::write, Action::read, Action::handle);
        CHANNEL.registerMessage(1, Sync.class, Sync::write, Sync::read, Sync::handle);
    }

    public static class Action {
        final int id;
        final int amount;

        public Action(int id, int amount) {
            this.id = id;
            this.amount = amount;
        }

        void write(PacketBuffer buf) {
            buf.writeVarInt(id);
            buf.writeVarInt(amount);
        }

        static Action read(PacketBuffer buf) { return new Action(buf.readVarInt(), buf.readVarInt()); }

        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayerEntity p = ctx.get().getSender();
                if (p == null || !p.isAlive()) return;
                if (id == STR) Hunter.spend(p, "str", amount);
                if (id == AGI) Hunter.spend(p, "agi", amount);
                if (id == VIT) Hunter.spend(p, "vit", amount);
                if (id == ARISE) Shadows.arise(p);
                if (id == DISMISS) Shadows.dismiss(p);
                if (id == CLOSE_GATE) Gates.close(p);
                CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new Sync(snapshot(p), id == OPEN));
            });
            ctx.get().setPacketHandled(true);
        }
    }

    public static class Sync {
        final CompoundNBT data;
        final boolean open;

        public Sync(CompoundNBT data, boolean open) {
            this.data = data;
            this.open = open;
        }

        void write(PacketBuffer buf) {
            buf.writeNbt(data);
            buf.writeBoolean(open);
        }

        static Sync read(PacketBuffer buf) { return new Sync(buf.readNbt(), buf.readBoolean()); }

        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() ->
                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SystemScreen.receive(data, open)));
            ctx.get().setPacketHandled(true);
        }
    }

    private static CompoundNBT snapshot(ServerPlayerEntity p) {
        CompoundNBT d = Hunter.data(p).copy();
        int level = Hunter.level(p);
        d.putInt("level", level);
        d.putInt("need", Hunter.xpNeeded(level));
        d.putString("rank", Hunter.rank(level));
        d.putInt("shadows", Shadows.count(p));
        d.putInt("limit", Shadows.limit(p));
        d.putInt("killsNeed", Events.KILLS);
        d.putInt("runNeed", Events.RUN);
        return d;
    }
}
