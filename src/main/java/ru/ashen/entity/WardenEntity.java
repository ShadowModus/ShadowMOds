package ru.ashen.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Ортвин: учит читать замах. */
public class WardenEntity extends AbstractBoss {
    private static final int CLEAVE = 1, SLAM = 2, CHARGE = 3;
    private Vec3d dir = Vec3d.ZERO;

    public WardenEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world, "ash_warden");
    }

    @Override
    protected int choose(double distance) {
        if (distance < 4.5) return random.nextFloat() < 0.65f ? CLEAVE : SLAM;
        return distance < 16 ? CHARGE : 0;
    }

    @Override
    protected int poseOf(int attack) {
        return attack == CLEAVE ? POSE_RIGHT : attack == SLAM ? POSE_BOTH : POSE_LEAN;
    }

    @Override
    protected void perform(int attack, int t, LivingEntity target) {
        if (attack == CLEAVE) {
            sound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 0.5f);
            hit(4.5, 0.3, 10);
            endAttack(phase > 1 ? 18 : 30);
        } else if (attack == SLAM) {
            if (t == 0) {
                sound(SoundEvents.ENTITY_GENERIC_EXPLODE, 0.7f);
                particles(ParticleTypes.EXPLOSION, getPos(), 8, 2.5);
                hit(5, -1, 13);
                if (phase == 1) endAttack(40);
            } else if (t == 14) {
                particles(ParticleTypes.SOUL_FIRE_FLAME, getPos(), 120, 4);
                hit(8, -1, 8);
                endAttack(34);
            }
        } else {
            if (t == 0) {
                Vec3d d = target.getPos().subtract(getPos());
                dir = new Vec3d(d.x, 0, d.z).normalize();
                sound(SoundEvents.ENTITY_RAVAGER_ROAR, 0.8f);
            }
            setVelocity(dir.x * 0.8, getVelocity().y, dir.z * 0.8);
            if (squaredDistanceTo(target) < 5) {
                hit(3, -1, 9);
                endAttack(30);
            } else if (t > 12 || horizontalCollision) {
                endAttack(30);
            }
        }
    }
}
