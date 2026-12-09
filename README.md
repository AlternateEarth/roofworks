# Roofworks

A Minecraft mod adding roof tiles and shingles: full blocks, slabs, stairs and 45-degree slopes in a
variety of textures, built with [Stonecraft](https://stonecraft.meza.gg) to target multiple
Minecraft versions and mod loaders from a single codebase.

**Download:** [Modrinth](https://modrinth.com/mod/bWQTqQFX)

| Minecraft | Loaders          |
|-----------|------------------|
| 1.20.1    | Fabric, Forge    |
| 1.21.1    | Fabric, NeoForge |
| 1.21.11   | Fabric, NeoForge |
| 26.2      | Fabric, NeoForge |

## Current Content

Twenty roofing materials, each in four shapes (80 blocks), all in the **Roofworks** creative tab:

| Material                   | Style                                     | Crafted from                  | Tool    |
|----------------------------|-------------------------------------------|-------------------------------|---------|
| Terracotta Roof Tiles      | Spanish barrel tiles                      | Terracotta                    | Pickaxe |
| Red Clay Roof Tiles        | Flat plain clay tiles                     | Red Terracotta                | Pickaxe |
| Slate Roof Tiles           | Rectangular slates                        | Cobbled Deepslate             | Pickaxe |
| Fish Scale Shingles        | Scalloped slate                           | Polished Deepslate            | Pickaxe |
| Cedar Shingles             | Split wood shakes (flammable)             | Spruce Planks                 | Axe     |
| Asphalt Shingles           | Charcoal architectural asphalt            | Gravel                        | Pickaxe |
| Red Asphalt Shingles       | Red architectural asphalt                 | Asphalt + Red Dye             | Pickaxe |
| Green Asphalt Shingles     | Green architectural asphalt               | Asphalt + Green Dye           | Pickaxe |
| Blue Asphalt Shingles      | Blue architectural asphalt                | Asphalt + Blue Dye            | Pickaxe |
| Verdigris Diamond Shingles | Patinated copper diamonds                 | Oxidized Copper               | Pickaxe |
| Thatch                     | Golden combed straw (very flammable)      | Hay Bale                      | Hoe     |
| Weathered Thatch           | Aged grey-brown straw (very flammable)    | Thatch + Moss Block           | Hoe     |
| Metal Roofing              | Steel standing-seam panels                | Iron Ingot                    | Pickaxe |
| Red Metal Roofing          | Red painted standing seam                 | Metal Roofing + Red Dye       | Pickaxe |
| Green Metal Roofing        | Green painted standing seam               | Metal Roofing + Green Dye     | Pickaxe |
| Charcoal Metal Roofing     | Charcoal painted standing seam            | Metal Roofing + Black Dye     | Pickaxe |
| Blue Metal Roofing         | Blue painted standing seam                | Metal Roofing + Blue Dye      | Pickaxe |
| Corrugated Iron            | Galvanized corrugated sheet               | Iron Bars                     | Pickaxe |
| Rusty Corrugated Iron      | Rusted corrugated sheet                   | Corrugated Iron + Water Bucket| Pickaxe |
| Glass Roof Tiles           | Antique green pressed-glass tiles         | Glass                         | Any     |

### Shapes

- **Block** - a full cube.
- **Stairs** - vanilla stair behaviour, including inner/outer corners.
- **Slab** - vanilla slab behaviour, including double slabs.
- **Slope** - a smooth 45-degree roof surface. Place it like stairs: it rises away from you, and
  clicking the underside or the upper half of a block's side places it upside down (for eaves and
  ceilings). Slopes stack diagonally into a continuous roof, can be waterlogged, and have a stepped
  collision shape so you can walk up them without jumping.
- **Slope corners** - slopes turn corners by themselves, like stairs: where two slopes meet at a
  right angle they become a **hip** (an outside corner, as on a hip or pyramid roof) or a **valley**
  (an inside corner, where two roofs meet on an L-shaped building). The tiles run on unbroken round
  the corner, upside-down slopes form corners too, and corners are walkable like straight slopes.

### Recipes

| Output                 | Recipe                                                        |
|------------------------|---------------------------------------------------------------|
| 4 Roof Blocks          | 4 base items, staggered like shingles: `## ` / ` ##`          |
| 1 Roof Block           | Stonecutter, from 1 base item                                 |
| 8 Variants             | 8 of the source block around 1 dye (or moss block / water bucket, see table) |
| 4 Stairs               | 6 Roof Blocks, stair pattern                                  |
| 6 Slabs                | 3 Roof Blocks in a row                                        |
| 6 Slopes               | 3 Roof Blocks: `# ` / `##`                                    |
| Stairs, Slabs, Slopes  | Stonecutter, from 1 Roof Block (1 stairs, 2 slabs, 2 slopes)  |

### Notes

Stairs and slabs are in vanilla's `stairs`/`slabs` tags (block and item); Cedar's are also in
`wooden_stairs`/`wooden_slabs`. Every block is in the matching `mineable/pickaxe`, `mineable/axe` or
`mineable/hoe` tag, and copies its hardness, sound and tool requirement from the vanilla block listed
in `RoofMaterial.java` (thatch copies the hay bale, metal roofing and corrugated iron the iron
block). Thatch catches fire as easily as a hay bale; cedar burns like planks.

Slope corners follow vanilla's stair rules: a slope only connects to other slopes, and only to ones
of the same half (right way up or upside down).

## Dependencies

- [Fabric API](https://modrinth.com/mod/fabric-api) - required on Fabric targets.

No other dependencies on any loader.

## Screenshots

See [`assets/modrinth/gallery`](assets/modrinth/gallery) for in-game screenshots of every block.
`python3 tools/screenshots/take.py gallery` re-takes them (see
[tools/screenshots](tools/screenshots/README.md)).

## Contributing

See [docs/CONTRIBUTING.md](docs/CONTRIBUTING.md) for the workflow and project layout, and
[docs/spec](docs/spec/README.md) for what the mod does and why.

## Requirements

- **JDK 21** to run the Gradle tooling, plus **JDK 17** (1.20.1 targets) and **JDK 25** (26.2
  targets) installed alongside it for their toolchains. Gradle finds them automatically; it does not
  download them.
- No local Gradle install needed - this project includes the Gradle Wrapper (`gradlew` /
  `gradlew.bat`), which downloads the exact Gradle version this project expects (9.6.1).
- **Python 3 with Pillow** (`pip install pillow`), only if you change textures, models, recipes or
  any other generated asset - see "Generated assets" below.

## Building the mod

From the project root:

```bash
# macOS / Linux
./gradlew build

# Windows
gradlew.bat build
```

This builds **every target in the matrix above** in one invocation. To build just one target:

```bash
./gradlew :1.21.11-fabric:build
```

The first run downloads Minecraft, mappings and dependencies for every target, so it can take a
while. If Maven Central answers `429 Too Many Requests` during that first download, re-run with
`--no-parallel --max-workers=2`.

## Generated assets

Textures, block/item models, blockstates, the language file, recipes, advancements, loot tables and
tags are all written by one script, from the material list in it:

```bash
python3 tools/generate_assets.py
```

Never edit those files by hand - edit the script and re-run it. CI fails if the committed files
don't match the script's output.

## Command List

```bash
./gradlew :1.21.11-fabric:build           # Build Minecraft 1.21.11 for Fabric
./gradlew :1.21.11-fabric:runClient       # Run test client for Minecraft 1.21.11 for Fabric
./gradlew :1.21.11-fabric:deployToPrism   # Deploy mod to 1.21.11-fabric Prism instance
python3 tools/generate_assets.py          # Regenerate textures, models and data
```

## License

Released under the [MIT License](LICENSE).
