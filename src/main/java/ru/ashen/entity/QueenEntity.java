package ru.ashen.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Королева Ливия: ложные замахи и удары со спины. */
public class QueenEntity extends AbstractBoss {
    private static final int SLASH = 1, MIRROR = 2, SHARDS = 3;
    private boolean feinted;

    public QueenEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world, "queen");
    }

    @Override
    protected int choose(double distance) {
        feinted = false;
        if (distance < 4) return random.nextFloat() < 0.6f ? SLASH : MIRROR;
        return random.nextBoolean() ? MIRROR : SHARDS;
    }

    @Override
    protected int poseOf(int attack) {
        return attack == SLASH ? POSE_RIGHT : attack == MIRROR ? POSE_LEAN : POSE_BOTH;
    }

    @Override
    protected void perform(int attack, int t, LivingEntity target) {
        if (attack == SLASH) {
            // ложный замах: дым без удара, настоящий удар идёт следом
            if (t == 0 && !feinted && random.nextFloat() < 0.5f) {
                feinted = true;
                attackTick = windup() / 2;
                particles(ParticleTypes.CLOUD, getPos(), 20, 0.5);
                return;
            }
            sound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 1.3f);
            hit(4.5, 0.3, 11);
            endAttack(22);
        } else if (attack == MIRROR) {
            if (t == 0) {
                Vec3d look = target.getRotationVector();
                Vec3d behind = target.getPos().subtract(new Vec3d(look.x, 0, look.z).normalize().multiply(2.5));
                for (int i = 0; i < 3; i++) {
                    double a = i * Math.PI * 2 / 3;
                    particles(ParticleTypes.END_ROD, target.getPos().add(Math.cos(a) * 4, 1, Math.sin(a) * 4), 12, 0.3);
                }
                blink(behind);
                face(target);
            } else if (t >= 12) {
                hit(4, 0.2, 12);
                endAttack(phase > 1 ? 14 : 28);
            }
        } else {
            face(target);
            volley(target, phase > 1 ? 9 : 5, 12, 0.7);
            endAttack(30);
        }
    }
}
