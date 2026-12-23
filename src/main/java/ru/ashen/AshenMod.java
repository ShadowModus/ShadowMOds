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
import ru.ashen.entity.WardenEntity;

public class AshenMod implements ModInitializer {
    public static final EntityType<WardenEntity> WARDEN = Registry.register(
            Registry.ENTITY_TYPE, id("ash_warden"),
            FabricEntityTypeBuilder.<WardenEntity>create(SpawnGroup.MONSTER, WardenEntity::new)
                    .dimensions(EntityDimensions.fixed(1.2f, 3.0f))
                    .trackRangeBlocks(64)
                    .fireImmune()
                    .build());

    public static final Item BELL = Registry.register(Registry.ITEM, id("dead_bell"),
            new BellItem(new Item.Settings().group(ItemGroup.MISC).maxCount(1)));
    public static final Item HEART_SHARD = Registry.register(Registry.ITEM, id("heart_shard"),
            new Item(new Item.Settings().group(ItemGroup.MISC).fireproof()));

    public static Identifier id(String path) {
        return new Identifier("ashen", path);
    }

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(WARDEN, WardenEntity.createWardenAttributes());
        Stamina.register();
        ru.ashen.world.AshenWorld.register();
    }
}
