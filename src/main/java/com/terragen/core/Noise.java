package com.terragen.core;

import java.util.Random;

/**
 * Seeded improved-Perlin noise (2D + 3D) with a fractal helper.
 * Pure Java, deterministic per seed, safe to share between threads (immutable).
 * Output of noise2/noise3 is roughly in [-1, 1]; fbm2 is normalised to the same range.
 */
public final class Noise {
    private final int[] p = new int[512];
    private final double offX, offY, offZ;

    public Noise(long seed) {
        Random r = new Random(seed);
        int[] perm = new int[256];
        for (int i = 0; i < 256; i++) perm[i] = i;
        for (int i = 255; i > 0; i--) {
            int j = r.nextInt(i + 1);
            int t = perm[i];
            perm[i] = perm[j];
            perm[j] = t;
        }
        for (int i = 0; i < 512; i++) p[i] = perm[i & 255];
        offX = r.nextDouble() * 256;
        offY = r.nextDouble() * 256;
        offZ = r.nextDouble() * 256;
    }

    private static double fade(double t) {
        return t * t * t * (t * (t * 6 - 15) + 10);
    }

    private static double lerp(double t, double a, double b) {
        return a + t * (b - a);
    }

    private static double grad2(int h, double x, double y) {
        switch (h & 7) {
            case 0: return x + y;
            case 1: return -x + y;
            case 2: return x - y;
            case 3: return -x - y;
            case 4: return x;
            case 5: return -x;
            case 6: return y;
            default: return -y;
        }
    }

    private static double grad3(int h, double x, double y, double z) {
        int hh = h & 15;
        double u = hh < 8 ? x : y;
        double v = hh < 4 ? y : (hh == 12 || hh == 14 ? x : z);
        return ((hh & 1) == 0 ? u : -u) + ((hh & 2) == 0 ? v : -v);
    }

    public double noise2(double x, double y) {
        x += offX;
        y += offY;
        double fx = Math.floor(x), fy = Math.floor(y);
        int X = (int) fx & 255, Y = (int) fy & 255;
        x -= fx;
        y -= fy;
        double u = fade(x), v = fade(y);
        int aa = p[p[X] + Y], ab = p[p[X] + Y + 1];
        int ba = p[p[X + 1] + Y], bb = p[p[X + 1] + Y + 1];
        double r = lerp(v,
                lerp(u, grad2(aa, x, y), grad2(ba, x - 1, y)),
                lerp(u, grad2(ab, x, y - 1), grad2(bb, x - 1, y - 1)));
        return r * 1.35;
    }

    public double noise3(double x, double y, double z) {
        x += offX;
        y += offY;
        z += offZ;
        double fx = Math.floor(x), fy = Math.floor(y), fz = Math.floor(z);
        int X = (int) fx & 255, Y = (int) fy & 255, Z = (int) fz & 255;
        x -= fx;
        y -= fy;
        z -= fz;
        double u = fade(x), v = fade(y), w = fade(z);
        int a = p[X] + Y, aa = p[a] + Z, ab = p[a + 1] + Z;
        int b = p[X + 1] + Y, ba = p[b] + Z, bb = p[b + 1] + Z;
        double r = lerp(w,
                lerp(v,
                        lerp(u, grad3(p[aa], x, y, z), grad3(p[ba], x - 1, y, z)),
                        lerp(u, grad3(p[ab], x, y - 1, z), grad3(p[bb], x - 1, y - 1, z))),
                lerp(v,
                        lerp(u, grad3(p[aa + 1], x, y, z - 1), grad3(p[ba + 1], x - 1, y, z - 1)),
                        lerp(u, grad3(p[ab + 1], x, y - 1, z - 1), grad3(p[bb + 1], x - 1, y - 1, z - 1))));
        return r * 1.1;
    }

    /**
     * Cellular (Worley) noise. Coordinates are in cell units (1 cell = 1.0).
     * out[0] = distance to the nearest feature point, out[1] = distance to the second nearest,
     * out[2] = a stable 0..1 id for the nearest cell (use it for per-cell height / type).
     */
    public void cell(double x, double z, double[] out) {
        int ix = (int) Math.floor(x), iz = (int) Math.floor(z);
        double best = 9, second = 9, id = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int cx = ix + dx, cz = iz + dz;
                int h1 = p[(p[cx & 255] + (cz & 255)) & 255];
                int h2 = p[(h1 + p[cz & 255] + 91) & 255];
                int h3 = p[(h2 + p[cx & 255] + 37) & 255];
                double px = cx + 0.15 + 0.7 * (h1 / 255.0);
                double pz = cz + 0.15 + 0.7 * (h2 / 255.0);
                double ddx = x - px, ddz = z - pz;
                double d = Math.sqrt(ddx * ddx + ddz * ddz);
                if (d < best) {
                    second = best;
                    best = d;
                    id = h3 / 255.0;
                } else if (d < second) {
                    second = d;
                }
            }
        }
        out[0] = best;
        out[1] = second;
        out[2] = id;
    }

    /** Fractal 2D noise, normalised to roughly [-1, 1]. */
    public double fbm2(double x, double y, int octaves) {
        double sum = 0, amp = 1, norm = 0, f = 1;
        for (int i = 0; i < octaves; i++) {
            sum += amp * noise2(x * f, y * f);
            norm += amp;
            amp *= 0.5;
            f *= 2.03;
        }
        return sum / norm;
    }
}
