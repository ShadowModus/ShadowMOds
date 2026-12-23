package ru.ashen.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Сестра Иделла: снаряды и круги под ногами. */
public class AbbessEntity extends AbstractBoss {
    private static final int VOLLEY = 1, MARK = 2, STEP = 3;
    private Vec3d mark = Vec3d.ZERO;

    public AbbessEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world, "abbess");
    }

    @Override
    protected double preferredDistance() {
        return 10;
    }

    @Override
    protected int choose(double distance) {
        if (distance < 4) return STEP;
        return random.nextBoolean() ? VOLLEY : MARK;
    }

    @Override
    protected int poseOf(int attack) {
        return attack == VOLLEY ? POSE_RIGHT : attack == MARK ? POSE_BOTH : POSE_LEAN;
    }

    @Override
    protected void perform(int attack, int t, LivingEntity target) {
        if (attack == VOLLEY) {
            face(target);
            if (t % 10 == 0) volley(target, phase > 1 ? 5 : 3, 14, 0.6);
            if (t >= (phase > 1 ? 20 : 10)) endAttack(30);
        } else if (attack == MARK) {
            // круг появляется под игроком и взрывается через секунду
            if (t == 0 || (phase > 1 && t == 20)) mark = target.getPos();
            particles(ParticleTypes.WITCH, mark, 12, 1.2);
            if (t % 20 == 18) {
                particles(ParticleTypes.EXPLOSION, mark, 4, 1);
                sound(SoundEvents.ENTITY_GENERIC_EXPLODE, 1.3f);
                hitAround(mark, 2.8, 11);
                if (phase == 1 || t > 20) endAttack(30);
            }
        } else {
            double angle = random.nextDouble() * Math.PI * 2;
            blink(target.getPos().add(Math.cos(angle) * 9, 0, Math.sin(angle) * 9));
            endAttack(10);
        }
    }
}
