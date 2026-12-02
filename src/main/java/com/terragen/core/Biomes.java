package com.terragen.core;

import static com.terragen.core.B.*;
import static com.terragen.core.BiomeDef.Shape.*;
import static com.terragen.core.TreeGen.Species.*;

import java.util.ArrayList;
import java.util.List;

/**
 * The 50 biomes: 5 temperature bands x 5 humidity bands x 2 landform types.
 * Index = (temp * 5 + humidity) * 2 + landform. Temperature 0 frozen .. 4 hot,
 * humidity 0 arid .. 4 wet, landform 0 gentle / 1 dramatic.
 */
public final class Biomes {
    private static final B[] MESA = {CLAY_ORANGE, CLAY_ORANGE, CLAY_BROWN, CLAY_ORANGE, CLAY_SILVER, CLAY_WHITE,
            CLAY_YELLOW, CLAY_ORANGE, CLAY_RED, CLAY_BROWN, HARD_CLAY, CLAY_ORANGE};

    public static final BiomeDef[] ALL;

    private Biomes() {
    }

    static {
        List<BiomeDef> l = new ArrayList<>();
        int n = 0;
        // ------------------------------------------------------------ FROZEN (temp 0)
        l.add(new BiomeDef(n++, 0, 0, 0, "Rime Barrens", "ICE_FLATS").shape(FLAT, 66, 4, 90)
                .surf(SNOW_BLOCK, GRAVEL, 2).under(GRAVEL).iceTop().trees(0.05, SNAG_DEAD, 1));
        l.add(new BiomeDef(n++, 0, 0, 1, "Glacier Spires", "ICE_MOUNTAINS").shape(RIDGED, 78, 38, 110).p(48, 0)
                .surf(SNOW_BLOCK, PACKED_ICE, 5).under(GRAVEL).trees(0.03, ICE_CRYSTAL, 1));
        l.add(new BiomeDef(n++, 0, 1, 0, "Frost Tundra", "ICE_FLATS").shape(ROLLING, 70, 12, 140)
                .surf(SNOW_BLOCK, DIRT, 3).alt(GRAVEL).under(GRAVEL).trees(0.06, FROST_SPRUCE, 1));
        l.add(new BiomeDef(n++, 0, 1, 1, "Shatterfrost Canyons", "ICE_MOUNTAINS").shape(CANYON, 82, 10, 150).p(50, 0)
                .surf(SNOW_BLOCK, PACKED_ICE, 8).under(GRAVEL).trees(0.03, SNAG_DEAD, 1));
        l.add(new BiomeDef(n++, 0, 2, 0, "Snowfir Taiga", "TAIGA_COLD").shape(ROLLING, 72, 16, 150)
                .surf(SNOW_BLOCK, DIRT, 3).under(GRAVEL).trees(0.34, FROST_SPRUCE, 5, SPIRE_PINE, 1));
        l.add(new BiomeDef(n++, 0, 2, 1, "Aurora Highlands", "ICE_MOUNTAINS").shape(RIDGED, 86, 58, 140)
                .surf(SNOW_BLOCK, PACKED_ICE, 4).under(GRAVEL).treeMaxY(150).trees(0.12, QUARTZ_CRYSTAL, 2, ICE_CRYSTAL, 1));
        l.add(new BiomeDef(n++, 0, 3, 0, "Frozen Bog", "TAIGA_COLD").shape(WETLAND, 60.5, 7, 70)
                .surf(SNOW_BLOCK, DIRT, 3).under(CLAY).iceTop().trees(0.28, SNAG_DEAD, 3, FROST_SPRUCE, 1));
        l.add(new BiomeDef(n++, 0, 3, 1, "Crystal Ice Forest", "ICE_FLATS").shape(ROLLING, 74, 20, 130)
                .surf(SNOW_BLOCK, PACKED_ICE, 3).under(GRAVEL).trees(0.30, ICE_CRYSTAL, 3, FROST_SPRUCE, 1));
        l.add(new BiomeDef(n++, 0, 4, 0, "Sleet Marsh", "TAIGA_COLD").shape(WETLAND, 59.5, 7, 60)
                .surf(COARSE_DIRT, DIRT, 3).under(CLAY).iceTop().trees(0.30, SNAG_DEAD, 2, WILLOW_GHOST, 1));
        l.add(new BiomeDef(n++, 0, 4, 1, "Floe Archipelago", "FROZEN_OCEAN").shape(ARCHIPELAGO, 47, 26, 170).p(0.02, 0)
                .surf(SNOW_BLOCK, GRAVEL, 2).shore(GRAVEL).under(GRAVEL).iceTop().trees(0.25, FROST_SPRUCE, 1));

        // ------------------------------------------------------------ COLD (temp 1)
        l.add(new BiomeDef(n++, 1, 0, 0, "Gravel Steppe", "PLAINS").shape(ROLLING, 68, 7, 160)
                .surf(COARSE_DIRT, DIRT, 3).alt(GRAVEL).under(GRAVEL).trees(0.03, SNAG_DEAD, 1)
                .decor(0.3, TALL_GRASS, 3, DEAD_BUSH, 1));
        l.add(new BiomeDef(n++, 1, 0, 1, "Slate Mesas", "MESA").shape(BUTTES, 66, 52, 90).p(0.36, 0.05)
                .surf(CLAY_GRAY, CLAY_SILVER, 3).strata(14, CLAY_GRAY, CLAY_SILVER, CLAY_BLACK, CLAY_GRAY, CLAY_SILVER, CLAY_WHITE)
                .under(GRAVEL).trees(0.03, SNAG_DEAD, 1).decor(0.1, DEAD_BUSH, 1));
        l.add(new BiomeDef(n++, 1, 1, 0, "Highland Heath", "TAIGA").shape(ROLLING, 78, 22, 120)
                .surf(GRASS, DIRT, 3).alt(COARSE_DIRT).trees(0.10, SPIRE_PINE_SMALL, 2, TWISTED_OAK, 1)
                .decor(0.5, TALL_GRASS, 4, ALLIUM, 2, FERN, 2));
        l.add(new BiomeDef(n++, 1, 1, 1, "Stonespire Crags", "EXTREME_HILLS").shape(RIDGED, 76, 40, 115).p(70, 0)
                .surf(ANDESITE, DIORITE, 4).alt(GRANITE).under(GRAVEL).treeMaxY(140).trees(0.05, SPIRE_PINE, 1));
        l.add(new BiomeDef(n++, 1, 2, 0, "Boreal Forest", "TAIGA").shape(ROLLING, 72, 14, 150)
                .surf(GRASS, DIRT, 3).alt(PODZOL).trees(0.40, SPIRE_PINE, 4, SILVER_BIRCH, 2)
                .decor(0.5, TALL_GRASS, 3, FERN, 3));
        l.add(new BiomeDef(n++, 1, 2, 1, "Redwood Colossus", "TAIGA").shape(ROLLING, 74, 26, 180)
                .surf(PODZOL, DIRT, 3).alt(GRASS).trees(0.20, REDWOOD, 1).decor(0.5, FERN, 4, MUSH_BROWN, 1, TALL_GRASS, 1));
        l.add(new BiomeDef(n++, 1, 3, 0, "Misty Moor", "SWAMPLAND").shape(WETLAND, 63, 6, 120)
                .surf(COARSE_DIRT, DIRT, 3).alt(PODZOL).under(CLAY).trees(0.10, SNAG_DEAD, 2, TWISTED_OAK, 1)
                .decor(0.5, FERN, 2, TALL_GRASS, 2, MUSH_BROWN, 1));
        l.add(new BiomeDef(n++, 1, 3, 1, "Fungal Bog", "SWAMPLAND").shape(WETLAND, 62, 9, 55)
                .surf(MYCELIUM, DIRT, 3).alt(PODZOL).under(CLAY).trees(0.30, MUSHROOM_RED, 1, MUSHROOM_BROWN, 1)
                .decor(0.5, MUSH_RED, 2, MUSH_BROWN, 2));
        l.add(new BiomeDef(n++, 1, 4, 0, "Cold Mire", "TAIGA_COLD").shape(WETLAND, 59.5, 7, 65)
                .surf(COARSE_DIRT, DIRT, 3).under(CLAY).trees(0.30, WILLOW_GHOST, 2, SNAG_DEAD, 2, SPIRE_PINE, 1)
                .decor(0.5, FERN, 3, MUSH_BROWN, 1));
        l.add(new BiomeDef(n++, 1, 4, 1, "Basalt Fjords", "EXTREME_HILLS").shape(COLUMNS, 56, 28, 14).p(0.06, 3)
                .surf(CLAY_GRAY, CLAY_BLACK, 6).under(GRAVEL));

        // ------------------------------------------------------------ TEMPERATE (temp 2)
        l.add(new BiomeDef(n++, 2, 0, 0, "Dry Meadow", "PLAINS").shape(ROLLING, 68, 8, 170)
                .surf(GRASS, DIRT, 3).alt(COARSE_DIRT).trees(0.05, TWISTED_OAK, 1)
                .decor(0.5, TALL_GRASS, 5, DEAD_BUSH, 1, DANDELION, 1));
        l.add(new BiomeDef(n++, 2, 0, 1, "Hoodoo Flats", "DESERT").shape(BUTTES, 66, 30, 40).p(0.24, 0.08)
                .surf(SAND, SANDSTONE, 3).strata(12, SANDSTONE, SANDSTONE, RED_SANDSTONE, SANDSTONE, RED_SANDSTONE, RED_SANDSTONE)
                .trees(0.05, SAGUARO, 3, SNAG_DEAD, 1).decor(0.2, DEAD_BUSH, 1));
        l.add(new BiomeDef(n++, 2, 1, 0, "Verdant Hills", "FOREST").shape(ROLLING, 71, 24, 150)
                .surf(GRASS, DIRT, 3).trees(0.36, TWISTED_OAK, 5, PARASOL_JUNGLE, 3, SPIRE_PINE, 2)
                .decor(0.7, TALL_GRASS, 7, DANDELION, 2, POPPY, 1, TULIP_RED, 1, TULIP_ORANGE, 1));
        l.add(new BiomeDef(n++, 2, 1, 1, "Spire Peaks", "EXTREME_HILLS").shape(RIDGED, 76, 72, 130).p(62, 0)
                .surf(GRASS, DIRT, 3).cap(158, SNOW_BLOCK, 3).rock(118, STONE).treeMaxY(140)
                .trees(0.24, SPIRE_PINE, 17, TWISTED_OAK, 3).decor(0.3, TALL_GRASS, 1));
        l.add(new BiomeDef(n++, 2, 2, 0, "Whispering Woods", "ROOFED_FOREST").shape(ROLLING, 72, 16, 140)
                .surf(GRASS, DIRT, 3).alt(PODZOL).trees(0.45, TWISTED_OAK, 6, WILLOW_GHOST, 1, SILVER_BIRCH, 1)
                .decor(0.6, TALL_GRASS, 3, FERN, 3, MUSH_RED, 1, MUSH_BROWN, 1));
        l.add(new BiomeDef(n++, 2, 2, 1, "Cherry Blossom Terraces", "FOREST").shape(TERRACE, 72, 24, 170).p(6, 0)
                .surf(GRASS, DIRT, 3).trees(0.28, SAKURA, 1)
                .decor(0.6, TULIP_PINK, 2, ALLIUM, 1, TALL_GRASS, 3, DAISY, 1));
        l.add(new BiomeDef(n++, 2, 3, 0, "Parasol Glades", "JUNGLE_EDGE").shape(ROLLING, 70, 14, 130)
                .surf(GRASS, DIRT, 3).trees(0.34, PARASOL_JUNGLE, 4, TWISTED_OAK, 1)
                .decor(0.6, TALL_GRASS, 4, FERN, 3, ORCHID, 1));
        l.add(new BiomeDef(n++, 2, 3, 1, "Emerald Highlands", "EXTREME_HILLS").shape(RIDGED, 80, 52, 150).p(14, 0)
                .surf(GRASS, DIRT, 3).alt(MOSSY_COBBLE).rock(120, MOSSY_COBBLE).treeMaxY(150)
                .trees(0.20, TWISTED_OAK, 3, SILVER_BIRCH, 2).decor(0.5, FERN, 2, TALL_GRASS, 3));
        l.add(new BiomeDef(n++, 2, 4, 0, "Glow Fen", "SWAMPLAND").shape(WETLAND, 60.5, 8, 75)
                .surf(GRASS, DIRT, 3).under(CLAY).speck(GLOWSTONE, 45).trees(0.42, WILLOW_GHOST, 8, TWISTED_OAK, 2)
                .decor(0.5, TALL_GRASS, 45, MUSH_BROWN, 20, MUSH_RED, 15));
        l.add(new BiomeDef(n++, 2, 4, 1, "Willow Isles", "SWAMPLAND").shape(ARCHIPELAGO, 48, 24, 140).p(0.0, 0)
                .surf(GRASS, DIRT, 3).shore(CLAY).under(CLAY).trees(0.50, WILLOW_GHOST, 1).decor(0.5, TALL_GRASS, 1));

        // ------------------------------------------------------------ WARM (temp 3)
        l.add(new BiomeDef(n++, 3, 0, 0, "Savanna Flats", "SAVANNA").shape(ROLLING, 69, 8, 180)
                .surf(GRASS, DIRT, 3).alt(COARSE_DIRT).trees(0.06, ACACIA_UMBRELLA, 3, BAOBAB, 1)
                .decor(0.6, TALL_GRASS, 6, DEAD_BUSH, 1));
        l.add(new BiomeDef(n++, 3, 0, 1, "Terrace Mesa", "MESA").shape(TERRACE, 72, 42, 200).p(7, 32)
                .surf(RED_SAND, CLAY_ORANGE, 3).strata(12, MESA).under(SAND)
                .trees(0.07, TWISTED_OAK, 65, BAOBAB, 35).decor(0.2, DEAD_BUSH, 1));
        l.add(new BiomeDef(n++, 3, 1, 0, "Sun Steppe", "SAVANNA").shape(ROLLING, 72, 11, 150)
                .surf(GRASS, DIRT, 3).alt(COARSE_DIRT).trees(0.10, ACACIA_UMBRELLA, 1)
                .decor(0.6, TALL_GRASS, 5, DANDELION, 1));
        l.add(new BiomeDef(n++, 3, 1, 1, "Red Canyonlands", "MESA").shape(CANYON, 86, 14, 140).p(52, 7)
                .surf(RED_SAND, CLAY_ORANGE, 3).strata(14, MESA).under(SAND)
                .trees(0.04, SNAG_DEAD, 1, SAGUARO, 1).decor(0.2, DEAD_BUSH, 1));
        l.add(new BiomeDef(n++, 3, 2, 0, "Golden Savanna", "SAVANNA").shape(ROLLING, 70, 14, 160)
                .surf(GRASS, DIRT, 3).trees(0.14, BAOBAB, 2, ACACIA_UMBRELLA, 3)
                .decor(0.6, TALL_GRASS, 6, DANDELION, 1));
        l.add(new BiomeDef(n++, 3, 2, 1, "Lantern Meadows", "FOREST").shape(TERRACE, 70, 18, 130).p(5, 0)
                .surf(GRASS, DIRT, 3).trees(0.26, LANTERN_TREE, 1)
                .decor(0.6, DAISY, 2, ORCHID, 1, AZURE, 2, TALL_GRASS, 3));
        l.add(new BiomeDef(n++, 3, 3, 0, "Palm Coast", "JUNGLE_EDGE").shape(ROLLING, 63, 6, 100)
                .surf(GRASS, DIRT, 3).shore(SAND).under(SAND).trees(0.28, PALM, 1)
                .decor(0.5, TALL_GRASS, 3, FERN, 1));
        l.add(new BiomeDef(n++, 3, 3, 1, "Jungle Plateau", "JUNGLE").shape(TERRACE, 74, 30, 150).p(8, 0)
                .surf(GRASS, DIRT, 3).alt(PODZOL).trees(0.42, PARASOL_JUNGLE, 4, TITAN_JUNGLE, 1)
                .decor(0.7, FERN, 4, TALL_GRASS, 4, ORCHID, 1));
        l.add(new BiomeDef(n++, 3, 4, 0, "Mangrove Delta", "SWAMPLAND").shape(WETLAND, 60, 6, 55)
                .surf(DIRT, DIRT, 3).alt(PODZOL).under(CLAY).trees(0.40, MANGROVE, 1)
                .decor(0.5, FERN, 2, TALL_GRASS, 3));
        l.add(new BiomeDef(n++, 3, 4, 1, "Coral Shallows", "OCEAN").shape(ARCHIPELAGO, 52, 18, 120).p(0.1, 0)
                .surf(SAND, SANDSTONE, 3).shore(SAND).under(SAND).speck(PRISMARINE, 12).trees(0.20, PALM, 1));

        // ------------------------------------------------------------ HOT (temp 4)
        l.add(new BiomeDef(n++, 4, 0, 0, "Dune Sea", "DESERT").shape(DUNES, 66, 12, 48).p(15, 0)
                .surf(SAND, SAND, 4).deep(SANDSTONE).under(SAND).trees(0.035, SAGUARO, 3, BAOBAB, 1)
                .decor(0.4, DEAD_BUSH, 12, CACTUS, 4));
        l.add(new BiomeDef(n++, 4, 0, 1, "Sandstone Needles", "DESERT").shape(RIDGED, 70, 24, 90).p(55, 0)
                .surf(SAND, SANDSTONE, 3).strata(14, SANDSTONE, RED_SANDSTONE, SANDSTONE, SANDSTONE, RED_SANDSTONE)
                .under(SAND).trees(0.03, SNAG_DEAD, 1).decor(0.15, DEAD_BUSH, 1));
        l.add(new BiomeDef(n++, 4, 1, 0, "Scorched Plains", "DESERT").shape(ROLLING, 68, 9, 150)
                .surf(RED_SAND, HARD_CLAY, 3).under(SAND).trees(0.05, SNAG_DEAD, 2, ACACIA_UMBRELLA, 1)
                .decor(0.3, DEAD_BUSH, 3));
        l.add(new BiomeDef(n++, 4, 1, 1, "Ash Crater Fields", "DESERT").shape(VOLCANO, 66, 62, 130).p(0.75, 0)
                .surf(CLAY_BLACK, CLAY_GRAY, 4).alt(GRAVEL).under(GRAVEL).lava(101).trees(0.02, SNAG_DEAD, 1));
        l.add(new BiomeDef(n++, 4, 2, 0, "Ember Wastes", "DESERT").shape(ROLLING, 68, 14, 100)
                .surf(RED_SAND, HARD_CLAY, 3).alt(NETHERRACK).under(SAND).trees(0.10, EMBER_TREE, 2, SNAG_DEAD, 2)
                .decor(0.3, DEAD_BUSH, 2));
        l.add(new BiomeDef(n++, 4, 2, 1, "Obsidian Peaks", "EXTREME_HILLS").shape(RIDGED, 84, 60, 120).p(20, 0)
                .surf(OBSIDIAN, CLAY_BLACK, 4).alt(CLAY_BLACK).under(GRAVEL));
        l.add(new BiomeDef(n++, 4, 3, 0, "Steam Jungle", "JUNGLE").shape(ROLLING, 70, 16, 120)
                .surf(GRASS, DIRT, 3).alt(PODZOL).trees(0.46, PARASOL_JUNGLE, 3, MANGROVE, 2, PALM, 1)
                .decor(0.7, FERN, 4, TALL_GRASS, 4, ORCHID, 1));
        l.add(new BiomeDef(n++, 4, 3, 1, "Titan Jungle", "JUNGLE").shape(ROLLING, 76, 24, 170)
                .surf(GRASS, DIRT, 3).alt(PODZOL).trees(0.26, TITAN_JUNGLE, 2, PARASOL_JUNGLE, 2)
                .decor(0.7, FERN, 5, TALL_GRASS, 3));
        l.add(new BiomeDef(n++, 4, 4, 0, "Boiling Swamp", "SWAMPLAND").shape(WETLAND, 60, 7, 55)
                .surf(DIRT, DIRT, 3).alt(SOUL_SAND).under(CLAY).speck(MAGMA, 30).trees(0.32, MANGROVE, 2, EMBER_TREE, 1)
                .decor(0.5, MUSH_RED, 2, MUSH_BROWN, 1, TALL_GRASS, 2));
        l.add(new BiomeDef(n++, 4, 4, 1, "Lava Archipelago", "OCEAN").shape(ARCHIPELAGO, 46, 36, 150).p(0.12, 0)
                .surf(CLAY_BLACK, CLAY_GRAY, 3).alt(GRAVEL).shore(GRAVEL).under(GRAVEL).speck(MAGMA, 20)
                .trees(0.12, PALM, 1, SNAG_DEAD, 2));

        for (int i = 0; i < l.size(); i++) {
            BiomeDef d = l.get(i);
            if (d.id != i || (d.t * 5 + d.h) * 2 + d.w != i)
                throw new IllegalStateException("Biome table out of order at " + i + " (" + d.name + ")");
        }
        if (l.size() != 50) throw new IllegalStateException("Expected 50 biomes, got " + l.size());
        ALL = l.toArray(new BiomeDef[0]);
    }

    /** Case-insensitive partial name search. */
    public static List<BiomeDef> find(String query) {
        String q = query.toLowerCase().trim();
        List<BiomeDef> out = new ArrayList<>();
        for (BiomeDef d : ALL) {
            if (d.name.toLowerCase().equals(q)) {
                out.clear();
                out.add(d);
                return out;
            }
            if (d.name.toLowerCase().contains(q)) out.add(d);
        }
        return out;
    }
}
