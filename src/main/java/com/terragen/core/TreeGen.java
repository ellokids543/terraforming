package com.terragen.core;

import java.util.Random;

/**
 * TerraGen's custom trees: 13 shapes, ~25 species (a species = a shape + materials + size).
 * Shapes only: every block goes through a {@link Sink}, so there is no Bukkit dependency.
 * (x, y, z) is always the first free block above the ground. Reach is about 9 blocks
 * horizontally at most; the Bukkit sink additionally clips to the safe populate area.
 */
public final class TreeGen {
    public enum Shape { TWISTED, PARASOL, WILLOW, SPIRE, BAOBAB, SNAG, CRYSTAL, ROUND, SAGUARO, PALM, MUSHROOM, MANGROVE, GIANT }

    public enum Species {
        //             shape            trunk            leaf              trunk2            leaf2              alt% minH maxH  ra   rb  side glow frost space sand
        TWISTED_OAK(Shape.TWISTED, B.LOG_OAK, B.LEAF_OAK, B.LOG_DARK_OAK, B.LEAF_DARK_OAK, 30, 10, 15, 4.0, 3.0, 0, 0, false, 5, false),
        PARASOL_JUNGLE(Shape.PARASOL, B.LOG_JUNGLE, B.LEAF_JUNGLE, null, null, 0, 11, 16, 5.0, 0, 0, 0, false, 6, false),
        ACACIA_UMBRELLA(Shape.PARASOL, B.LOG_ACACIA, B.LEAF_ACACIA, null, null, 0, 6, 9, 3.5, 0, 1, 0, false, 6, false),
        WILLOW_GHOST(Shape.WILLOW, B.LOG_BIRCH, B.LEAF_BIRCH, null, null, 0, 8, 12, 3.2, 2.2, 0, 0, false, 5, false),
        SPIRE_PINE(Shape.SPIRE, B.LOG_SPRUCE, B.LEAF_SPRUCE, null, null, 0, 15, 25, 3.0, 0, 0, 0, false, 5, false),
        SPIRE_PINE_SMALL(Shape.SPIRE, B.LOG_SPRUCE, B.LEAF_SPRUCE, null, null, 0, 8, 13, 2.0, 0, 0, 0, false, 4, false),
        FROST_SPRUCE(Shape.SPIRE, B.LOG_SPRUCE, B.LEAF_SPRUCE, null, null, 0, 12, 20, 3.0, 0, 0, 0, true, 5, false),
        BAOBAB(Shape.BAOBAB, B.LOG_ACACIA, B.LEAF_ACACIA, null, null, 0, 9, 13, 3.0, 0, 0, 0, false, 8, false),
        SNAG_DEAD(Shape.SNAG, B.LOG_DARK_OAK, null, B.LOG_SPRUCE, null, 50, 6, 12, 0, 0, 0, 0, false, 5, false),
        ICE_CRYSTAL(Shape.CRYSTAL, B.PACKED_ICE, B.ICE, null, null, 0, 6, 12, 0, 0, 0, 0, false, 5, false),
        QUARTZ_CRYSTAL(Shape.CRYSTAL, B.QUARTZ, B.GLASS, null, null, 0, 7, 13, 0, 0, 0, 0, false, 5, false),
        SILVER_BIRCH(Shape.ROUND, B.LOG_BIRCH, B.LEAF_BIRCH, null, null, 0, 12, 17, 2.4, 3.6, 1, 0, false, 4, false),
        SAKURA(Shape.ROUND, B.LOG_DARK_OAK, B.WOOL_PINK, null, null, 0, 6, 9, 4.8, 2.6, 3, 0, false, 6, false),
        LANTERN_TREE(Shape.ROUND, B.LOG_DARK_OAK, B.LEAF_JUNGLE, null, null, 0, 7, 10, 3.6, 3.4, 2, 12, false, 6, false),
        SAGUARO(Shape.SAGUARO, B.CACTUS, null, null, null, 0, 5, 8, 0, 0, 0, 0, false, 6, true),
        PALM(Shape.PALM, B.LOG_JUNGLE, B.LEAF_JUNGLE, null, null, 0, 7, 11, 0, 0, 0, 0, false, 5, false),
        MUSHROOM_RED(Shape.MUSHROOM, B.MUSH_STEM, B.CAP_RED, null, null, 0, 5, 9, 3.5, 0, 0, 0, false, 6, false),
        MUSHROOM_BROWN(Shape.MUSHROOM, B.MUSH_STEM, B.CAP_BROWN, null, null, 0, 4, 7, 4.0, 0, 0, 0, false, 6, false),
        MANGROVE(Shape.MANGROVE, B.LOG_JUNGLE, B.LEAF_JUNGLE, null, null, 0, 6, 9, 3.0, 2.0, 0, 0, false, 5, false),
        REDWOOD(Shape.GIANT, B.LOG_SPRUCE, B.LEAF_SPRUCE, null, null, 0, 26, 36, 6.0, 0, 0, 0, false, 9, false),
        TITAN_JUNGLE(Shape.GIANT, B.LOG_JUNGLE, B.LEAF_JUNGLE, null, null, 0, 22, 30, 5.0, 0, 1, 0, false, 9, false),
        EMBER_TREE(Shape.TWISTED, B.LOG_DARK_OAK, B.NETHER_WART, null, null, 0, 9, 13, 3.6, 2.6, 0, 0, false, 5, false);

