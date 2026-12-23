package ru.ashen.world;

import net.minecraft.structure.StructureManager;
import net.minecraft.structure.StructureStart;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.DynamicRegistryManager;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.StructureFeature;

public class RuinFeature extends StructureFeature<DefaultFeatureConfig> {
    private final int kind;

    public RuinFeature(int kind) {
        super(DefaultFeatureConfig.CODEC);
        this.kind = kind;
    }

    @Override
    public StructureStartFactory<DefaultFeatureConfig> getStructureStartFactory() {
        return (feature, chunkX, chunkZ, box, references, seed) -> new Start(feature, chunkX, chunkZ, box, references, seed);
    }

    private class Start extends StructureStart<DefaultFeatureConfig> {
        Start(StructureFeature<DefaultFeatureConfig> feature, int chunkX, int chunkZ, BlockBox box, int references, long seed) {
            super(feature, chunkX, chunkZ, box, references, seed);
        }

        @Override
        public void init(DynamicRegistryManager registries, ChunkGenerator generator, StructureManager manager,
                         int chunkX, int chunkZ, Biome biome, DefaultFeatureConfig config) {
            int x = chunkX * 16 + 8;
            int z = chunkZ * 16 + 8;
            int y = generator.getHeight(x, z, Heightmap.Type.WORLD_SURFACE_WG) - 1;
            this.children.add(new RuinPiece(kind, new BlockPos(x, Math.max(y, generator.getSeaLevel()), z)));
            this.setBoundingBoxFromChildren();
        }
    }
}
