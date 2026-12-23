package ru.ashen.world;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.StructureAccessor;
import ru.ashen.AshenMod;

import java.util.Random;

/** Все три локации строятся кодом. Мир вызывает generate по одному чанку за раз. */
public class RuinPiece extends StructurePiece {
    public static final int GATE = 0, CHAPEL = 1, TOWER = 2, ABBEY = 3, WOOD = 4, FORGE = 5, PALACE = 6, THRONE = 7;

    private final int kind;
    private final BlockPos center;

    public RuinPiece(int kind, BlockPos center) {
        super(AshenWorld.PIECE, 0);
        this.kind = kind;
        this.center = center;
        int r = radius(kind);
        this.boundingBox = new BlockBox(center.getX() - r, center.getY() - 6, center.getZ() - r,
                center.getX() + r, center.getY() + 18, center.getZ() + r);
    }

    public RuinPiece(NbtCompound tag) {
        super(AshenWorld.PIECE, tag);
        this.kind = tag.getInt("Kind");
        this.center = new BlockPos(tag.getInt("CX"), tag.getInt("CY"), tag.getInt("CZ"));
    }

    @Override
    protected void toNbt(NbtCompound tag) {
        tag.putInt("Kind", kind);
        tag.putInt("CX", center.getX());
        tag.putInt("CY", center.getY());
        tag.putInt("CZ", center.getZ());
    }

    private static int radius(int kind) {
        return kind == CHAPEL ? 8 : kind == TOWER ? 5 : kind == THRONE ? 18 : 15;
    }

