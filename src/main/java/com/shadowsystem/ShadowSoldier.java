package com.shadowsystem;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.world.World;

/** Поведение приручённого волка, но своя модель и тёмная дымка. */
public class ShadowSoldier extends WolfEntity {
    public ShadowSoldier(EntityType<? extends WolfEntity> type, World world) {
        super(type, world);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level.isClientSide && random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.SMOKE, getRandomX(0.6D), getRandomY(), getRandomZ(0.6D), 0D, 0.02D, 0D);
        }
    }
}
