package ru.ashen.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/** Псарь Горм: бой с несколькими целями. */
public class HuntsmanEntity extends AbstractBoss {
    private static final int CHOP = 1, WHISTLE = 2, LEAP = 3;
    private final List<WolfEntity> pack = new ArrayList<>();

    public HuntsmanEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world, "huntsman");
    }

    @Override
    protected int choose(double distance) {
        pack.removeIf(w -> !w.isAlive());
        if (pack.isEmpty() && random.nextFloat() < 0.6f) return WHISTLE;
        if (distance < 4.5) return CHOP;
        return distance < 18 ? LEAP : 0;
    }

    @Override
    protected int poseOf(int attack) {
        return attack == CHOP ? POSE_RIGHT : attack == WHISTLE ? POSE_BOTH : POSE_LEAN;
    }

    @Override
    protected void perform(int attack, int t, LivingEntity target) {
        if (attack == CHOP) {
            if (t % 12 == 0) {
                face(target);
                sound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 0.7f);
                hit(4.5, 0.3, 9);
            }
            if (t >= (phase > 1 ? 24 : 12)) endAttack(28);
        } else if (attack == WHISTLE) {
            for (int i = 0; i < (phase > 1 ? 3 : 2); i++) {
                WolfEntity wolf = EntityType.WOLF.create(world);
                wolf.refreshPositionAndAngles(getX() + random.nextInt(5) - 2, getY(), getZ() + random.nextInt(5) - 2, yaw, 0);
                wolf.setAngryAt(target.getUuid());
                wolf.chooseRandomAngerTime();
                wolf.setTarget(target);
                world.spawnEntity(wolf);
                pack.add(wolf);
            }
            sound(SoundEvents.ENTITY_WOLF_HOWL, 0.6f);
            endAttack(40);
        } else {
            if (t == 0) {
                Vec3d d = target.getPos().subtract(getPos());
                setVelocity(d.x * 0.12, 0.7, d.z * 0.12);
                velocityModified = true;
            } else if (t > 6 && (isOnGround() || t > 30)) {
                sound(SoundEvents.ENTITY_GENERIC_EXPLODE, 0.9f);
                hit(4, -1, 12);
                endAttack(30);
            }
        }
    }

    @Override
    public void onDeath(DamageSource source) {
        for (WolfEntity wolf : pack) wolf.remove();
        super.onDeath(source);
    }
}
