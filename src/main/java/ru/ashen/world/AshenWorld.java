package ru.ashen.world;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.structure.v1.FabricStructureBuilder;
import net.minecraft.block.Block;
import net.minecraft.block.Material;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.structure.StructurePieceType;
import net.minecraft.util.registry.BuiltinRegistries;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.ConfiguredStructureFeature;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.StructureFeature;
import ru.ashen.AshenMod;

public final class AshenWorld {
    public static final Block BONFIRE = new BonfireBlock(FabricBlockSettings.of(Material.STONE).strength(-1f, 3600000f).luminance(14));
    public static final Block ALTAR = new AltarBlock(FabricBlockSettings.of(Material.METAL).strength(-1f, 3600000f).luminance(7));
    public static final StructurePieceType PIECE = (manager, tag) -> new RuinPiece(tag);

    public static void register() {
        block("bonfire", BONFIRE);
        block("bell_altar", ALTAR);
        Registry.register(Registry.STRUCTURE_PIECE, AshenMod.id("ruin"), PIECE);
        // шаг сетки и минимальный отступ в чанках
        structure("warden_gate", RuinPiece.GATE, 28, 10, 48151623);
        structure("ash_chapel", RuinPiece.CHAPEL, 18, 6, 23421516);
        structure("watchtower", RuinPiece.TOWER, 14, 5, 16234215);
    }

    private static void block(String name, Block block) {
        Registry.register(Registry.BLOCK, AshenMod.id(name), block);
        Registry.register(Registry.ITEM, AshenMod.id(name), new BlockItem(block, new Item.Settings().group(ItemGroup.MISC)));
    }

    private static void structure(String name, int kind, int spacing, int separation, int salt) {
        StructureFeature<DefaultFeatureConfig> feature = new RuinFeature(kind);
        FabricStructureBuilder.create(AshenMod.id(name), feature)
                .step(GenerationStep.Feature.SURFACE_STRUCTURES)
                .defaultConfig(spacing, separation, salt)
                .adjustsSurface()
                .register();
        ConfiguredStructureFeature<?, ?> configured = BuiltinRegistries.add(BuiltinRegistries.CONFIGURED_STRUCTURE_FEATURE,
                AshenMod.id(name), feature.configure(DefaultFeatureConfig.DEFAULT));
        RegistryKey<ConfiguredStructureFeature<?, ?>> key = BuiltinRegistries.CONFIGURED_STRUCTURE_FEATURE.getKey(configured).get();
        BiomeModifications.addStructure(BiomeSelectors.foundInOverworld().and(context -> {
            Biome.Category category = context.getBiome().getCategory();
            return category != Biome.Category.OCEAN && category != Biome.Category.RIVER;
        }), key);
    }
}
