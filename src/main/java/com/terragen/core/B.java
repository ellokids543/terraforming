package com.terragen.core;

/**
 * Every block TerraGen can place, as a (1.12 material name, data value) pair.
 * The Bukkit side turns these into real Materials once at startup; an unknown name
 * falls back to stone there instead of crashing. Plants must stay at the end of the list.
 */
public enum B {
    AIR("AIR", 0),
    STONE("STONE", 0), GRANITE("STONE", 1), DIORITE("STONE", 3), ANDESITE("STONE", 5),
    COBBLE("COBBLESTONE", 0), MOSSY_COBBLE("MOSSY_COBBLESTONE", 0), BEDROCK("BEDROCK", 0),
    DIRT("DIRT", 0), COARSE_DIRT("DIRT", 1), PODZOL("DIRT", 2), GRASS("GRASS", 0), MYCELIUM("MYCEL", 0),
    SAND("SAND", 0), RED_SAND("SAND", 1), SANDSTONE("SANDSTONE", 0), RED_SANDSTONE("RED_SANDSTONE", 0),
    GRAVEL("GRAVEL", 0), CLAY("CLAY", 0), HARD_CLAY("HARD_CLAY", 0),
    SNOW_BLOCK("SNOW_BLOCK", 0), ICE("ICE", 0), PACKED_ICE("PACKED_ICE", 0),
    OBSIDIAN("OBSIDIAN", 0), NETHERRACK("NETHERRACK", 0), SOUL_SAND("SOUL_SAND", 0), MAGMA("MAGMA", 0),
    GLOWSTONE("GLOWSTONE", 0), SEA_LANTERN("SEA_LANTERN", 0), PRISMARINE("PRISMARINE", 0),
    QUARTZ("QUARTZ_BLOCK", 0), BONE("BONE_BLOCK", 0), COAL_BLOCK("COAL_BLOCK", 0), GLASS("GLASS", 0),
    NETHER_WART("NETHER_WART_BLOCK", 0),
    WATER("STATIONARY_WATER", 0), LAVA("STATIONARY_LAVA", 0),
    CLAY_WHITE("STAINED_CLAY", 0), CLAY_ORANGE("STAINED_CLAY", 1), CLAY_YELLOW("STAINED_CLAY", 4),
    CLAY_PINK("STAINED_CLAY", 6), CLAY_GRAY("STAINED_CLAY", 7), CLAY_SILVER("STAINED_CLAY", 8),
    CLAY_BROWN("STAINED_CLAY", 12), CLAY_RED("STAINED_CLAY", 14), CLAY_BLACK("STAINED_CLAY", 15),
    WOOL_PINK("WOOL", 6),
    MUSH_STEM("HUGE_MUSHROOM_1", 15), CAP_RED("HUGE_MUSHROOM_2", 14), CAP_BROWN("HUGE_MUSHROOM_1", 14),
    CACTUS("CACTUS", 0),
    LOG_OAK("LOG", 0), LOG_SPRUCE("LOG", 1), LOG_BIRCH("LOG", 2), LOG_JUNGLE("LOG", 3),
    LOG_ACACIA("LOG_2", 0), LOG_DARK_OAK("LOG_2", 1),
    // +4 = player-placed flag so leaves never decay
    LEAF_OAK("LEAVES", 4), LEAF_SPRUCE("LEAVES", 5), LEAF_BIRCH("LEAVES", 6), LEAF_JUNGLE("LEAVES", 7),
    LEAF_ACACIA("LEAVES_2", 4), LEAF_DARK_OAK("LEAVES_2", 5),
    // ---- plants: keep last (isPlant uses the ordinal)
    TALL_GRASS("LONG_GRASS", 1), FERN("LONG_GRASS", 2), DANDELION("YELLOW_FLOWER", 0),
    POPPY("RED_ROSE", 0), ORCHID("RED_ROSE", 1), ALLIUM("RED_ROSE", 2), AZURE("RED_ROSE", 3),
    TULIP_RED("RED_ROSE", 4), TULIP_ORANGE("RED_ROSE", 5), TULIP_WHITE("RED_ROSE", 6),
    TULIP_PINK("RED_ROSE", 7), DAISY("RED_ROSE", 8),
    MUSH_BROWN("BROWN_MUSHROOM", 0), MUSH_RED("RED_MUSHROOM", 0),
    DEAD_BUSH("DEAD_BUSH", 0), SNOW_LAYER("SNOW", 0);

    /** What a plant needs underneath it. */
    public enum Need { SOIL, SAND, DRY, ANY }

    private final String mat;
    private final int data;

    B(String mat, int data) {
        this.mat = mat;
        this.data = data;
    }

    public String mat() {
        return mat;
    }

    public int data() {
        return data;
    }

    public boolean isLog() {
        return name().startsWith("LOG_");
    }

    /** Blocks whose data value encodes an up/east-west/north-south axis. */
    public boolean hasAxis() {
        return isLog() || this == BONE;
    }

    public boolean isPlant() {
        return ordinal() >= TALL_GRASS.ordinal();
    }

    public Need need() {
        switch (this) {
            case DEAD_BUSH: return Need.DRY;
            case SNOW_LAYER: return Need.ANY;
            case CACTUS: return Need.SAND;
            default: return Need.SOIL;
        }
    }
}
