# TerraGen (Spigot / Paper 1.12.2)

A world generator with its own terrain and trees instead of vanilla's.

## 50 biomes (5 temperatures x 5 humidities x dry/wet)
Each has its own terrain shape (rolling, ridged, terraced, dunes, wetland, canyon, buttes, columns, volcano, archipelago), surface blocks, trees and plants.
- **Frozen:** Rime Barrens, Glacier Spires, Frost Tundra, Shatterfrost Canyons, Snowfir Taiga, Aurora Highlands, Frozen Bog, Crystal Ice Forest, Sleet Marsh, Floe Archipelago
- **Cold:** Gravel Steppe, Slate Mesas, Highland Heath, Stonespire Crags, Boreal Forest, Redwood Colossus, Misty Moor, Fungal Bog, Cold Mire, Basalt Fjords
- **Temperate:** Dry Meadow, Hoodoo Flats, Verdant Hills, Spire Peaks, Whispering Woods, Cherry Blossom Terraces, Parasol Glades, Emerald Highlands, Glow Fen, Willow Isles
- **Warm:** Savanna Flats, Terrace Mesa, Sun Steppe, Red Canyonlands, Golden Savanna, Lantern Meadows, Palm Coast, Jungle Plateau, Mangrove Delta, Coral Shallows
- **Hot:** Dune Sea, Sandstone Needles, Scorched Plains, Ash Crater Fields, Ember Wastes, Obsidian Peaks, Steam Jungle, Titan Jungle, Boiling Swamp, Lava Archipelago

Everywhere: blended biome borders, domain-warped coastlines, spaghetti caves and caverns, sparse floating islands.

## 22 custom tree species
Twisted Oak, Parasol Jungle, Acacia Umbrella, Willow, Spire Pine (+small), Frost Spruce, Baobab, Dead Snag, Ice Crystal, Quartz Crystal, Silver Birch, Sakura, Lantern Tree, Saguaro, Palm, giant Red/Brown Mushrooms, Mangrove, Redwood, Titan Jungle, Ember Tree. Leaves are non-decaying.

## Install
1. Push this folder to a GitHub repo. The Actions workflow builds `TerraGen-2.0.0.jar` (Artifacts section of the run).
2. Drop the jar in `plugins/` and restart.
3. Make a world, either:
   - In game: `/terrain create <name> [seed]`, then `/terrain tp <name>`. These worlds auto-load on restart.
   - Or in `bukkit.yml`:
     ```yaml
     worlds:
       world:
         generator: TerraGen
     ```
     then delete the old world folder. (Multiverse: `/mv create <name> normal -g TerraGen`.)

Existing chunks are never regenerated, so TerraGen needs a new world.

## Commands (permission `terragen.admin`, default op)
`/terrain create <name> [seed]`, `/terrain tp <world>`, `/terrain biome`, `/terrain biomes`, `/terrain find <biome>`, `/terrain list`

## Config
See `plugins/TerraGen/config.yml`. Set values before generating a world.
