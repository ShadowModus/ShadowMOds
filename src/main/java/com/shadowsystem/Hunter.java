package com.shadowsystem;

import net.minecraft.advancements.Advancement;
import net.minecraft.entity.ai.attributes.Attribute;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Util;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;

import java.util.UUID;

/** Прогресс игрока. Хранится в PlayerPersisted и переживает смерть. */
public final class Hunter {
    private static final UUID STR = UUID.fromString("6d1c3a10-1111-4c2a-9a01-000000000001");
    private static final UUID AGI = UUID.fromString("6d1c3a10-1111-4c2a-9a01-000000000002");
    private static final UUID VIT = UUID.fromString("6d1c3a10-1111-4c2a-9a01-000000000003");

    public static CompoundNBT data(PlayerEntity p) {
        CompoundNBT root = p.getPersistentData();
        CompoundNBT persisted = root.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
        root.put(PlayerEntity.PERSISTED_NBT_TAG, persisted);
        CompoundNBT data = persisted.getCompound(ShadowSystem.ID);
        persisted.put(ShadowSystem.ID, data);
        return data;
    }

    public static int level(PlayerEntity p) { return Math.max(1, data(p).getInt("level")); }

    public static int xpNeeded(int level) { return 20 + level * 10; }

    public static String rank(int level) {
        if (level >= 30) return "S";
        if (level >= 22) return "A";
        if (level >= 16) return "B";
        if (level >= 10) return "C";
        if (level >= 5) return "D";
        return "E";
    }

    public static void say(PlayerEntity p, String text) {
        p.sendMessage(new StringTextComponent("[Система] " + text).withStyle(TextFormatting.AQUA), Util.NIL_UUID);
    }

    public static void addXp(ServerPlayerEntity p, int amount) {
        CompoundNBT d = data(p);
        int level = level(p);
        int xp = d.getInt("xp") + amount;
        while (xp >= xpNeeded(level)) {
            xp -= xpNeeded(level);
            level++;
            d.putInt("points", d.getInt("points") + 3);
            say(p, "Уровень повышен: " + level + " (ранг " + rank(level) + "). +3 очка: /system stat");
        }
        d.putInt("level", level);
        d.putInt("xp", xp);
        if (level >= 5) grant(p, "rank_d");
        if (level >= 30) grant(p, "rank_s");
    }

    public static boolean spend(ServerPlayerEntity p, String key, int n) {
        CompoundNBT d = data(p);
        n = Math.min(n, d.getInt("points"));
        if (n <= 0) return false;
        d.putInt("points", d.getInt("points") - n);
        d.putInt(key, d.getInt(key) + n);
        applyStats(p);
        return true;
    }

    public static void grant(ServerPlayerEntity p, String name) {
        Advancement adv = p.server.getAdvancements().getAdvancement(new ResourceLocation(ShadowSystem.ID, name));
        if (adv != null) p.getAdvancements().award(adv, "done");
    }

    public static void applyStats(PlayerEntity p) {
        CompoundNBT d = data(p);
        set(p, Attributes.ATTACK_DAMAGE, STR, d.getInt("str") * 0.25D);
        set(p, Attributes.MOVEMENT_SPEED, AGI, Math.min(d.getInt("agi"), 40) * 0.001D);
        set(p, Attributes.MAX_HEALTH, VIT, d.getInt("vit"));
    }

    private static void set(PlayerEntity p, Attribute attribute, UUID id, double value) {
        ModifiableAttributeInstance inst = p.getAttribute(attribute);
        if (inst == null) return;
        AttributeModifier old = inst.getModifier(id);
        if (old != null && old.getAmount() == value) return;
        inst.removeModifier(id);
        inst.addPermanentModifier(new AttributeModifier(id, "shadowsystem", value, AttributeModifier.Operation.ADDITION));
    }
}
