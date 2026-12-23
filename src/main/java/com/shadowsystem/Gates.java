package com.shadowsystem;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.server.ServerWorld;

/** Врата: волна монстров и босс вокруг игрока, без отдельных измерений. */
public final class Gates {
    public static boolean open(ServerPlayerEntity p, int tier) {
        ServerWorld world = p.getLevel();
        if (world.getDifficulty() == Difficulty.PEACEFUL) {
            Hunter.say(p, "Врата не открываются на мирной сложности.");
            return false;
        }
        if (Hunter.data(p).getInt("gate") != 0) {
            Hunter.say(p, "Врата уже открыты. Сбросить: /system close");
            return false;
        }
        EntityType<? extends MobEntity> minion;
        EntityType<? extends MobEntity> boss;
        String name;
        double health;
        double damage;
        if (tier == 1) {
            minion = EntityType.ZOMBIE; boss = ModEntities.SERPENT.get(); name = "Ядовитый змей"; health = 60; damage = 5;
        } else if (tier == 2) {
            minion = EntityType.SKELETON; boss = ModEntities.KNIGHT.get(); name = "Алый рыцарь"; health = 150; damage = 9;
        } else {
            minion = EntityType.HUSK; boss = ModEntities.ANT.get(); name = "Король муравьёв"; health = 350; damage = 14;
        }
        MobEntity chief = spawn(p, boss, tier);
        if (chief == null) {
            Hunter.say(p, "Мало места. Выйди на открытую площадку.");
            return false;
        }
        chief.setCustomName(new StringTextComponent(name));
        chief.setCustomNameVisible(true);
        setBase(chief.getAttribute(Attributes.MAX_HEALTH), health);
        setBase(chief.getAttribute(Attributes.ATTACK_DAMAGE), damage);
        chief.setHealth(chief.getMaxHealth());
        chief.addEffect(new EffectInstance(Effects.GLOWING, 20 * 600));
        chief.getPersistentData().putInt("sl_boss", tier);
        for (int i = 0; i < 2 + tier * 2; i++) spawn(p, minion, tier);
        Hunter.data(p).putInt("gate", tier);
        Hunter.say(p, "Врата открыты. Убей босса: " + name);
        return true;
    }

    private static void setBase(ModifiableAttributeInstance inst, double value) {
        if (inst != null) inst.setBaseValue(value);
    }

    private static MobEntity spawn(ServerPlayerEntity p, EntityType<? extends MobEntity> type, int tier) {
        ServerWorld world = p.getLevel();
        MobEntity mob = type.create(world);
        if (mob == null) return null;
        for (int attempt = 0; attempt < 120; attempt++) {
            double x = p.getX() + world.random.nextInt(17) - 8;
            double z = p.getZ() + world.random.nextInt(17) - 8;
            double y = p.getY() + world.random.nextInt(3);
            mob.moveTo(x, y, z, world.random.nextFloat() * 360F, 0F);
            if (mob.distanceToSqr(p) < 9 || !world.noCollision(mob)) continue;
            mob.finalizeSpawn(world, world.getCurrentDifficultyAt(mob.blockPosition()), SpawnReason.EVENT, null, null);
            mob.setPersistenceRequired();
            mob.getPersistentData().putBoolean("sl_gate", true);
            // чтобы нежить не сгорала днём
            mob.addEffect(new EffectInstance(Effects.FIRE_RESISTANCE, 20 * 600));
            mob.setTarget(p);
            world.addFreshEntity(mob);
            return mob;
        }
        return null;
    }

    public static void cleared(ServerPlayerEntity p, int tier) {
        Hunter.data(p).putInt("gate", 0);
        close(p);
        Hunter.addXp(p, tier == 1 ? 60 : tier == 2 ? 250 : 900);
        give(p, new ItemStack(ShadowSystem.MANA_CRYSTAL.get(), tier * 4));
        if (tier == 1) {
            give(p, new ItemStack(ShadowSystem.FANG.get()));
            Hunter.grant(p, "gate_e");
        } else if (tier == 2) {
            Hunter.data(p).putBoolean("monarch", true);
            Hunter.say(p, "Получен класс: Монарх теней. Команда: /system arise");
            Hunter.grant(p, "gate_c");
        } else {
            Hunter.grant(p, "gate_s");
        }
    }

    public static void close(ServerPlayerEntity p) {
        Hunter.data(p).putInt("gate", 0);
        for (MobEntity mob : p.getLevel().getEntitiesOfClass(MobEntity.class, p.getBoundingBox().inflate(128),
                m -> m.getPersistentData().getBoolean("sl_gate"))) {
            mob.remove();
        }
    }

    public static void give(ServerPlayerEntity p, ItemStack stack) {
        if (!p.inventory.add(stack)) p.drop(stack, false);
    }
}
