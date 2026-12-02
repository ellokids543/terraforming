package com.terragen;

import com.terragen.core.B;
import com.terragen.core.BiomeDef;
import com.terragen.core.Settings;
import com.terragen.core.TerrainShaper;
import com.terragen.core.TreeGen;
import com.terragen.core.TreeGen.Species;
import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.generator.BlockPopulator;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Plants the biome's custom tree species. */
public class TreePopulator extends BlockPopulator {
    private final TerraGenGenerator gen;
    private final Settings cfg;

    public TreePopulator(TerraGenGenerator gen, Settings cfg) {
        this.gen = gen;
        this.cfg = cfg;
    }

    @Override
    public void populate(World world, Random rnd, Chunk chunk) {
        TerrainShaper sh = gen.shaper(world);
        TerrainShaper.Column col = new TerrainShaper.Column();
        int bx = chunk.getX() << 4, bz = chunk.getZ() << 4;
        List<int[]> placed = new ArrayList<>();
        // Bukkit only guarantees this chunk and its +x/+z neighbours exist when populating, so all
        // writes stay inside [bx, bx+31] x [bz, bz+31]. Trees are rooted 9..22 blocks in (reach <= 9),
        // and the sink drops any block that would still land outside, so no chunk load cascade.
        WorldSink sink = new WorldSink(world, bx, bz);
        for (int i = 0; i < 12; i++) {
            int x = bx + 9 + rnd.nextInt(14), z = bz + 9 + rnd.nextInt(14);
            sh.sample(x, z, col);
            BiomeDef def = col.biome;
            if (def.trees.length == 0 || rnd.nextDouble() >= def.treeChance * cfg.treeDensity) continue;
            Species sp = def.pickTree(rnd);
            if (sp == null) continue;
            boolean crowded = false;
            for (int[] q : placed) {
                int dx = q[0] - x, dz = q[1] - z, need = Math.max(sp.spacing, q[2]);
                if (dx * dx + dz * dz < need * need) {
                    crowded = true;
                    break;
                }
            }
            if (crowded) continue;
            int gy = TerraGenGenerator.groundY(world, x, z);
            if (gy < TerrainShaper.SEA_LEVEL || gy > def.treeMaxY) continue;
            Material ground = world.getBlockAt(x, gy, z).getType();
            if (!TerraGenGenerator.solidGround(ground)) continue;
            if (sp.needSand && ground != Material.SAND) continue;
            TreeGen.grow(sp, sink, rnd, x, gy + 1, z);
            placed.add(new int[]{x, z, sp.spacing});
        }
    }

    static boolean isLeaf(Material t) {
        return t == Material.LEAVES || t == Material.LEAVES_2;
    }

    static boolean isPlant(Material t) {
        return t == Material.LONG_GRASS || t == Material.YELLOW_FLOWER || t == Material.RED_ROSE
                || t == Material.DEAD_BUSH || t == Material.BROWN_MUSHROOM || t == Material.RED_MUSHROOM
                || t == Material.SNOW || t == Material.VINE || t == Material.DOUBLE_PLANT;
    }

    /** Writes tree blocks into the world without physics; never replaces solid terrain. */
    private static final class WorldSink implements TreeGen.Sink {
        private final World w;
        private final int minX, minZ;

        WorldSink(World w, int minX, int minZ) {
            this.w = w;
            this.minX = minX;
            this.minZ = minZ;
        }

        private boolean outside(int x, int z) {
            return x < minX || x > minX + 31 || z < minZ || z > minZ + 31;
        }

        @Override
        @SuppressWarnings("deprecation")
        public void log(int x, int y, int z, B kind, int axis) {
            if (y < 1 || y > 253 || outside(x, z)) return;
            Block b = w.getBlockAt(x, y, z);
            Material t = b.getType();
            if (t != Material.AIR && !isLeaf(t) && !isPlant(t)) return;
            int i = kind.ordinal();
            int data = TerraGenGenerator.DATA[i];
            if (kind.hasAxis()) data |= axis == TreeGen.AXIS_X ? 4 : (axis == TreeGen.AXIS_Z ? 8 : 0);
            b.setTypeIdAndData(TerraGenGenerator.MAT[i].getId(), (byte) data, false);
        }

        @Override
        @SuppressWarnings("deprecation")
        public void leaf(int x, int y, int z, B kind) {
            if (y < 1 || y > 254 || outside(x, z)) return;
            Block b = w.getBlockAt(x, y, z);
            Material t = b.getType();
            if (t != Material.AIR && !isPlant(t)) return;
            int i = kind.ordinal();
            b.setTypeIdAndData(TerraGenGenerator.MAT[i].getId(), TerraGenGenerator.DATA[i], false);
        }
    }
}
