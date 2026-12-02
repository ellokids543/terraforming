package com.terragen;

import com.terragen.core.B;
import com.terragen.core.BiomeDef;
import com.terragen.core.Biomes;
import com.terragen.core.ColumnBuilder;
import com.terragen.core.Settings;
import com.terragen.core.TerrainShaper;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.material.MaterialData;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Builds the raw terrain for all 50 biomes. The maths lives in com.terragen.core. */
public class TerraGenGenerator extends ChunkGenerator {
    /** core block kind -> Bukkit material / data. Unknown names fall back to stone instead of crashing. */
    static final MaterialData[] TABLE;
    static final Material[] MAT;
    static final byte[] DATA;
    /** biome id -> vanilla biome (mob spawns, grass and water colour). */
    static final Biome[] VANILLA;

    static {
        B[] all = B.values();
        TABLE = new MaterialData[all.length];
        MAT = new Material[all.length];
        DATA = new byte[all.length];
        for (B b : all) {
            Material m;
            try {
                m = Material.valueOf(b.mat());
            } catch (IllegalArgumentException e) {
                m = Material.STONE;
                System.err.println("[TerraGen] unknown material '" + b.mat() + "' for " + b + ", using STONE");
            }
            MAT[b.ordinal()] = m;
            DATA[b.ordinal()] = (byte) b.data();
            TABLE[b.ordinal()] = new MaterialData(m, (byte) b.data());
        }
        BiomeDef[] defs = Biomes.ALL;
        VANILLA = new Biome[defs.length];
        for (int i = 0; i < defs.length; i++) {
            try {
                VANILLA[i] = Biome.valueOf(defs[i].vanilla);
            } catch (IllegalArgumentException e) {
                VANILLA[i] = Biome.FOREST;
                System.err.println("[TerraGen] unknown vanilla biome '" + defs[i].vanilla + "' for " + defs[i].name + ", using FOREST");
            }
        }
    }

    private final Settings settings;
    private final ConcurrentHashMap<UUID, TerrainShaper> shapers = new ConcurrentHashMap<>();

    public TerraGenGenerator(Settings settings) {
        this.settings = settings;
    }

    public Settings settings() {
        return settings;
    }

    /** One shaper per world, seeded from the world seed. */
    public TerrainShaper shaper(World world) {
        TerrainShaper s = shapers.get(world.getUID());
        if (s == null) {
            s = new TerrainShaper(world.getSeed(), settings);
            TerrainShaper prev = shapers.putIfAbsent(world.getUID(), s);
            if (prev != null) s = prev;
        }
        return s;
    }

    @Override
    public ChunkData generateChunkData(World world, Random rnd, int cx, int cz, BiomeGrid biomes) {
        TerrainShaper sh = shaper(world);
        ChunkData data = createChunkData(world);
        TerrainShaper.Column c = new TerrainShaper.Column();
        B[] col = new B[256];
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = (cx << 4) + lx, wz = (cz << 4) + lz;
                sh.sample(wx, wz, c);
                biomes.setBiome(lx, lz, VANILLA[c.biome.id]);
                ColumnBuilder.fill(col, sh, c, wx, wz, rnd);
                for (int y = 0; y < 256; y++) {
                    B b = col[y];
                    if (b != B.AIR) data.setBlock(lx, y, lz, TABLE[b.ordinal()]);
                }
            }
        }
        return data;
    }

    @Override
    public boolean canSpawn(World world, int x, int z) {
        return true;
    }

    /** Spiral outwards from 0,0 until we find dry, moderately low, non-volcanic land. */
    @Override
    public Location getFixedSpawnLocation(World world, Random random) {
        TerrainShaper sh = shaper(world);
        TerrainShaper.Column c = new TerrainShaper.Column();
        for (int r = 0; r <= 3000; r += 32) {
            int count = Math.max(1, r / 16);
            for (int i = 0; i < count; i++) {
                double ang = i * Math.PI * 2 / count;
                int x = (int) Math.round(Math.cos(ang) * r), z = (int) Math.round(Math.sin(ang) * r);
                sh.sample(x, z, c);
                boolean badShape = c.biome.shape == BiomeDef.Shape.VOLCANO || c.biome.shape == BiomeDef.Shape.ARCHIPELAGO;
                if (!badShape && c.height >= TerrainShaper.SEA_LEVEL + 2 && c.height <= 110) {
                    return new Location(world, x + 0.5, c.height + 1, z + 0.5);
                }
            }
        }
        return new Location(world, 0.5, 100, 0.5);
    }

    @Override
    public List<BlockPopulator> getDefaultPopulators(World world) {
        List<BlockPopulator> list = new ArrayList<>();
        if (settings.ores) list.add(new OrePopulator(this));
        list.add(new TreePopulator(this, settings));
        if (settings.decorations) list.add(new DecorPopulator(this));
        return list;
    }

    /**
     * Highest ground block at x,z: skips air and small plants, stops on anything else
     * (including leaves and water, which callers then reject by type).
     */
    static int groundY(World w, int x, int z) {
        int y = Math.min(254, w.getHighestBlockYAt(x, z));
        while (y > 1) {
            Material t = w.getBlockAt(x, y, z).getType();
            if (t != Material.AIR && !TreePopulator.isPlant(t)) break;
            y--;
        }
        return y;
    }

    /** A block a tree can stand on: real solid ground, not liquid, ice, foliage or plants. */
    static boolean solidGround(Material t) {
        if (t == Material.AIR || TreePopulator.isPlant(t) || TreePopulator.isLeaf(t)) return false;
        return t != Material.STATIONARY_WATER && t != Material.WATER && t != Material.STATIONARY_LAVA
                && t != Material.LAVA && t != Material.ICE && t != Material.LOG && t != Material.LOG_2
                && t != Material.CACTUS;
    }
}
