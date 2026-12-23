package ru.ashen.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import ru.ashen.AshenMod;

/** Эдмар, Король-Уголь: три фазы. */
public class KingEntity extends AbstractBoss {
    private static final int SWEEP = 1, NOVA = 2, EMBERS = 3, METEOR = 4;
    private Vec3d mark = Vec3d.ZERO;

    public KingEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world, "king");
    }

    @Override
    protected int phaseCount() {
        return 3;
    }

    @Override
    protected int windup() {
        return phase == 3 ? 14 : super.windup();
    }

    @Override
    protected int choose(double distance) {
        if (phase == 3 && random.nextFloat() < 0.3f) return METEOR;
        if (distance < 5) return random.nextFloat() < 0.65f ? SWEEP : NOVA;
        if (phase >= 2) return random.nextBoolean() ? EMBERS : METEOR;
        return EMBERS;
    }

    @Override
    protected int poseOf(int attack) {
        return attack == SWEEP ? POSE_RIGHT : attack == EMBERS ? POSE_LEAN : POSE_BOTH;
    }

    @Override
    protected void perform(int attack, int t, LivingEntity target) {
        if (attack == SWEEP) {
            if (t % 14 == 0) {
                face(target);
                sound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 0.4f);
                hit(5.5, 0.1, 12);
            }
            if (t >= (phase - 1) * 14) endAttack(26);
        } else if (attack == NOVA) {
            particles(ParticleTypes.FLAME, getPos(), 150, 3.5);
            sound(SoundEvents.ENTITY_GENERIC_EXPLODE, 0.5f);
            hit(7, -1, 14);
            endAttack(34);
        } else if (attack == EMBERS) {
            face(target);
            if (t % 8 == 0) volley(target, 3 + phase, 13, 0.65);
            if (t >= 16) endAttack(28);
        } else {
            if (t % 18 == 0) mark = target.getPos();
            particles(ParticleTypes.FLAME, mark, 16, 1.3);
            if (t % 18 == 16) {
                particles(ParticleTypes.LAVA, mark, 30, 1.2);
                sound(SoundEvents.ENTITY_GENERIC_EXPLODE, 1.0f);
                hitAround(mark, 3, 13);
                if (t > 36) endAttack(30);
            }
        }
    }

    @Override
    protected void reward() {
        dropStack(new ItemStack(AshenMod.EMBER_CROWN));
        dropStack(new ItemStack(AshenMod.QUIET_BELL));
    }
}
