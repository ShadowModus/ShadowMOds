package com.shadowsystem;

import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, ShadowSystem.ID);

    public static final RegistryObject<EntityType<VenomSerpent>> SERPENT = TYPES.register("venom_serpent",
            () -> EntityType.Builder.<VenomSerpent>of(VenomSerpent::new, EntityClassification.MONSTER)
                    .sized(1.4F, 1.1F).build("venom_serpent"));
    public static final RegistryObject<EntityType<CrimsonKnight>> KNIGHT = TYPES.register("crimson_knight",
            () -> EntityType.Builder.<CrimsonKnight>of(CrimsonKnight::new, EntityClassification.MONSTER)
                    .sized(0.8F, 2.45F).build("crimson_knight"));
    public static final RegistryObject<EntityType<AntKing>> ANT = TYPES.register("ant_king",
            () -> EntityType.Builder.<AntKing>of(AntKing::new, EntityClassification.MONSTER)
                    .sized(0.9F, 2.6F).build("ant_king"));
    public static final RegistryObject<EntityType<ShadowSoldier>> SHADOW = TYPES.register("shadow_soldier",
            () -> EntityType.Builder.<ShadowSoldier>of(ShadowSoldier::new, EntityClassification.CREATURE)
                    .sized(0.6F, 1.95F).build("shadow_soldier"));

    public static void attributes(EntityAttributeCreationEvent e) {
        e.put(SERPENT.get(), BossEntity.attributes(60, 5, 0.3));
        e.put(KNIGHT.get(), BossEntity.attributes(150, 9, 0.28));
        e.put(ANT.get(), BossEntity.attributes(350, 14, 0.32));
        e.put(SHADOW.get(), WolfEntity.createAttributes().build());
    }
}
