package com.terragen.core;

import java.util.Arrays;
import java.util.Random;

/** Turns one sampled column into 256 blocks (bedrock, layers, water, lava, islands, caves). */
public final class ColumnBuilder {
    private ColumnBuilder() {
    }

    /** col must have length 256; every entry is overwritten. */
    public static void fill(B[] col, TerrainShaper sh, TerrainShaper.Column c, int wx, int wz, Random rnd) {
        Arrays.fill(col, B.AIR);
        BiomeDef d = c.biome;
        int h = c.height;
        col[0] = B.BEDROCK;
        for (int y = 1; y <= 3; y++) {
            int chance = y == 1 ? 60 : (y == 2 ? 35 : 15);
            col[y] = rnd.nextInt(100) < chance ? B.BEDROCK : B.STONE;
        }
        for (int y = 4; y <= h; y++) col[y] = layer(d, c, h, y, h - y, rnd);

        for (int y = h + 1; y <= TerrainShaper.SEA_LEVEL; y++) col[y] = B.WATER;
        if (d.iceTop && h < TerrainShaper.SEA_LEVEL) col[TerrainShaper.SEA_LEVEL] = B.ICE;
        if (c.lavaLevel > h) {
            for (int y = h + 1; y <= c.lavaLevel && y < 256; y++) col[y] = B.LAVA;
        }

        if (c.islandTop >= 0) {
            for (int y = c.islandBottom; y <= c.islandTop; y++) {
                int dep = c.islandTop - y;
                col[y] = dep == 0 ? d.top : (dep <= 3 ? d.filler : B.STONE);
            }
        }

        for (int y = 5; y <= h; y++) {
            if (sh.isCave(wx, y, wz, h)) col[y] = y <= 10 ? B.LAVA : B.AIR;
        }
    }

    private static B layer(BiomeDef d, TerrainShaper.Column c, int h, int y, int depth, Random rnd) {
        if (depth > d.fillerDepth + 5 && depth > d.strataDepth) return B.STONE;

        if (h < TerrainShaper.SEA_LEVEL) { // underwater floor
            if (depth == 0 && d.speckle != null && rnd.nextInt(d.speckleDen) == 0) return d.speckle;
            if (depth <= 2) return d.under;
            if (depth <= 4) return d.filler == B.PACKED_ICE || d.filler == B.CLAY_BLACK ? B.STONE : d.filler;
            return B.STONE;
        }

        B top = d.top;
        if (c.patch > 0.45 && d.alt != null) top = d.alt;
        if (d.shore != null && h <= TerrainShaper.SEA_LEVEL + 2) top = d.shore;

        if (d.cap != null && h >= d.capY && depth < d.capDepth) return d.cap;
        if (d.rock != null && h >= d.rockY) return depth <= 3 ? d.rock : B.STONE;

        if (d.strata != null) {
            if (depth == 0) return top;
            return depth <= d.strataDepth ? d.strata[y % d.strata.length] : B.STONE;
        }
        if (depth == 0) return top;
        if (depth <= d.fillerDepth) return d.filler;
        return depth <= d.fillerDepth + 5 ? d.deep : B.STONE;
    }
}
