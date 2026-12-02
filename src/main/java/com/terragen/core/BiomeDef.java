package com.terragen.core;

import com.terragen.core.TreeGen.Species;

import java.util.Random;

/** Everything that makes one biome what it is: landform, blocks, trees, plants. Built by {@link Biomes}. */
public final class BiomeDef {
    public enum Shape { FLAT, ROLLING, RIDGED, TERRACE, DUNES, WETLAND, CANYON, BUTTES, COLUMNS, VOLCANO, ARCHIPELAGO }

    public final int id, t, h, w;
    public final String name, vanilla;

    // landform
    public Shape shape = Shape.ROLLING;
    public double base = 70, amp = 10, scale = 150, p1 = 0, p2 = 0;

    // blocks
    public B top = B.GRASS, filler = B.DIRT, deep = B.STONE, under = B.SAND;
    public B shore, alt, speckle, cap, rock;
    public int fillerDepth = 3, speckleDen = 45, capY = 999, capDepth = 2, rockY = 0, lavaLevel = 0, strataDepth = 12;
    public B[] strata;
    public boolean iceTop;

    // life
    public double treeChance = 0, decorChance = 0.5;
    public int treeMaxY = 200;
    public Species[] trees = new Species[0];
    public int[] treeW = new int[0];
    public B[] decor = new B[0];
    public int[] decorW = new int[0];

    BiomeDef(int id, int t, int h, int w, String name, String vanilla) {
        this.id = id;
        this.t = t;
        this.h = h;
        this.w = w;
        this.name = name;
        this.vanilla = vanilla;
    }

    public BiomeDef shape(Shape s, double base, double amp, double scale) {
        this.shape = s;
        this.base = base;
        this.amp = amp;
        this.scale = scale;
        return this;
    }

    public BiomeDef p(double p1, double p2) {
        this.p1 = p1;
        this.p2 = p2;
        return this;
    }

    public BiomeDef surf(B top, B filler, int fillerDepth) {
        this.top = top;
        this.filler = filler;
        this.fillerDepth = fillerDepth;
        return this;
    }

    public BiomeDef deep(B b) {
        this.deep = b;
        return this;
    }

    public BiomeDef under(B b) {
        this.under = b;
        return this;
    }

    public BiomeDef shore(B b) {
        this.shore = b;
        return this;
    }

    public BiomeDef alt(B b) {
        this.alt = b;
        return this;
    }

    public BiomeDef speck(B b, int denominator) {
        this.speckle = b;
        this.speckleDen = denominator;
        return this;
    }

    public BiomeDef cap(int y, B b, int depth) {
        this.capY = y;
        this.cap = b;
        this.capDepth = depth;
        return this;
    }

    public BiomeDef rock(int y, B b) {
        this.rockY = y;
        this.rock = b;
        return this;
    }

    public BiomeDef strata(int depth, B... bands) {
        this.strataDepth = depth;
        this.strata = bands;
        return this;
    }

    public BiomeDef iceTop() {
        this.iceTop = true;
        return this;
    }

    public BiomeDef lava(int level) {
        this.lavaLevel = level;
        return this;
    }

    public BiomeDef treeMaxY(int y) {
        this.treeMaxY = y;
        return this;
    }

    /** trees(chancePerAttempt, Species, weight, Species, weight, ...) */
    public BiomeDef trees(double chance, Object... speciesAndWeights) {
        this.treeChance = chance;
        int n = speciesAndWeights.length / 2;
        trees = new Species[n];
        treeW = new int[n];
        for (int i = 0; i < n; i++) {
            trees[i] = (Species) speciesAndWeights[i * 2];
            treeW[i] = (Integer) speciesAndWeights[i * 2 + 1];
        }
        return this;
    }

    /** decor(chancePerAttempt, B plant, weight, B plant, weight, ...) */
    public BiomeDef decor(double chance, Object... plantsAndWeights) {
        this.decorChance = chance;
        int n = plantsAndWeights.length / 2;
        decor = new B[n];
        decorW = new int[n];
        for (int i = 0; i < n; i++) {
            decor[i] = (B) plantsAndWeights[i * 2];
            decorW[i] = (Integer) plantsAndWeights[i * 2 + 1];
        }
        return this;
    }

    public Species pickTree(Random r) {
        if (trees.length == 0) return null;
        int sum = 0;
        for (int w : treeW) sum += w;
        int v = r.nextInt(sum);
        for (int i = 0; i < trees.length; i++) {
            v -= treeW[i];
            if (v < 0) return trees[i];
        }
        return trees[0];
    }

    public B pickDecor(Random r) {
        if (decor.length == 0) return null;
        int sum = 0;
        for (int w : decorW) sum += w;
        int v = r.nextInt(sum);
        for (int i = 0; i < decor.length; i++) {
            v -= decorW[i];
            if (v < 0) return decor[i];
        }
        return decor[0];
    }
}