        public final Shape shape;
        public final B trunk, leaf, trunk2, leaf2;
        public final int pAlt, minH, maxH, side, glow, spacing;
        public final double ra, rb;
        public final boolean frost, needSand;

        Species(Shape shape, B trunk, B leaf, B trunk2, B leaf2, int pAlt, int minH, int maxH,
                double ra, double rb, int side, int glow, boolean frost, int spacing, boolean needSand) {
            this.shape = shape;
            this.trunk = trunk;
            this.leaf = leaf;
            this.trunk2 = trunk2;
            this.leaf2 = leaf2;
            this.pAlt = pAlt;
            this.minH = minH;
            this.maxH = maxH;
            this.ra = ra;
            this.rb = rb;
            this.side = side;
            this.glow = glow;
            this.frost = frost;
            this.spacing = spacing;
            this.needSand = needSand;
        }
    }

    public static final int AXIS_Y = 0, AXIS_X = 1, AXIS_Z = 2;

    public interface Sink {
        void log(int x, int y, int z, B block, int axis);

        void leaf(int x, int y, int z, B block);
    }

    private static final int[][] DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    private TreeGen() {
    }

    public static void grow(Species s, Sink k, Random r, int x, int y, int z) {
        B tr = s.trunk, lf = s.leaf;
        if (s.trunk2 != null && r.nextInt(100) < s.pAlt) {
            tr = s.trunk2;
            if (s.leaf2 != null) lf = s.leaf2;
        }
        switch (s.shape) {
            case TWISTED: twisted(k, r, s, tr, lf, x, y, z); break;
            case PARASOL: parasol(k, r, s, tr, lf, x, y, z); break;
            case WILLOW: willow(k, r, s, tr, lf, x, y, z); break;
            case SPIRE: spire(k, r, s, tr, lf, x, y, z); break;
            case BAOBAB: baobab(k, r, s, tr, lf, x, y, z); break;
            case SNAG: snag(k, r, s, tr, x, y, z); break;
            case CRYSTAL: crystal(k, r, s, tr, lf, x, y, z); break;
            case ROUND: round(k, r, s, tr, lf, x, y, z); break;
            case SAGUARO: saguaro(k, r, s, tr, x, y, z); break;
            case PALM: palm(k, r, s, tr, lf, x, y, z); break;
            case MUSHROOM: mushroom(k, r, s, tr, lf, x, y, z); break;
            case MANGROVE: mangrove(k, r, s, tr, lf, x, y, z); break;
            default: giant(k, r, s, tr, lf, x, y, z); break;
        }
    }

