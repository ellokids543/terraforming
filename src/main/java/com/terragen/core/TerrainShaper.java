package com.terragen.core;

/**
 * All terrain maths, independent of Bukkit. Everything is a pure function of
 * (seed, world x, world z[, y]) so chunks always line up seamlessly.
 *
 * Three climate noises (temperature, humidity, landform) are flattened to a uniform
 * distribution and compared against the 50 biome centres; the four closest biomes are
 * blended by smooth weights, so there are no hard seams and every biome gets a fair share.
 */
public final class TerrainShaper {
    public static final int SEA_LEVEL = 62;
    private static final double CRATER_R = 0.16;

    /** Measured spread of the climate fbm noises (used to flatten them to uniform). */
    private static final double STD_T = 0.234, STD_H = 0.234, STD_W = 0.234;
    private static final double SIGMA = 0.19, W_SCALE = 0.5;

    private static final BiomeDef[] DEFS = Biomes.ALL;
    private static final double[] CT = new double[DEFS.length], CH = new double[DEFS.length], CW = new double[DEFS.length];

    static {
        for (int i = 0; i < DEFS.length; i++) {
            CT[i] = -0.8 + 0.4 * DEFS[i].t;
            CH[i] = -0.8 + 0.4 * DEFS[i].h;
            CW[i] = DEFS[i].w == 0 ? -0.5 : 0.5;
        }
    }

    public static final class Column {
        /** Top of the natural ground (solid block). */
        public int height;
        public BiomeDef biome;
        /** Floating island vertical extent, or -1 when this column has none. */
        public int islandBottom = -1, islandTop = -1;
        /** Lava surface level for volcano craters, 0 = none. */
        public int lavaLevel;
        /** Low-frequency patch noise, used for alternate surface blocks. */
        public double patch;
        /** The four strongest biome influences (descending) and their normalised weights. */
        public final int[] idx = new int[4];
        public final double[] wt = new double[4];
    }

    private final Settings cfg;
    private final Noise warpX, warpZ, climT, climH, climW, hills, hillsDetail, ridge, spike, mesa, gorge, dune, duneBase,
            fen, canyon, arc, cellN, patchN, isleMask, isleShape, isleDetail, caveA, caveB, caveC, caveMouth;

    private static Noise n(long seed, int k) {
        return new Noise(seed ^ (k * 0x9E3779B97F4A7C15L));
    }

    public TerrainShaper(long seed, Settings cfg) {
        this.cfg = cfg;
        warpX = n(seed, 1);
        warpZ = n(seed, 2);
        climT = n(seed, 3);
        climH = n(seed, 4);
        climW = n(seed, 5);
        hills = n(seed, 6);
        hillsDetail = n(seed, 7);
        ridge = n(seed, 8);
        spike = n(seed, 9);
        mesa = n(seed, 10);
        gorge = n(seed, 11);
        dune = n(seed, 12);
        duneBase = n(seed, 13);
        fen = n(seed, 14);
        canyon = n(seed, 15);
        arc = n(seed, 16);
        cellN = n(seed, 17);
        patchN = n(seed, 18);
        isleMask = n(seed, 19);
        isleShape = n(seed, 20);
        isleDetail = n(seed, 21);
        caveA = n(seed, 22);
        caveB = n(seed, 23);
        caveC = n(seed, 24);
        caveMouth = n(seed, 25);
    }

