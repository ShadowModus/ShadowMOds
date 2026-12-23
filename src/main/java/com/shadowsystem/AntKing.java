package com.shadowsystem;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.world.BossInfo;
import net.minecraft.world.World;

public class AntKing extends BossEntity {
    public AntKing(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world, BossInfo.Color.PURPLE);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity) {
            ((LivingEntity) target).addEffect(new EffectInstance(Effects.WEAKNESS, 100));
        }
        return hit;
    }
}
