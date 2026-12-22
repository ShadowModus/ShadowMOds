package com.shadowsystem;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ShadowSystem.ID)
public class Events {
    private static final int KILLS = 10;
    private static final int RUN = 1000;

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getPlayer() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.getPlayer();
        Hunter.applyStats(p);
        CompoundNBT d = Hunter.data(p);
        if (!d.getBoolean("started")) {
            d.putBoolean("started", true);
            d.putInt("level", 1);
            d.putLong("day", day(p));
            Gates.give(p, new ItemStack(ShadowSystem.KEY_E.get()));
            Hunter.say(p, "Ты стал Игроком. Задания: кнопка L. Статус: /system");
            Hunter.grant(p, "root");
        }
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent e) {
        LivingEntity dead = e.getEntityLiving();
        if (dead.level.isClientSide) return;
        if (dead instanceof ServerPlayerEntity) {
            ServerPlayerEntity p = (ServerPlayerEntity) dead;
            if (Hunter.data(p).getInt("gate") != 0) Gates.close(p);
            return;
        }
        Object source = e.getSource().getEntity();
        ServerPlayerEntity p = null;
        if (source instanceof ServerPlayerEntity) {
            p = (ServerPlayerEntity) source;
        } else if (source instanceof WolfEntity && ((WolfEntity) source).getOwner() instanceof ServerPlayerEntity) {
            p = (ServerPlayerEntity) ((WolfEntity) source).getOwner();
        }
        int boss = dead.getPersistentData().getInt("sl_boss");
        // босс мог умереть и не от руки игрока (лава, падение)
        if (boss > 0 && p == null) p = (ServerPlayerEntity) dead.level.getNearestPlayer(dead, 128);
        if (p == null || !(dead instanceof IMob)) return;

        CompoundNBT d = Hunter.data(p);
        Hunter.addXp(p, Math.max(1, (int) (dead.getMaxHealth() / 4)));
        d.putInt("souls", Math.min(20, d.getInt("souls") + 1));
        if (!d.getBoolean("dailyDone")) {
            d.putInt("kills", d.getInt("kills") + 1);
            checkDaily(p);
        }
        if (boss > 0 && d.getInt("gate") == boss) Gates.cleared(p, boss);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.player;
        // раз в секунду, чтобы не грузить тики
        if (p.tickCount % 20 != 0) return;
        Hunter.applyStats(p);
        CompoundNBT d = Hunter.data(p);

        if (p.isSprinting() && d.contains("x") && !d.getBoolean("dailyDone")) {
            double dx = p.getX() - d.getDouble("x");
            double dz = p.getZ() - d.getDouble("z");
            double step = Math.sqrt(dx * dx + dz * dz);
            if (step < 20) {
                d.putDouble("run", d.getDouble("run") + step);
                checkDaily(p);
            }
        }
        d.putDouble("x", p.getX());
        d.putDouble("z", p.getZ());

        long today = day(p);
        if (today > d.getLong("day")) {
            if (!d.getBoolean("dailyDone") && Hunter.level(p) >= 3) {
                p.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 20 * 60, 1));
                p.addEffect(new EffectInstance(Effects.WEAKNESS, 20 * 60));
                Hunter.say(p, "Ежедневное задание провалено. Штраф на 1 минуту.");
            }
            d.putLong("day", today);
            d.putBoolean("dailyDone", false);
            d.putInt("kills", 0);
            d.putDouble("run", 0);
            Hunter.say(p, "Новое задание: убить " + KILLS + " монстров и пробежать " + RUN + " м.");
        }
    }

    private static void checkDaily(ServerPlayerEntity p) {
        CompoundNBT d = Hunter.data(p);
        if (d.getInt("kills") < KILLS || d.getDouble("run") < RUN) return;
        d.putBoolean("dailyDone", true);
        d.putInt("points", d.getInt("points") + 3);
        p.setHealth(p.getMaxHealth());
        Gates.give(p, new ItemStack(ShadowSystem.MANA_CRYSTAL.get(), 2));
        Hunter.say(p, "Ежедневное задание выполнено: +3 очка, лечение, 2 кристалла.");
        Hunter.grant(p, "daily");
    }

    private static long day(ServerPlayerEntity p) {
        return p.server.overworld().getDayTime() / 24000L;
    }

    static String dailyText(CompoundNBT d) {
        if (d.getBoolean("dailyDone")) return "выполнено";
        return "монстры " + d.getInt("kills") + "/" + KILLS + ", бег " + (int) d.getDouble("run") + "/" + RUN + " м";
    }
}
