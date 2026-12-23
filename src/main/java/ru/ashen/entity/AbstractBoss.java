package ru.ashen.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import ru.ashen.AshenMod;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Общее для всех боссов: замах, удар, окно отдыха, фазы, снаряды. */
public abstract class AbstractBoss extends HostileEntity {
    public static final int POSE_NONE = 0, POSE_RIGHT = 1, POSE_BOTH = 2, POSE_LEAN = 3;

    private static final TrackedData<Integer> POSE =
            DataTracker.registerData(AbstractBoss.class, TrackedDataHandlerRegistry.INTEGER);

    private final String id;
    private final ServerBossBar bossBar;
    private final List<Bolt> bolts = new ArrayList<>();
    protected int attack;
    protected int attackTick;
    protected int recovery = 40;
    protected int phase = 1;

    private static final class Bolt {
        Vec3d pos;
        Vec3d velocity;
        int life = 60;

        Bolt(Vec3d pos, Vec3d velocity) {
            this.pos = pos;
            this.velocity = velocity;
        }
    }

    protected AbstractBoss(EntityType<? extends HostileEntity> type, World world, String id) {
        super(type, world);
        this.id = id;
        this.bossBar = new ServerBossBar(new TranslatableText("entity.ashen." + id), BossBar.Color.YELLOW, BossBar.Style.NOTCHED_10);
        this.experiencePoints = 100;
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder attributes(double health, double speed) {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, health)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 10)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, speed)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48);
    }

    /** Выбор следующей атаки. 0 значит "пока не атаковать". */
    protected abstract int choose(double distance);

    /** Поза замаха для модели. */
    protected abstract int poseOf(int attack);

    /** Вызывается каждый тик после замаха, пока не вызван endAttack. */
    protected abstract void perform(int attack, int sinceWindup, LivingEntity target);

    protected int windup() {
        return phase > 1 ? 16 : 24;
    }

    protected int phaseCount() {
        return 2;
    }

    protected double preferredDistance() {
        return 3;
    }

    public int getAttackPose() {
        return this.dataTracker.get(POSE);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(POSE, POSE_NONE);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 24.0f));
        this.targetSelector.add(1, new FollowTargetGoal<>(this, PlayerEntity.class, true));
        // только для автотеста на сервере, где нет игроков
        if (System.getenv("ASHEN_TEST") != null) {
            this.targetSelector.add(2, new FollowTargetGoal<>(this, VillagerEntity.class, false));
        }
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        bossBar.setPercent(getHealth() / getMaxHealth());
        tickBolts();

        int reached = 1 + (int) ((1 - getHealth() / getMaxHealth()) * phaseCount());
        if (reached > phase && reached <= phaseCount()) {
            phase = reached;
            bossBar.setColor(phase == phaseCount() ? BossBar.Color.RED : BossBar.Color.PURPLE);
            say("dialog.ashen." + id + ".phase" + phase);
            sound(SoundEvents.ENTITY_WITHER_SPAWN, 0.6f);
        }

        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) {
            endAttack(20);
            return;
        }

        if (attack == 0) {
            getLookControl().lookAt(target, 30, 30);
            double distance = distanceTo(target);
            if (distance > preferredDistance()) getNavigation().startMovingTo(target, phase > 1 ? 1.25 : 1.0);
            else getNavigation().stop();
            if (recovery > 0) {
                recovery--;
                return;
            }
            int next = choose(distance);
            if (next != 0) {
                attack = next;
                attackTick = 0;
                dataTracker.set(POSE, poseOf(next));
                sound(SoundEvents.BLOCK_ANVIL_LAND, 0.6f + next * 0.2f);
            }
            return;
        }

        getNavigation().stop();
        attackTick++;
        if (attackTick < windup()) {
            if (attackTick < windup() - 6) face(target);
            particles(ParticleTypes.SMOKE, getPos(), 4, 0.5);
            return;
        }
        perform(attack, attackTick - windup(), target);
    }

    protected void endAttack(int rest) {
        attack = 0;
        attackTick = 0;
        recovery = rest;
        dataTracker.set(POSE, POSE_NONE);
    }

    protected void face(LivingEntity target) {
        float angle = (float) Math.toDegrees(Math.atan2(target.getZ() - getZ(), target.getX() - getX())) - 90f;
        this.yaw = angle;
        this.bodyYaw = angle;
        this.headYaw = angle;
    }

    protected Vec3d forward() {
        double rad = Math.toRadians(bodyYaw);
        return new Vec3d(-Math.sin(rad), 0, Math.cos(rad));
    }

    private List<LivingEntity> victims(double range) {
        return world.getEntitiesByClass(LivingEntity.class, getBoundingBox().expand(range),
                e -> e.isAlive() && (e instanceof PlayerEntity || e == getTarget()));
    }

    /** minDot: -1 бьёт по кругу, больше нуля только перед собой. */
    protected void hit(double range, double minDot, float damage) {
        for (LivingEntity victim : victims(range)) {
            Vec3d to = victim.getPos().subtract(getPos());
            Vec3d flat = new Vec3d(to.x, 0, to.z);
            if (flat.length() > range || flat.normalize().dotProduct(forward()) < minDot) continue;
            strike(victim, damage);
        }
    }

    protected void hitAround(Vec3d spot, double radius, float damage) {
        for (LivingEntity victim : victims(32)) {
            if (victim.getPos().distanceTo(spot) <= radius) strike(victim, damage);
        }
    }

    private void strike(LivingEntity victim, float damage) {
        if (victim.damage(DamageSource.mob(this), damage)) {
            victim.takeKnockback(0.6f, getX() - victim.getX(), getZ() - victim.getZ());
            victim.velocityModified = true;
        }
    }

    /** Веер снарядов в сторону цели. */
    protected void volley(LivingEntity target, int count, double spreadDegrees, double speed) {
        Vec3d start = getPos().add(0, 1.6, 0);
        Vec3d aim = target.getPos().add(0, 1.0, 0).subtract(start).normalize();
        for (int i = 0; i < count; i++) {
            double a = Math.toRadians((i - (count - 1) / 2.0) * spreadDegrees);
            Vec3d v = new Vec3d(aim.x * Math.cos(a) - aim.z * Math.sin(a), aim.y, aim.x * Math.sin(a) + aim.z * Math.cos(a));
            bolts.add(new Bolt(start, v.multiply(speed)));
        }
        sound(SoundEvents.ENTITY_BLAZE_SHOOT, 0.7f);
    }

    private void tickBolts() {
        Iterator<Bolt> it = bolts.iterator();
        while (it.hasNext()) {
            Bolt bolt = it.next();
            bolt.pos = bolt.pos.add(bolt.velocity);
            particles(ParticleTypes.SOUL_FIRE_FLAME, bolt.pos, 3, 0.08);
            boolean struck = false;
            for (LivingEntity victim : victims(40)) {
                if (victim.getBoundingBox().expand(0.3).contains(bolt.pos)) {
                    strike(victim, 7);
                    struck = true;
                }
            }
            if (struck || --bolt.life <= 0) it.remove();
        }
    }

    /** Перенос рядом с точкой; если там занято, босс остаётся на месте. */
    protected boolean blink(Vec3d to) {
        Vec3d from = getPos();
        particles(ParticleTypes.PORTAL, from, 30, 0.6);
        setPosition(to.x, to.y, to.z);
        if (!world.isSpaceEmpty(this)) {
            setPosition(from.x, from.y, from.z);
            return false;
        }
        requestTeleport(to.x, to.y, to.z);
        sound(SoundEvents.ENTITY_ENDERMAN_TELEPORT, 0.8f);
        return true;
    }

    protected void sound(SoundEvent event, float pitch) {
        playSound(event, 1.5f, pitch);
    }

    protected void particles(DefaultParticleType type, Vec3d at, int count, double spread) {
        ((ServerWorld) world).spawnParticles(type, at.x, at.y + 0.3, at.z, count, spread, 0.2, spread, 0.01);
    }

    protected void say(String key) {
        Text text = new TranslatableText(key).formatted(Formatting.GOLD);
        for (ServerPlayerEntity player : bossBar.getPlayers()) player.sendMessage(text, false);
    }

    protected void reward() {
        dropStack(new ItemStack(AshenMod.HEART_SHARD));
    }

    @Override
    public void onDeath(DamageSource source) {
        if (!world.isClient) {
            say("dialog.ashen." + id + ".death");
            reward();
        }
        super.onDeath(source);
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        bossBar.addPlayer(player);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        bossBar.removePlayer(player);
    }
}
