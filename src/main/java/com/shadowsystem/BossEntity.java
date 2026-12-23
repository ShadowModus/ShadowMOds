package com.shadowsystem;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.world.BossInfo;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerBossInfo;

/** Общая основа боссов: полоса здоровья, цели и редкий рывок к жертве. */
public abstract class BossEntity extends MonsterEntity {
    private final ServerBossInfo bar;
    private int dashCooldown = 100;

    protected BossEntity(EntityType<? extends MonsterEntity> type, World world, BossInfo.Color color) {
        super(type, world);
        bar = new ServerBossInfo(getDisplayName(), color, BossInfo.Overlay.PROGRESS);
    }

    public static AttributeModifierMap attributes(double health, double damage, double speed) {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, health)
                .add(Attributes.ATTACK_DAMAGE, damage)
                .add(Attributes.MOVEMENT_SPEED, speed)
                .add(Attributes.FOLLOW_RANGE, 48D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D)
                .build();
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new SwimGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        goalSelector.addGoal(5, new WaterAvoidingRandomWalkingGoal(this, 0.8D));
        goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 16F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        bar.setPercent(getHealth() / getMaxHealth());
        // во второй фазе (меньше половины здоровья) рывки вдвое чаще
        dashCooldown -= getHealth() < getMaxHealth() / 2 ? 2 : 1;
        LivingEntity target = getTarget();
        if (dashCooldown > 0 || target == null || !onGround) return;
        double distance = distanceTo(target);
        if (distance < 4 || distance > 16) return;
        setDeltaMovement((target.getX() - getX()) / distance * 1.4D, 0.4D, (target.getZ() - getZ()) / distance * 1.4D);
        dashCooldown = 120;
    }

    @Override
    public void startSeenByPlayer(ServerPlayerEntity player) {
        super.startSeenByPlayer(player);
        bar.setName(getDisplayName());
        bar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayerEntity player) {
        super.stopSeenByPlayer(player);
        bar.removePlayer(player);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT nbt) {
        super.readAdditionalSaveData(nbt);
        bar.setName(getDisplayName());
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier) { return false; }
}