    @Override
    public boolean generate(StructureWorldAccess world, StructureAccessor accessor, ChunkGenerator generator,
                            Random random, BlockBox box, ChunkPos chunkPos, BlockPos pos) {
        int r = radius(kind);
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                if (kind != CHAPEL && x * x + z * z > r * r) continue;
                for (int y = -6; y < 0; y++) set(world, box, x, y, z, Blocks.COBBLESTONE.getDefaultState());
                set(world, box, x, 0, z, floor(x, z));
                for (int y = 1; y <= 18; y++) set(world, box, x, y, z, Blocks.AIR.getDefaultState());
            }
        }
        if (kind == GATE) gate(world, box);
        else if (kind == CHAPEL) chapel(world, box, random);
        else if (kind == TOWER) tower(world, box, random);
        else if (kind == ABBEY) abbey(world, box);
        else if (kind == WOOD) wood(world, box);
        else if (kind == FORGE) forge(world, box);
        else if (kind == PALACE) palace(world, box);
        else throne(world, box);
        return true;
    }

    private void gate(StructureWorldAccess world, BlockBox box) {
        // кольцо разрушенных стен с входом на юге
        for (int x = -15; x <= 15; x++) {
            for (int z = -15; z <= 15; z++) {
                int d = x * x + z * z;
                if (d > 225 || d < 182 || (z > 0 && Math.abs(x) <= 3)) continue;
                int height = 2 + noise(x, z) % 4;
                for (int y = 1; y <= height; y++) set(world, box, x, y, z, brick(x + y, z));
            }
        }
        // ворота: две башни и перемычка
        for (int y = 1; y <= 9; y++) {
            for (int x = 4; x <= 5; x++) {
                for (int z = 12; z <= 13; z++) {
                    set(world, box, x, y, z, brick(x, z + y));
                    set(world, box, -x, y, z, brick(-x, z + y));
                }
            }
        }
        for (int x = -3; x <= 3; x++) set(world, box, x, 8, 12, brick(x, 8));
        // колонны, за которыми можно укрыться
        for (int[] p : new int[][]{{8, 6}, {-8, 6}, {8, -6}, {-8, -6}}) {
            for (int y = 1; y <= 3 + noise(p[0], p[1]) % 3; y++) set(world, box, p[0], y, p[1], Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState());
            set(world, box, p[0] + 1, 1, p[1], Blocks.SOUL_LANTERN.getDefaultState());
        }
        set(world, box, 0, 1, 0, AshenWorld.ALTAR.getDefaultState());
    }

    private void abbey(StructureWorldAccess world, BlockBox box) {
        // мелкая вода вокруг каменных дорожек
        for (int x = -14; x <= 14; x++) {
            for (int z = -14; z <= 14; z++) {
                if (x * x + z * z < 180 && Math.abs(x) > 2 && Math.abs(z) > 2) set(world, box, x, 0, z, Blocks.WATER.getDefaultState());
            }
        }
        for (int i = -12; i <= 12; i += 6) {
            column(world, box, -13, i / 2 - 1, 7, Blocks.PRISMARINE_BRICKS.getDefaultState());
            column(world, box, 13, i / 2 - 1, 7, Blocks.PRISMARINE_BRICKS.getDefaultState());
            column(world, box, i / 2, -13, 7, Blocks.PRISMARINE_BRICKS.getDefaultState());
        }
        for (int x = -6; x <= 6; x++) set(world, box, x, 7, -13, Blocks.DARK_PRISMARINE.getDefaultState());
        set(world, box, 0, 1, 0, AshenWorld.ABBESS_ALTAR.getDefaultState());
    }

    private void wood(StructureWorldAccess world, BlockBox box) {
        for (int x = -14; x <= 14; x++) {
            for (int z = -14; z <= 14; z++) {
                int d = x * x + z * z;
                if (d > 196) continue;
                set(world, box, x, 0, z, (noise(x, z) % 3 == 0 ? Blocks.COARSE_DIRT : Blocks.PODZOL).getDefaultState());
                if (d > 100 && noise(x, z) % 13 == 0) {
                    column(world, box, x, z, 4 + noise(z, x) % 4, Blocks.STRIPPED_DARK_OAK_LOG.getDefaultState());
                } else if (noise(z, x) % 41 == 0) {
                    set(world, box, x, 1, z, Blocks.BONE_BLOCK.getDefaultState());
                }
            }
        }
        set(world, box, 0, 1, 0, AshenWorld.HUNTSMAN_ALTAR.getDefaultState());
    }

    private void forge(StructureWorldAccess world, BlockBox box) {
        for (int x = -14; x <= 14; x++) {
            for (int z = -14; z <= 14; z++) {
                if (x * x + z * z > 196) continue;
                boolean pool = Math.abs(Math.abs(x) - 8) <= 1 && Math.abs(Math.abs(z) - 7) <= 1;
                set(world, box, x, 0, z, (pool ? Blocks.LAVA : noise(x, z) % 4 == 0 ? Blocks.COAL_BLOCK : Blocks.BLACKSTONE).getDefaultState());
                if (x * x + z * z > 170 && !(z > 0 && Math.abs(x) <= 3)) {
                    column(world, box, x, z, 2 + noise(x, z) % 3, Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState());
                }
            }
        }
        for (int x = -2; x <= 2; x++) column(world, box, x, -12, 3, Blocks.NETHER_BRICKS.getDefaultState());
        set(world, box, -3, 1, -11, Blocks.ANVIL.getDefaultState());
        set(world, box, 0, 1, 0, AshenWorld.SMITH_ALTAR.getDefaultState());
    }

    private void palace(StructureWorldAccess world, BlockBox box) {
        for (int x = -14; x <= 14; x++) {
            for (int z = -14; z <= 14; z++) {
                if (x * x + z * z > 196) continue;
                set(world, box, x, 0, z, (((x + z) & 1) == 0 ? Blocks.QUARTZ_BLOCK : Blocks.POLISHED_BLACKSTONE).getDefaultState());
                if (x * x + z * z > 172 && !(z > 0 && Math.abs(x) <= 3)) {
                    column(world, box, x, z, 5 + noise(x, z) % 3, Blocks.LIGHT_BLUE_STAINED_GLASS.getDefaultState());
                }
            }
        }
        for (int[] p : new int[][]{{7, 7}, {-7, 7}, {7, -7}, {-7, -7}}) {
            column(world, box, p[0], p[1], 6, Blocks.QUARTZ_PILLAR.getDefaultState());
            set(world, box, p[0], 7, p[1], Blocks.SEA_LANTERN.getDefaultState());
        }
        set(world, box, 0, 1, 0, AshenWorld.QUEEN_ALTAR.getDefaultState());
    }

    private void throne(StructureWorldAccess world, BlockBox box) {
        for (int x = -12; x <= 12; x++) {
            for (int z = -13; z <= 13; z++) {
                set(world, box, x, 0, z, (Math.abs(x) <= 1 ? Blocks.RED_NETHER_BRICKS : Blocks.POLISHED_BLACKSTONE_BRICKS).getDefaultState());
                boolean wall = Math.abs(x) == 12 || Math.abs(z) == 13;
                if (wall && !(z == 13 && Math.abs(x) <= 2)) {
                    column(world, box, x, z, 9 - noise(x, z) % 4, Blocks.BLACKSTONE.getDefaultState());
                }
            }
        }
        for (int z = -8; z <= 8; z += 8) {
            column(world, box, -8, z, 9, Blocks.GILDED_BLACKSTONE.getDefaultState());
            column(world, box, 8, z, 9, Blocks.GILDED_BLACKSTONE.getDefaultState());
            set(world, box, -8, 10, z, Blocks.SOUL_LANTERN.getDefaultState());
            set(world, box, 8, 10, z, Blocks.SOUL_LANTERN.getDefaultState());
        }
        for (int x = -2; x <= 2; x++) set(world, box, x, 1, -11, Blocks.GOLD_BLOCK.getDefaultState());
        column(world, box, 0, -12, 4, Blocks.GOLD_BLOCK.getDefaultState());
        set(world, box, 0, 1, 2, AshenWorld.KING_ALTAR.getDefaultState());
    }

    private void column(StructureWorldAccess world, BlockBox box, int x, int z, int height, BlockState state) {
        for (int y = 1; y <= height; y++) set(world, box, x, y, z, state);
    }

    private void chapel(StructureWorldAccess world, BlockBox box, Random random) {
        for (int x = -6; x <= 6; x++) {
            for (int z = -8; z <= 8; z++) {
                boolean wall = Math.abs(x) == 6 || Math.abs(z) == 8;
                if (!wall || (z == 8 && Math.abs(x) <= 1)) continue;
                int height = (z == -8 ? 8 - Math.abs(x) / 2 : 5) - noise(x, z) % 3;
                for (int y = 1; y <= height; y++) {
                    boolean window = y >= 2 && y <= 3 && Math.abs(x) == 6 && Math.floorMod(z, 4) == 0;
                    if (!window) set(world, box, x, y, z, brick(x + y, z));
                }
            }
        }
        for (int z = -2; z <= 4; z += 3) {
            for (int x = 2; x <= 4; x++) {
                set(world, box, x, 1, z, Blocks.DARK_OAK_SLAB.getDefaultState());
                set(world, box, -x, 1, z, Blocks.DARK_OAK_SLAB.getDefaultState());
            }
        }
        set(world, box, 0, 1, -4, AshenWorld.BONFIRE.getDefaultState());
        chest(world, box, random, 0, 1, -7, "chests/chapel");
    }

    private void tower(StructureWorldAccess world, BlockBox box, Random random) {
        for (int y = 1; y <= 14; y++) {
            for (int x = -4; x <= 4; x++) {
                for (int z = -4; z <= 4; z++) {
                    int d = x * x + z * z;
                    if (d > 18 || d < 10 || (z > 0 && x == 0 && y <= 2)) continue;
                    if (y > 10 && noise(x + y, z) % 3 == 0) continue;
                    set(world, box, x, y, z, brick(x + y, z));
                }
            }
        }
        chest(world, box, random, 0, 1, -2, "chests/tower");
        set(world, box, 2, 1, 0, Blocks.SOUL_LANTERN.getDefaultState());
    }

    private void chest(StructureWorldAccess world, BlockBox box, Random random, int x, int y, int z, String table) {
        BlockPos p = center.add(x, y, z);
        if (!box.contains(p)) return;
        world.setBlockState(p, Blocks.CHEST.getDefaultState(), 2);
        LootableContainerBlockEntity.setLootTable(world, random, p, AshenMod.id(table));
    }

    private void set(StructureWorldAccess world, BlockBox box, int x, int y, int z, BlockState state) {
        BlockPos p = center.add(x, y, z);
        if (box.contains(p)) world.setBlockState(p, state, 2);
    }

    /** Псевдослучайность по координатам: одинакова для всех чанков. */
    private int noise(int x, int z) {
        int h = (center.getX() + x) * 73428767 ^ (center.getZ() + z) * 912931;
        return (h ^ (h >>> 13)) & 0x7fffffff;
    }

    private BlockState floor(int x, int z) {
        int n = noise(x, z) % 10;
        if (n < 2) return Blocks.COARSE_DIRT.getDefaultState();
        if (n < 4) return Blocks.GRAVEL.getDefaultState();
        if (n < 6) return Blocks.CRACKED_STONE_BRICKS.getDefaultState();
        return Blocks.STONE_BRICKS.getDefaultState();
    }

    private BlockState brick(int x, int z) {
        int n = noise(x * 3, z * 5) % 10;
        if (n < 3) return Blocks.CRACKED_STONE_BRICKS.getDefaultState();
        if (n < 5) return Blocks.MOSSY_STONE_BRICKS.getDefaultState();
        return Blocks.STONE_BRICKS.getDefaultState();
    }
}
