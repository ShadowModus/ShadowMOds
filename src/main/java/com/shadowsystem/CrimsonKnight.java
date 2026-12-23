package com.shadowsystem;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.world.BossInfo;
import net.minecraft.world.World;

public class CrimsonKnight extends BossEntity {
    public CrimsonKnight(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world, BossInfo.Color.RED);
    }
}
