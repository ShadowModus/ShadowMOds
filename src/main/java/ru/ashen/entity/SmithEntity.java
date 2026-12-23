package ru.ashen.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Кузнец без Лица: броня, стойка и окна для удара. */
public class SmithEntity extends AbstractBoss {
    private static final int HAMMER = 1, WAVE = 2, STAGGER = 3;
    private float poise;
    private Vec3d dir = Vec3d.ZERO;
    private Vec3d origin = Vec3d.ZERO;

    public SmithEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world, "smith");
    }

    @Override
    protected int choose(double distance) {
        if (distance < 4.5) return random.nextFloat() < 0.7f ? HAMMER : WAVE;
        return distance < 14 ? WAVE : 0;
    }

    @Override
    protected int poseOf(int attack) {
        return attack == HAMMER ? POSE_BOTH : POSE_RIGHT;
    }

    @Override
    protected int windup() {
        return attack == STAGGER ? 1 : super.windup() + 4;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean open = attack == STAGGER || recovery > 0;
        // в броне получает половину урона, в открытом окне полный с добавкой
        boolean result = super.damage(source, open ? amount * 1.4f : amount * 0.5f);
        if (result && !world.isClient && attack != STAGGER) {
            poise += amount;
            if (poise > 45) {
                poise = 0;
                attack = STAGGER;
                attackTick = 0;
                sound(SoundEvents.ITEM_SHIELD_BREAK, 0.6f);
            }
        }
        return result;
    }

    @Override
    protected void perform(int attack, int t, LivingEntity target) {
        if (attack == HAMMER) {
            sound(SoundEvents.BLOCK_ANVIL_LAND, 0.5f);
            particles(ParticleTypes.LAVA, getPos().add(forward().multiply(2.5)), 14, 1);
            hit(5, 0.4, 15);
            endAttack(phase > 1 ? 30 : 45);
        } else if (attack == WAVE) {
            if (t == 0) {
                face(target);
                dir = forward();
                origin = getPos();
            }
            Vec3d front = origin.add(dir.multiply(1.5 + t * 1.2));
            particles(ParticleTypes.FLAME, front, 20, 0.6);
            hitAround(front, 1.8, 9);
            if (phase > 1) {
                Vec3d side = new Vec3d(-dir.z, 0, dir.x).multiply(t * 0.6);
                particles(ParticleTypes.FLAME, front.add(side), 10, 0.4);
                particles(ParticleTypes.FLAME, front.subtract(side), 10, 0.4);
                hitAround(front.add(side), 1.5, 9);
                hitAround(front.subtract(side), 1.5, 9);
            }
            if (t >= 10) endAttack(30);
        } else {
            particles(ParticleTypes.CRIT, getPos().add(0, 2.5, 0), 4, 0.5);
            if (t >= 60) endAttack(10);
        }
    }
}
