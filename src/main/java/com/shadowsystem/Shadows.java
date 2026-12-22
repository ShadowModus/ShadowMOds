package com.shadowsystem;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;

import java.util.List;

/** Теневые солдаты на основе приручённого волка: следуют за игроком и дерутся. */
public final class Shadows {
    private static List<WolfEntity> list(ServerPlayerEntity p) {
        return p.getLevel().getEntitiesOfClass(WolfEntity.class, p.getBoundingBox().inflate(128),
                w -> w.isAlive() && w.getPersistentData().getBoolean("sl_shadow") && w.isOwnedBy(p));
    }

    public static int count(ServerPlayerEntity p) { return list(p).size(); }

    public static int limit(ServerPlayerEntity p) { return Math.min(8, 1 + Hunter.level(p) / 5); }

    public static void arise(ServerPlayerEntity p) {
        if (!Hunter.data(p).getBoolean("monarch")) {
            Hunter.say(p, "Навык закрыт. Пройди врата ранга C.");
            return;
        }
        int limit = limit(p);
        int have = list(p).size();
        if (have >= limit) {
            Hunter.say(p, "Армия полна: " + have + "/" + limit);
            return;
        }
        if (Hunter.data(p).getInt("souls") <= 0) {
            Hunter.say(p, "Нет душ. Убивай монстров.");
            return;
        }
        ServerWorld world = p.getLevel();
        WolfEntity wolf = EntityType.WOLF.create(world);
        if (wolf == null) return;
        wolf.moveTo(p.getX(), p.getY(), p.getZ(), p.yRot, 0F);
        wolf.tame(p);
        wolf.setCustomName(new StringTextComponent("Теневой солдат"));
        wolf.getPersistentData().putBoolean("sl_shadow", true);
        ModifiableAttributeInstance hp = wolf.getAttribute(Attributes.MAX_HEALTH);
        if (hp != null) hp.setBaseValue(20 + Hunter.level(p) * 2);
        ModifiableAttributeInstance dmg = wolf.getAttribute(Attributes.ATTACK_DAMAGE);
        if (dmg != null) dmg.setBaseValue(4 + Hunter.level(p) * 0.25D);
        wolf.setHealth(wolf.getMaxHealth());
        world.addFreshEntity(wolf);
        Hunter.data(p).putInt("souls", Hunter.data(p).getInt("souls") - 1);
        Hunter.grant(p, "arise");
        Hunter.say(p, "Восстань! " + (have + 1) + "/" + limit);
    }

    public static void dismiss(ServerPlayerEntity p) {
        for (WolfEntity wolf : list(p)) wolf.remove();
        Hunter.say(p, "Армия отозвана.");
    }
}
