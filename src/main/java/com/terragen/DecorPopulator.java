package com.terragen;

import com.terragen.core.B;
import com.terragen.core.BiomeDef;
import com.terragen.core.TerrainShaper;
import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.generator.BlockPopulator;

import java.util.Random;

/** Grass, flowers, mushrooms, dead bushes and cacti, chosen per biome. */
public class DecorPopulator extends BlockPopulator {
    private final TerraGenGenerator gen;

    public DecorPopulator(TerraGenGenerator gen) {
        this.gen = gen;
    }

    @Override
    public void populate(World world, Random rnd, Chunk chunk) {
        TerrainShaper sh = gen.shaper(world);
        int bx = chunk.getX() << 4, bz = chunk.getZ() << 4;
        for (int i = 0; i < 24; i++) {
            // stay 1 block inside the chunk so neighbour checks (cacti) never leave it
            int x = bx + 1 + rnd.nextInt(14), z = bz + 1 + rnd.nextInt(14);
            BiomeDef def = sh.biomeAt(x, z);
            if (def.decor.length == 0 || rnd.nextDouble() >= def.decorChance) continue;
            int gy = TerraGenGenerator.groundY(world, x, z);
            if (gy < TerrainShaper.SEA_LEVEL || gy > 200) continue;
            if (world.getBlockAt(x, gy + 1, z).getType() != Material.AIR) continue;
            Material ground = world.getBlockAt(x, gy, z).getType();
            B plant = def.pickDecor(rnd);
            if (plant == null) continue;
            if (plant == B.CACTUS) {
                if (ground == Material.SAND) cactus(world, rnd, x, gy + 1, z);
                continue;
            }
            if (!groundOk(plant.need(), ground)) continue;
            put(world, x, gy + 1, z, plant);
        }
    }

    private static boolean groundOk(B.Need need, Material g) {
        switch (need) {
            case SOIL: return g == Material.GRASS || g == Material.DIRT || g == Material.MYCEL;
            case SAND: return g == Material.SAND;
            case DRY: return g == Material.SAND || g == Material.HARD_CLAY || g == Material.STAINED_CLAY
                    || g == Material.DIRT || g == Material.GRASS;
            default: return TerraGenGenerator.solidGround(g);
        }
    }

    @SuppressWarnings("deprecation")
    private static void put(World w, int x, int y, int z, B kind) {
        int i = kind.ordinal();
        w.getBlockAt(x, y, z).setTypeIdAndData(TerraGenGenerator.MAT[i].getId(), TerraGenGenerator.DATA[i], false);
    }

    private static void cactus(World w, Random rnd, int x, int y, int z) {
        int h = 1 + rnd.nextInt(3);
        for (int i = 0; i < h; i++) {
            if (!air(w, x + 1, y + i, z) || !air(w, x - 1, y + i, z)
                    || !air(w, x, y + i, z + 1) || !air(w, x, y + i, z - 1)) return;
            put(w, x, y + i, z, B.CACTUS);
        }
    }

    private static boolean air(World w, int x, int y, int z) {
        return w.getBlockAt(x, y, z).getType() == Material.AIR;
    }
}
