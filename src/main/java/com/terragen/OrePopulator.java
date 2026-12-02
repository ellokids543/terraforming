package com.terragen;

import com.terragen.core.BiomeDef;
import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.generator.BlockPopulator;

import java.util.Random;

/** Vanilla-style ore veins, plus extra emeralds under Spire Peaks. */
public class OrePopulator extends BlockPopulator {
    private final TerraGenGenerator gen;

    public OrePopulator(TerraGenGenerator gen) {
        this.gen = gen;
    }

    @Override
    public void populate(World world, Random rnd, Chunk chunk) {
        int bx = chunk.getX() << 4, bz = chunk.getZ() << 4;
        vein(world, rnd, bx, bz, Material.COAL_ORE, 16, 9, 5, 128);
        vein(world, rnd, bx, bz, Material.IRON_ORE, 12, 6, 5, 64);
        vein(world, rnd, bx, bz, Material.GOLD_ORE, 3, 6, 5, 32);
        vein(world, rnd, bx, bz, Material.REDSTONE_ORE, 6, 6, 5, 16);
        vein(world, rnd, bx, bz, Material.LAPIS_ORE, 2, 5, 5, 30);
        vein(world, rnd, bx, bz, Material.DIAMOND_ORE, 3, 5, 5, 16);
        for (int i = 0; i < 6; i++) {
            int x = bx + rnd.nextInt(16), z = bz + rnd.nextInt(16), y = 4 + rnd.nextInt(36);
            if (gen.shaper(world).biomeAt(x, z).shape != BiomeDef.Shape.RIDGED) continue;
            Block b = world.getBlockAt(x, y, z);
            if (b.getType() == Material.STONE) b.setType(Material.EMERALD_ORE);
        }
    }

    /**
     * Veins are clamped to the chunk being populated. Touching a neighbouring chunk that isn't
     * generated yet would trigger its population from inside ours and recurse until the stack overflows.
     */
    private static void vein(World w, Random rnd, int bx, int bz, Material ore, int count, int size, int minY, int maxY) {
        for (int i = 0; i < count; i++) {
            int x = rnd.nextInt(16), z = rnd.nextInt(16);
            int y = minY + rnd.nextInt(maxY - minY);
            for (int s = 0; s < size; s++) {
                Block b = w.getBlockAt(bx + x, y, bz + z);
                if (b.getType() == Material.STONE) b.setType(ore);
                x = Math.max(0, Math.min(15, x + rnd.nextInt(3) - 1));
                z = Math.max(0, Math.min(15, z + rnd.nextInt(3) - 1));
                y = Math.max(1, y + rnd.nextInt(3) - 1);
            }
        }
    }
}
