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
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import ru.ashen.AshenMod;

/** Первый босс: замах виден заранее, после удара есть окно для ответа. */
public class WardenEntity extends HostileEntity {
    public static final int IDLE = 0, CLEAVE = 1, SLAM = 2, CHARGE = 3;

    private static final TrackedData<Integer> ATTACK =
            DataTracker.registerData(WardenEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private final ServerBossBar bossBar = new ServerBossBar(
            new TranslatableText("entity.ashen.ash_warden"), BossBar.Color.YELLOW, BossBar.Style.NOTCHED_10);
    private int attackTick;
    private int recovery = 40;
    private boolean secondPhase;
    private boolean chargeHit;
    private Vec3d chargeDir = Vec3d.ZERO;

    public WardenEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 100;
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder createWardenAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 300)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 10)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(ATTACK, IDLE);
    }

    public int getAttack() {
        return this.dataTracker.get(ATTACK);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 24.0f));
        this.targetSelector.add(1, new FollowTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        bossBar.setPercent(getHealth() / getMaxHealth());

        if (!secondPhase && getHealth() < getMaxHealth() / 2) {
            secondPhase = true;
            bossBar.setColor(BossBar.Color.RED);
            say("dialog.ashen.warden.phase2");
            playSound(SoundEvents.ENTITY_WITHER_SPAWN, 1.5f, 0.6f);
        }

        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) {
            endAttack(20);
            return;
        }

        if (getAttack() == IDLE) {
            getLookControl().lookAt(target, 30, 30);
            double distance = distanceTo(target);
            if (distance > 3) getNavigation().startMovingTo(target, secondPhase ? 1.25 : 1.0);
            else getNavigation().stop();
            if (recovery > 0) {
                recovery--;
            } else if (distance < 4.5) {
                start(random.nextFloat() < 0.65f ? CLEAVE : SLAM);
            } else if (distance < 16) {
                start(CHARGE);
            }
            return;
        }

        getNavigation().stop();
        attackTick++;
        int windup = secondPhase ? 16 : 24;

        if (attackTick < windup) {
            // следим за игроком только в начале замаха, чтобы перекат имел смысл
            if (attackTick < windup - 6) face(target);
            particles(ParticleTypes.SMOKE, 4, 0.5);
            return;
        }

        if (getAttack() == CLEAVE) {
            if (attackTick == windup) {
                playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 2f, 0.5f);
                hit(4.5, 0.3, 10);
                endAttack(secondPhase ? 18 : 30);
            }
        } else if (getAttack() == SLAM) {
            if (attackTick == windup) {
                playSound(SoundEvents.ENTITY_GENERIC_EXPLODE, 1.5f, 0.7f);
                particles(ParticleTypes.EXPLOSION, 8, 2.5);
                hit(5.0, -1.0, 13);
                if (!secondPhase) endAttack(40);
            } else if (attackTick == windup + 14) {
                // вторая фаза: следом идёт кольцо душ
                particles(ParticleTypes.SOUL_FIRE_FLAME, 120, 4.0);
                playSound(SoundEvents.ENTITY_BLAZE_SHOOT, 2f, 0.5f);
                hit(8.0, -1.0, 8);
                endAttack(34);
            }
        } else if (getAttack() == CHARGE) {
            if (attackTick == windup) {
                Vec3d d = target.getPos().subtract(getPos());
                chargeDir = new Vec3d(d.x, 0, d.z).normalize();
                chargeHit = false;
                playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 1.5f, 0.8f);
            }
            setVelocity(chargeDir.x * 0.8, getVelocity().y, chargeDir.z * 0.8);
            if (!chargeHit && squaredDistanceTo(target) < 5) {
                chargeHit = target.damage(DamageSource.mob(this), 9);
            }
            if (attackTick > windup + 12 || horizontalCollision) endAttack(30);
        }
    }

    private void start(int attack) {
        this.dataTracker.set(ATTACK, attack);
        this.attackTick = 0;
        playSound(SoundEvents.BLOCK_ANVIL_LAND, 0.6f, attack == CHARGE ? 1.4f : attack == SLAM ? 0.5f : 0.9f);
    }

    private void endAttack(int rest) {
        this.dataTracker.set(ATTACK, IDLE);
        this.attackTick = 0;
        this.recovery = rest;
    }

    private void face(LivingEntity target) {
        float angle = (float) Math.toDegrees(Math.atan2(target.getZ() - getZ(), target.getX() - getX())) - 90f;
        this.yaw = angle;
        this.bodyYaw = angle;
        this.headYaw = angle;
    }

    /** minDot: -1 бьёт по кругу, больше нуля бьёт только перед собой. */
    private void hit(double range, double minDot, float damage) {
        double rad = Math.toRadians(bodyYaw);
        Vec3d forward = new Vec3d(-Math.sin(rad), 0, Math.cos(rad));
        for (PlayerEntity player : world.getEntitiesByClass(PlayerEntity.class, getBoundingBox().expand(range), p -> p.isAlive())) {
            Vec3d to = player.getPos().subtract(getPos());
            Vec3d flat = new Vec3d(to.x, 0, to.z);
            if (flat.length() > range || flat.normalize().dotProduct(forward) < minDot) continue;
            if (player.damage(DamageSource.mob(this), damage)) {
                player.takeKnockback(0.8f, -to.x, -to.z);
                player.velocityModified = true;
            }
        }
    }

    private void particles(net.minecraft.particle.DefaultParticleType type, int count, double spread) {
        ((ServerWorld) world).spawnParticles(type, getX(), getY() + 0.5, getZ(), count, spread, 0.3, spread, 0.02);
    }

    private void say(String key) {
        Text text = new TranslatableText(key).formatted(Formatting.GOLD);
        for (ServerPlayerEntity player : bossBar.getPlayers()) player.sendMessage(text, false);
    }

    @Override
    public void onDeath(DamageSource source) {
        if (!world.isClient) {
            say("dialog.ashen.warden.death");
            dropStack(new ItemStack(AshenMod.HEART_SHARD));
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