    // ------------------------------------------------------------------ helpers

    private static int height(Species s, Random r) {
        return s.minH + r.nextInt(s.maxH - s.minH + 1);
    }

    private static void blob(Sink k, Random r, B leaf, double cx, double cy, double cz,
                             double rx, double ry, double rz, int glow) {
        int x0 = (int) Math.floor(cx - rx - 1), x1 = (int) Math.ceil(cx + rx + 1);
        int y0 = (int) Math.floor(cy - ry - 1), y1 = (int) Math.ceil(cy + ry + 1);
        int z0 = (int) Math.floor(cz - rz - 1), z1 = (int) Math.ceil(cz + rz + 1);
        for (int x = x0; x <= x1; x++)
            for (int y = y0; y <= y1; y++)
                for (int z = z0; z <= z1; z++) {
                    double dx = (x - cx) / rx, dy = (y - cy) / ry, dz = (z - cz) / rz;
                    double d = dx * dx + dy * dy + dz * dz;
                    if (d <= 1.0 + (r.nextDouble() - 0.5) * 0.4)
                        k.leaf(x, y, z, glow > 0 && r.nextInt(100) < glow ? B.GLOWSTONE : leaf);
                }
    }

    private static void disc(Sink k, Random r, B leaf, int cx, int y, int cz, double rad, double skip) {
        int ir = (int) Math.ceil(rad);
        for (int dx = -ir; dx <= ir; dx++)
            for (int dz = -ir; dz <= ir; dz++) {
                double d2 = dx * dx + dz * dz;
                if (d2 > rad * rad + rad * 0.5) continue;
                if (skip > 0 && d2 > (rad - 1.2) * (rad - 1.2) && r.nextDouble() < skip) continue;
                k.leaf(cx + dx, y, cz + dz, leaf);
            }
    }

    private static int axisFor(double angle) {
        return Math.abs(Math.cos(angle)) >= Math.abs(Math.sin(angle)) ? AXIS_X : AXIS_Z;
    }

    /** Logs a trunk cell, plus a link block so diagonal steps stay connected. */
    private static void trunkStep(Sink k, B tr, int px, int pz, int nx, int nz, int y) {
        if (nx != px && nz != pz) k.log(nx, y, pz, tr, AXIS_Y);
        if (nx != px || nz != pz) k.log(px, y, pz, tr, AXIS_Y);
        k.log(nx, y, nz, tr, AXIS_Y);
    }

    // ------------------------------------------------------------------ shapes

    /** Gnarled snaking trunk, arching branches, big rounded crown. */
    private static void twisted(Sink k, Random r, Species s, B tr, B lf, int x, int y, int z) {
        int h = height(s, r);
        double lean = r.nextDouble() * Math.PI * 2, phase = r.nextDouble() * Math.PI * 2;
        double leanAmt = 0.12 + r.nextDouble() * 0.10, wob = 0.9 + r.nextDouble() * 0.5;
        int[] bx = new int[h], bz = new int[h];
        int px = x, pz = z;
        for (int i = 0; i < h; i++) {
            double ramp = Math.min(1.0, i / 4.0);
            double along = leanAmt * i;
            double side = Math.sin(i * 0.7 + phase) * wob * ramp;
            int nx = (int) Math.round(x + Math.cos(lean) * along - Math.sin(lean) * side);
            int nz = (int) Math.round(z + Math.sin(lean) * along + Math.cos(lean) * side);
            trunkStep(k, tr, px, pz, nx, nz, y + i);
            bx[i] = nx;
            bz[i] = nz;
            px = nx;
            pz = nz;
        }
        for (int[] d : DIRS)
            if (r.nextInt(100) < 55) k.log(x + d[0], y, z + d[1], tr, d[0] != 0 ? AXIS_X : AXIS_Z);
        int nb = 2 + r.nextInt(3);
        for (int b = 0; b < nb; b++) {
            int by = (int) (h * (0.5 + r.nextDouble() * 0.35));
            double a = r.nextDouble() * Math.PI * 2;
            int len = 3 + r.nextInt(2);
            for (int st = 1; st <= len; st++) {
                int ex = bx[by] + (int) Math.round(Math.cos(a) * st);
                int ez = bz[by] + (int) Math.round(Math.sin(a) * st);
                int ey = y + by + st / 2;
                k.log(ex, ey, ez, tr, axisFor(a));
                if (st == len) blob(k, r, lf, ex, ey + 1, ez, 2.6, 2.0, 2.6, 0);
            }
        }
        blob(k, r, lf, bx[h - 1], y + h, bz[h - 1], s.ra, s.rb, s.ra, 0);
    }