    private static double clamp(double v, double lo, double hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    private static double smooth(double t) {
        return t * t * (3 - 2 * t);
    }

    /** Roughly gaussian noise value -> roughly uniform in [-1, 1]. */
    private static double uni(double v, double std) {
        return Math.tanh(0.8485 * v / std);
    }

    public void sample(int wx, int wz, Column c) {
        double sx = wx / cfg.horizontalScale, sz = wz / cfg.horizontalScale;

        // Domain warp: bends every feature so nothing lines up on a grid.
        double x = sx + warpX.fbm2(sx / 260.0, sz / 260.0, 2) * 45;
        double z = sz + warpZ.fbm2(sx / 260.0 + 91.7, sz / 260.0 - 33.1, 2) * 45;

        // Climate -> biome weights.
        double bs = cfg.biomeScale;
        double uT = uni(climT.fbm2(x / (820 * bs), z / (820 * bs), 3), STD_T);
        double uH = uni(climH.fbm2(x / (820 * bs) + 500, z / (820 * bs) - 250, 3), STD_H);
        double uW = uni(climW.fbm2(x / (600 * bs) - 77, z / (600 * bs) + 310, 3), STD_W);

        int[] bi = c.idx;
        double[] bw = c.wt;
        for (int j = 0; j < 4; j++) {
            bw[j] = -1;
            bi[j] = 0;
        }
        double inv = 1.0 / (2 * SIGMA * SIGMA);
        for (int i = 0; i < DEFS.length; i++) {
            double dT = uT - CT[i], dH = uH - CH[i], dW = (uW - CW[i]) * W_SCALE;
            double w = Math.exp(-(dT * dT + dH * dH + dW * dW) * inv);
            if (w > bw[3]) {
                int p = 3;
                while (p > 0 && w > bw[p - 1]) {
                    bw[p] = bw[p - 1];
                    bi[p] = bi[p - 1];
                    p--;
                }
                bw[p] = w;
                bi[p] = i;
            }
        }
        double sum = bw[0] + bw[1] + bw[2] + bw[3];
        for (int j = 0; j < 4; j++) bw[j] /= sum;
        BiomeDef dom = DEFS[bi[0]];
        c.biome = dom;

        double h = 0;
        for (int j = 0; j < 4; j++) {
            if (bw[j] < 0.004) continue;
            h += bw[j] * shapeHeight(DEFS[bi[j]], x, z);
        }
        h = SEA_LEVEL + (h - SEA_LEVEL) * cfg.heightScale;
        c.height = (int) clamp(Math.round(h), 4, 245);
        c.patch = patchN.noise2(x / 24.0, z / 24.0);

        c.lavaLevel = 0;
        if (dom.shape == BiomeDef.Shape.VOLCANO && dom.lavaLevel > 0) {
            double[] o = new double[3];
            cellN.cell(x / dom.scale, z / dom.scale, o);
            if (o[2] >= 0.4 && o[0] < CRATER_R * 1.05) c.lavaLevel = dom.lavaLevel;
        }

        c.islandBottom = -1;
        c.islandTop = -1;
        if (cfg.floatingIslands) {
            double m = isleMask.noise2(sx / 230.0 + 300, sz / 230.0);
            double thr = 0.50;
            if (m > thr) {
                double t = clamp((m - thr) / 0.30, 0, 1);
                double top = cfg.islandBaseY + isleShape.fbm2(sx / 45.0, sz / 45.0, 2) * 8 + t * 6;
                double thick = 3 + Math.pow(t, 0.8) * 30 + isleDetail.noise2(sx / 12.0, sz / 12.0) * 3;
                int tp = (int) top, bt = (int) (top - thick);
                if (bt > c.height + 4 && tp < 250) {
                    c.islandTop = tp;
                    c.islandBottom = bt;
                }
            }
        }
    }

    public BiomeDef biomeAt(int wx, int wz) {
        Column c = new Column();
        sample(wx, wz, c);
        return c.biome;
    }

    private static double terrace(double h, double step) {
        double q = Math.floor(h / step);
        double f = h / step - q;
        return (q + smooth(clamp((f - 0.7) / 0.3, 0, 1))) * step;
    }

    private double shapeHeight(BiomeDef d, double x, double z) {
        switch (d.shape) {
            case FLAT:
                return d.base + hillsDetail.fbm2(x / d.scale, z / d.scale, 2) * d.amp;
            case ROLLING:
                return d.base + hills.fbm2(x / d.scale, z / d.scale, 3) * d.amp
                        + hillsDetail.fbm2(x / (d.scale * 0.27), z / (d.scale * 0.27), 2) * d.amp * 0.15;
            case RIDGED: {
                double r = 1 - Math.abs(ridge.fbm2(x / d.scale, z / d.scale, 3));
                r = r * r * r;
                double hgt = d.base + r * d.amp;
                if (d.p1 > 0) {
                    double s = spike.fbm2(x / (d.scale * 0.26), z / (d.scale * 0.26), 2);
                    s = Math.min(1, Math.max(0, s - 0.10) / 0.55);
                    hgt += Math.pow(s, 1.4) * d.p1;
                }
                return hgt;
            }
            case TERRACE: {
                double h0 = d.base + mesa.fbm2(x / d.scale, z / d.scale, 3) * d.amp;
                double hh = terrace(h0, d.p1 > 0 ? d.p1 : 7);
                if (d.p2 > 0) {
                    double g = Math.abs(gorge.fbm2(x / (d.scale * 0.85) + 40, z / (d.scale * 0.85), 2));
                    if (g < 0.07) hh -= smooth(1 - g / 0.07) * d.p2;
                }
                return hh;
            }
            case DUNES: {
                double u = x * 0.6 + z * 0.8, v = -x * 0.8 + z * 0.6;
                double crest = 1 - Math.abs(dune.noise2(u / d.scale, v / (d.scale * 3.1)));
                crest = crest * crest;
                return d.base + duneBase.fbm2(x / 260.0, z / 260.0, 2) * d.amp + crest * d.p1;
            }
            case WETLAND:
                return d.base + fen.fbm2(x / d.scale, z / d.scale, 3) * d.amp;
            case CANYON: {
                double pl = d.base + hills.fbm2(x / d.scale, z / d.scale, 2) * d.amp;
                if (d.p2 > 0) pl = terrace(pl, d.p2);
                double rv = Math.abs(canyon.fbm2(x / (d.scale * 1.3), z / (d.scale * 1.3), 2));
                double w = 0.07;
                return pl - (rv < w ? smooth(1 - rv / w) * d.p1 : 0);
            }
            case BUTTES: {
                double[] o = new double[3];
                cellN.cell(x / d.scale, z / d.scale, o);
                double ground = d.base + hillsDetail.fbm2(x / 45.0, z / 45.0, 2) * 3;
                double edge = d.p2 > 0 ? d.p2 : 0.05, rad = d.p1 > 0 ? d.p1 : 0.36;
                double t = smooth(clamp((rad - o[0]) / edge, 0, 1));
                return ground + t * d.amp * (0.45 + 0.55 * o[2]);
            }
            case COLUMNS: {
                double[] o = new double[3];
                cellN.cell(x / d.scale, z / d.scale, o);
                double colH = d.base + Math.floor(o[2] * d.amp);
                double w = d.p1 > 0 ? d.p1 : 0.06, e = o[1] - o[0];
                double crack = e < w ? (1 - e / w) * d.p2 : 0;
                return colH - crack + hills.fbm2(x / 200.0, z / 200.0, 2) * 6;
            }
            case VOLCANO: {
                double[] o = new double[3];
                cellN.cell(x / d.scale, z / d.scale, o);
                double ground = d.base + hillsDetail.fbm2(x / 45.0, z / 45.0, 2) * 3;
                if (o[2] < 0.4) return ground;
                double rad = d.p1 > 0 ? d.p1 : 0.7;
                double dist = o[0];
                double t = Math.max(0, 1 - dist / rad);
                double hh = d.base + d.amp * Math.pow(t, 1.35);
                if (dist < CRATER_R) {
                    double floor = d.base + d.amp * 0.5;
                    double atRim = d.base + d.amp * Math.pow(1 - CRATER_R / rad, 1.35);
                    double f = dist / CRATER_R;
                    hh = floor + f * f * (atRim - floor);
                }
                return Math.max(ground, hh) + hillsDetail.fbm2(x / 20.0, z / 20.0, 2) * 1.5;
            }
            default: { // ARCHIPELAGO
                double m = arc.fbm2(x / d.scale, z / d.scale, 3);
                double isl = smooth(clamp((m - d.p1) / 0.25, 0, 1));
                double seaFloor = d.base + hillsDetail.fbm2(x / 50.0, z / 50.0, 2) * 3;
                return seaFloor + isl * d.amp;
            }
        }
    }

    /**
     * True when (x, y, z) is carved out by a cave.
     * Spaghetti tunnels everywhere underground plus big caverns below y=52.
     */
    public boolean isCave(int x, int y, int z, int surface) {
        if (!cfg.caves || y < 5) return false;
        int ceiling = surface - 4;
        if (surface > SEA_LEVEL + 1 && caveMouth.noise2(x / 60.0, z / 60.0) > 0.45) ceiling = surface;
        if (y > ceiling) return false;
        double a = caveA.noise3(x / 38.0, y / 26.0, z / 38.0);
        double b = caveB.noise3(x / 38.0 + 211, y / 26.0, z / 38.0 - 97);
        if (a * a + b * b < 0.006) return true;
        if (y < 52) {
            double cc = caveC.noise3(x / 80.0, y / 36.0, z / 80.0);
            if (cc > 0.55) return true;
        }
        return false;
    }
}
