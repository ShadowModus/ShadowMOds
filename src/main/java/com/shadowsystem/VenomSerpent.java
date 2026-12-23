package com.shadowsystem;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.BossInfo;
import net.minecraft.world.World;

public class VenomSerpent extends BossEntity {
    public VenomSerpent(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world, BossInfo.Color.GREEN);
    }

    // хвост длиннее хитбокса, чтобы он не пропадал на краю экрана
    @Override
    public AxisAlignedBB getBoundingBoxForCulling() { return getBoundingBox().inflate(9D, 1D, 9D); }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity) {
            ((LivingEntity) target).addEffect(new EffectInstance(Effects.POISON, 100));
        }
        return hit;
    }
}