    /** Tall trunk topped by a flat disc, like an umbrella. side==1 = leaning acacia version. */
    private static void parasol(Sink k, Random r, Species s, B tr, B lf, int x, int y, int z) {
        int h = height(s, r);
        boolean lean = s.side == 1;
        double ang = r.nextDouble() * Math.PI * 2;
        int px = x, pz = z;
        for (int i = 0; i < h; i++) {
            int nx = lean ? x + (int) Math.round(Math.cos(ang) * 0.3 * i) : x;
            int nz = lean ? z + (int) Math.round(Math.sin(ang) * 0.3 * i) : z;
            trunkStep(k, tr, px, pz, nx, nz, y + i);
            px = nx;
            pz = nz;
        }
        int top = y + h;
        if (!lean) {
            for (int[] d : DIRS) {
                k.log(x + d[0], y, z + d[1], tr, d[0] != 0 ? AXIS_X : AXIS_Z);
                if (r.nextBoolean()) k.log(x + d[0], y + 1, z + d[1], tr, AXIS_Y);
                for (int st = 1; st <= 3; st++)
                    k.log(x + d[0] * st, top - 1, z + d[1] * st, tr, d[0] != 0 ? AXIS_X : AXIS_Z);
            }
        }
        int rad = (int) Math.round(s.ra) + (lean ? 0 : r.nextInt(2));
        disc(k, r, lf, px, top, pz, rad, 0.25);
        disc(k, r, lf, px, top + 1, pz, Math.max(1.2, rad - 2), 0.0);
        disc(k, r, lf, px, top + 2, pz, 1.2, 0.0);
        for (int dx = -rad; dx <= rad; dx++)
            for (int dz = -rad; dz <= rad; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d >= rad - 1 && d <= rad + 0.3 && r.nextInt(100) < 70) k.leaf(px + dx, top - 1, pz + dz, lf);
            }
    }

    /** Pale trunk, arching branches, long hanging leaf curtains. */
    private static void willow(Sink k, Random r, Species s, B tr, B lf, int x, int y, int z) {
        int h = height(s, r);
        double lean = r.nextDouble() * Math.PI * 2;
        int[] bx = new int[h], bz = new int[h];
        int px = x, pz = z;
        for (int i = 0; i < h; i++) {
            bx[i] = x + (int) Math.round(Math.cos(lean) * 0.12 * i);
            bz[i] = z + (int) Math.round(Math.sin(lean) * 0.12 * i);
            trunkStep(k, tr, px, pz, bx[i], bz[i], y + i);
            px = bx[i];
            pz = bz[i];
        }
        int tx = bx[h - 1], tz = bz[h - 1], ty = y + h;
        blob(k, r, lf, tx, ty, tz, s.ra, s.rb, s.ra, 0);
        hang(k, r, lf, tx, ty, tz, s.ra, s.rb, s.ra);
        int nb = 3 + r.nextInt(2);
        for (int b = 0; b < nb; b++) {
            int by = (int) (h * (0.55 + r.nextDouble() * 0.25));
            double a = r.nextDouble() * Math.PI * 2;
            for (int st = 1; st <= 3; st++) {
                int ex = bx[by] + (int) Math.round(Math.cos(a) * st);
                int ez = bz[by] + (int) Math.round(Math.sin(a) * st);
                int ey = y + by + (st == 1 ? 0 : 1);
                k.log(ex, ey, ez, tr, axisFor(a));
                if (st == 3) {
                    blob(k, r, lf, ex, ey + 1, ez, s.ra - 0.6, s.rb - 0.4, s.ra - 0.6, 0);
                    hang(k, r, lf, ex, ey + 1, ez, s.ra - 0.6, s.rb - 0.4, s.ra - 0.6);
                }
            }
        }
    }

    private static void hang(Sink k, Random r, B lf, int cx, int cy, int cz, double rx, double ry, double rz) {
        int irx = (int) Math.ceil(rx), irz = (int) Math.ceil(rz);
        for (int dx = -irx; dx <= irx; dx++)
            for (int dz = -irz; dz <= irz; dz++) {
                double q = dx * dx / (rx * rx) + dz * dz / (rz * rz);
                if (q > 1 || q < 0.30 || r.nextDouble() > 0.55) continue;
                int low = cy - (int) Math.floor(ry * Math.sqrt(1 - q));
                int len = 2 + r.nextInt(5);
                for (int st = 1; st <= len; st++) k.leaf(cx + dx, low - st, cz + dz, lf);
            }
    }

    /** Tall jagged cone. frost = snow flecks on the needles. */
    private static void spire(Sink k, Random r, Species s, B tr, B lf, int x, int y, int z) {
        int h = height(s, r);
        for (int i = 0; i < h; i++) k.log(x, y + i, z, tr, AXIS_Y);
        int maxR = (int) Math.round(s.ra) + (h >= 20 ? 1 : 0);
        int topY = y + h;
        for (int d = 0; d <= h - 5; d++) {
            int rad = Math.min(maxR, (int) Math.round(d * 0.30));
            if (d % 2 == 1 && rad < maxR) rad++;
            int ly = topY - d;
            for (int dx = -rad; dx <= rad; dx++)
                for (int dz = -rad; dz <= rad; dz++) {
                    double q = dx * dx + dz * dz;
                    if (q > rad * rad + rad * 0.5) continue;
                    B b = lf;
                    if (s.frost && q >= rad * rad * 0.5 && r.nextInt(100) < 18) b = B.SNOW_BLOCK;
                    k.leaf(x + dx, ly, z + dz, b);
                }
        }
    }

    /** Fat tapering trunk splaying into flat canopies. */
    private static void baobab(Sink k, Random r, Species s, B tr, B lf, int x, int y, int z) {
        int h = height(s, r);
        int t1 = (int) (h * 0.55), t2 = (int) (h * 0.85);
        for (int i = 0; i < t1; i++) {
            boolean taper = i >= t1 - 2;
            for (int dx = -1; dx <= 1; dx++)
                for (int dz = -1; dz <= 1; dz++) {
                    if (taper && dx != 0 && dz != 0) continue;
                    k.log(x + dx, y + i, z + dz, tr, AXIS_Y);
                }
        }
        for (int i = t1; i < t2; i++)
            for (int dx = 0; dx <= 1; dx++)
                for (int dz = 0; dz <= 1; dz++) k.log(x + dx, y + i, z + dz, tr, AXIS_Y);
        int topY = y + t2;
        k.log(x, topY, z, tr, AXIS_Y);
        int arms = 4 + r.nextInt(2);
        for (int a = 0; a < arms; a++) {
            double ang = a * Math.PI * 2 / arms + (r.nextDouble() - 0.5) * 0.5;
            int ex = x, ey = topY, ez = z;
            for (int st = 1; st <= 4; st++) {
                ex = x + (int) Math.round(Math.cos(ang) * st);
                ez = z + (int) Math.round(Math.sin(ang) * st);
                ey = topY + st / 2;
                k.log(ex, ey, ez, tr, axisFor(ang));
            }
            disc(k, r, lf, ex, ey + 1, ez, s.ra, 0.2);
            disc(k, r, lf, ex, ey + 2, ez, 1.5, 0.0);
        }
    }

    /** Bare dead tree: kinked trunk and a few leafless branches. */
    private static void snag(Sink k, Random r, Species s, B tr, int x, int y, int z) {
        int h = height(s, r);
        int px = x, pz = z;
        double dir = r.nextDouble() * Math.PI * 2;
        int[] bx = new int[h], bz = new int[h];
        for (int i = 0; i < h; i++) {
            int nx = px, nz = pz;
            if (i > 2 && r.nextInt(4) == 0) {
                nx += (int) Math.round(Math.cos(dir));
                nz += (int) Math.round(Math.sin(dir));
                dir += (r.nextDouble() - 0.5) * 2;
            }
            trunkStep(k, tr, px, pz, nx, nz, y + i);
            bx[i] = nx;
            bz[i] = nz;
            px = nx;
            pz = nz;
        }
        int nb = 3 + r.nextInt(3);
        for (int b = 0; b < nb; b++) {
            int by = (int) (h * (0.4 + 0.5 * r.nextDouble()));
            double a = r.nextDouble() * Math.PI * 2;
            int len = 2 + r.nextInt(3);
            int ex = bx[by], ey = y + by, ez = bz[by];
            for (int st = 1; st <= len; st++) {
                ex = bx[by] + (int) Math.round(Math.cos(a) * st);
                ez = bz[by] + (int) Math.round(Math.sin(a) * st);
                ey = y + by + st / 2;
                k.log(ex, ey, ez, tr, axisFor(a));
            }
            if (r.nextBoolean()) k.log(ex, ey + 1, ez, tr, AXIS_Y);
        }
    }

    /** Spiral column of crystal with angled shards. trunk = core block, leaf = tip block. */
    private static void crystal(Sink k, Random r, Species s, B core, B tip, int x, int y, int z) {
        int h = height(s, r);
        for (int i = 0; i < h; i++) k.log(x, y + i, z, core, AXIS_Y);
        for (int i = 0; i < 3; i++) k.leaf(x, y + h + i, z, tip);
        int n = 4 + r.nextInt(3);
        for (int a = 0; a < n; a++) {
            double ang = a * Math.PI * 2 / n + (r.nextDouble() - 0.5) * 0.6;
            int sy = y + (int) (h * (0.3 + 0.45 * r.nextDouble()));
            int len = 3 + r.nextInt(3);
            int px = x, py = sy, pz = z;
            for (int st = 1; st <= len; st++) {
                px = x + (int) Math.round(Math.cos(ang) * st * 0.9);
                pz = z + (int) Math.round(Math.sin(ang) * st * 0.9);
                py = sy + (st * 3) / 4;
                k.log(px, py, pz, core, AXIS_Y);
            }
            k.leaf(px, py + 1, pz, tip);
            k.leaf(px, py + 2, pz, tip);
        }
    }

    /** Straight trunk with one big crown plus side blobs (birch, sakura, lantern tree). */
    private static void round(Sink k, Random r, Species s, B tr, B lf, int x, int y, int z) {
        int h = height(s, r);
        for (int i = 0; i < h; i++) k.log(x, y + i, z, tr, AXIS_Y);
        int ty = y + h;
        blob(k, r, lf, x, ty, z, s.ra, s.rb, s.ra, s.glow);
        for (int j = 0; j < s.side; j++) {
            double a = j * Math.PI * 2 / s.side + r.nextDouble() * 0.8;
            int off = (int) Math.round(s.ra * 0.7);
            int cx = x + (int) Math.round(Math.cos(a) * off), cz = z + (int) Math.round(Math.sin(a) * off);
            int cy = ty - 1 + r.nextInt(2);
            for (int t = 1; t <= off; t++)
                k.log(x + (int) Math.round(Math.cos(a) * t), ty - 1, z + (int) Math.round(Math.sin(a) * t), tr, axisFor(a));
            blob(k, r, lf, cx, cy, cz, s.ra * 0.62, s.rb * 0.85, s.ra * 0.62, s.glow);
        }
    }

    /** Desert cactus with a couple of raised arms. */
    private static void saguaro(Sink k, Random r, Species s, B tr, int x, int y, int z) {
        int h = height(s, r);
        for (int i = 0; i < h; i++) k.log(x, y + i, z, tr, AXIS_Y);
        int arms = 1 + r.nextInt(2);
        for (int a = 0; a < arms; a++) {
            int[] d = DIRS[r.nextInt(4)];
            int ay = y + 2 + r.nextInt(Math.max(1, h - 4));
            k.log(x + d[0], ay, z + d[1], tr, AXIS_Y);
            k.log(x + 2 * d[0], ay, z + 2 * d[1], tr, AXIS_Y);
            int up = 1 + r.nextInt(3);
            for (int u = 0; u <= up; u++) k.log(x + 2 * d[0], ay + u, z + 2 * d[1], tr, AXIS_Y);
        }
    }

    /** Leaning trunk with a crown of drooping fronds. */
    private static void palm(Sink k, Random r, Species s, B tr, B lf, int x, int y, int z) {
        int h = height(s, r);
        double ang = r.nextDouble() * Math.PI * 2, lean = 0.25 + r.nextDouble() * 0.2;
        int px = x, pz = z;
        for (int i = 0; i < h; i++) {
            int nx = x + (int) Math.round(Math.cos(ang) * lean * i);
            int nz = z + (int) Math.round(Math.sin(ang) * lean * i);
            trunkStep(k, tr, px, pz, nx, nz, y + i);
            px = nx;
            pz = nz;
        }
        int ty = y + h;
        k.leaf(px, ty, pz, lf);
        k.leaf(px, ty + 1, pz, lf);
        int fronds = 7;
        for (int f = 0; f < fronds; f++) {
            double a = f * Math.PI * 2 / fronds + (r.nextDouble() - 0.5) * 0.4;
            for (int rr = 1; rr <= 4; rr++) {
                int fx = px + (int) Math.round(Math.cos(a) * rr);
                int fz = pz + (int) Math.round(Math.sin(a) * rr);
                int fy = ty + (rr <= 2 ? 1 : (rr == 3 ? 0 : -1));
                k.leaf(fx, fy, fz, lf);
            }
        }
    }

    /** Giant mushroom: stem plus a domed cap (trunk = stem block, leaf = cap block). */
    private static void mushroom(Sink k, Random r, Species s, B stem, B cap, int x, int y, int z) {
        int h = height(s, r);
        for (int i = 0; i < h; i++) k.log(x, y + i, z, stem, AXIS_Y);
        int cy = y + h;
        int rad = (int) Math.round(s.ra) + r.nextInt(2);
        for (int dx = -rad; dx <= rad; dx++)
            for (int dz = -rad; dz <= rad; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d <= rad) k.leaf(x + dx, cy, z + dz, cap);
                if (d <= rad - 1.5) k.leaf(x + dx, cy + 1, z + dz, cap);
                if (rad >= 4 && d <= rad - 2.5) k.leaf(x + dx, cy + 2, z + dz, cap);
                if (d >= rad - 1.2 && d <= rad) k.leaf(x + dx, cy - 1, z + dz, cap);
            }
    }

    /** Leaning trunk, round crown, arching prop roots that reach down into the ground/water. */
    private static void mangrove(Sink k, Random r, Species s, B tr, B lf, int x, int y, int z) {
        int h = height(s, r);
        double ang = r.nextDouble() * Math.PI * 2;
        int px = x, pz = z;
        for (int i = 0; i < h; i++) {
            int nx = x + (int) Math.round(Math.cos(ang) * 0.2 * i);
            int nz = z + (int) Math.round(Math.sin(ang) * 0.2 * i);
            trunkStep(k, tr, px, pz, nx, nz, y + i);
            px = nx;
            pz = nz;
        }
        int ty = y + h;
        blob(k, r, lf, px, ty, pz, s.ra, s.rb, s.ra, 0);
        blob(k, r, lf, px + (r.nextInt(3) - 1) * 2, ty + 1, pz + (r.nextInt(3) - 1) * 2, s.ra * 0.7, s.rb * 0.8, s.ra * 0.7, 0);
        int roots = 5;
        for (int q = 0; q < roots; q++) {
            double a = q * Math.PI * 2 / roots + (r.nextDouble() - 0.5) * 0.5;
            k.log(x + (int) Math.round(Math.cos(a)), y + 2, z + (int) Math.round(Math.sin(a)), tr, AXIS_Y);
            k.log(x + (int) Math.round(Math.cos(a) * 1.6), y + 1, z + (int) Math.round(Math.sin(a) * 1.6), tr, AXIS_Y);
            int rx = x + (int) Math.round(Math.cos(a) * 2.2), rz = z + (int) Math.round(Math.sin(a) * 2.2);
            for (int dn = 0; dn <= 4; dn++) k.log(rx, y - dn, rz, tr, AXIS_Y);
        }
    }

    /** Colossal 3x3 trunk. side==0 = redwood cone, side==1 = titan jungle tiered canopies. */
    private static void giant(Sink k, Random r, Species s, B tr, B lf, int x, int y, int z) {
        int h = height(s, r);
        for (int i = 0; i < h; i++) {
            boolean full = i < (int) (h * 0.55), plus = i < (int) (h * 0.8);
            for (int dx = -1; dx <= 1; dx++)
                for (int dz = -1; dz <= 1; dz++) {
                    boolean center = dx == 0 && dz == 0, side = dx == 0 || dz == 0;
                    if (full || (plus && side) || center) k.log(x + dx, y + i, z + dz, tr, AXIS_Y);
                }
        }
        int top = y + h;
        if (s.side == 0) {
            int maxR = (int) Math.round(s.ra);
            for (int d = 0; d <= h - 8; d++) {
                int rad = Math.min(maxR, (int) Math.round(d * 0.26));
                if (d % 2 == 1 && rad < maxR) rad++;
                int ly = top - d;
                for (int dx = -rad; dx <= rad; dx++)
                    for (int dz = -rad; dz <= rad; dz++)
                        if (dx * dx + dz * dz <= rad * rad + rad * 0.5) k.leaf(x + dx, ly, z + dz, lf);
            }
        } else {
            disc(k, r, lf, x, top, z, s.ra, 0.2);
            disc(k, r, lf, x, top + 1, z, Math.max(1.5, s.ra - 2), 0.0);
            for (int[] d : DIRS) {
                for (int st = 1; st <= 4; st++)
                    k.log(x + d[0] * st, top - 3 + st / 2, z + d[1] * st, tr, d[0] != 0 ? AXIS_X : AXIS_Z);
                disc(k, r, lf, x + d[0] * 4, top - 1, z + d[1] * 4, 3.5, 0.25);
            }
            int low = y + (int) (h * 0.62);
            for (int[] d : DIRS) {
                for (int st = 2; st <= 4; st++)
                    k.log(x + d[0] * st, low, z + d[1] * st, tr, d[0] != 0 ? AXIS_X : AXIS_Z);
                disc(k, r, lf, x + d[0] * 4, low + 1, z + d[1] * 4, 2.5, 0.2);
            }
        }
    }
}
