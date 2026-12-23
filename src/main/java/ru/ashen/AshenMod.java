package ru.ashen;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import ru.ashen.entity.*;
import ru.ashen.world.AshenWorld;

public class AshenMod implements ModInitializer {
    public static final EntityType<WardenEntity> WARDEN = boss("ash_warden", WardenEntity::new, 1.2f, 3.0f);
    public static final EntityType<AbbessEntity> ABBESS = boss("abbess", AbbessEntity::new, 0.9f, 2.6f);
    public static final EntityType<HuntsmanEntity> HUNTSMAN = boss("huntsman", HuntsmanEntity::new, 1.2f, 2.6f);
    public static final EntityType<SmithEntity> SMITH = boss("smith", SmithEntity::new, 1.5f, 3.2f);
    public static final EntityType<QueenEntity> QUEEN = boss("queen", QueenEntity::new, 0.9f, 2.8f);
    public static final EntityType<KingEntity> KING = boss("king", KingEntity::new, 1.6f, 3.8f);

    public static final Item BELL = item("dead_bell", new BellItem(new Item.Settings().group(ItemGroup.MISC).maxCount(1)));
    public static final Item HEART_SHARD = item("heart_shard", new Item(new Item.Settings().group(ItemGroup.MISC).fireproof()));
    public static final Item EMBER_CROWN = item("ember_crown",
            new EndingItem(new Item.Settings().group(ItemGroup.MISC).maxCount(1).fireproof(), true));
    public static final Item QUIET_BELL = item("quiet_bell",
            new EndingItem(new Item.Settings().group(ItemGroup.MISC).maxCount(1).fireproof(), false));

    public static Identifier id(String path) {
        return new Identifier("ashen", path);
    }

    private static Item item(String name, Item item) {
        return Registry.register(Registry.ITEM, id(name), item);
    }

    private static <T extends AbstractBoss> EntityType<T> boss(String name, EntityType.EntityFactory<T> factory, float w, float h) {
        return Registry.register(Registry.ENTITY_TYPE, id(name),
                FabricEntityTypeBuilder.<T>create(SpawnGroup.MONSTER, factory)
                        .dimensions(EntityDimensions.fixed(w, h))
                        .trackRangeBlocks(64)
                        .fireImmune()
                        .build());
    }

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(WARDEN, AbstractBoss.attributes(300, 0.25));
        FabricDefaultAttributeRegistry.register(ABBESS, AbstractBoss.attributes(260, 0.22));
        FabricDefaultAttributeRegistry.register(HUNTSMAN, AbstractBoss.attributes(340, 0.28));
        FabricDefaultAttributeRegistry.register(SMITH, AbstractBoss.attributes(400, 0.2));
        FabricDefaultAttributeRegistry.register(QUEEN, AbstractBoss.attributes(360, 0.3));
        FabricDefaultAttributeRegistry.register(KING, AbstractBoss.attributes(600, 0.26));
        Stamina.register();
        AshenWorld.register();
    }
}
