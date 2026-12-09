# 2. Materials

There are 20 materials, defined twice in the same order: `RoofMaterial.java` (registration and block
properties) and `MATERIALS` in `tools/generate_assets.py` (names, crafting, textures, tags). The
generator refuses to run if the two lists disagree.

## The list

| # | Material | Look | Properties copied from | Tool | Fire | Crafted from |
|---|----------|------|------------------------|------|------|--------------|
| 1 | Terracotta Roof Tiles | Spanish barrel tiles | Terracotta | Pickaxe | – | Terracotta |
| 2 | Red Clay Roof Tiles | Flat plain clay tiles | Red Terracotta | Pickaxe | – | Red Terracotta |
| 3 | Slate Roof Tiles | Rectangular slates | Deepslate Tiles | Pickaxe | – | Cobbled Deepslate |
| 4 | Fish Scale Shingles | Scalloped slate | Deepslate Tiles | Pickaxe | – | Polished Deepslate |
| 5 | Cedar Shingles | Split wood shakes | Spruce Planks | Axe | Wood | Spruce Planks |
| 6 | Asphalt Shingles | Charcoal architectural asphalt | Gray Terracotta | Pickaxe | – | Gravel |
| 7–9 | Red / Green / Blue Asphalt Shingles | Dyed asphalt | Red / Green / Blue Terracotta | Pickaxe | – | 8 Asphalt + dye |
| 10 | Verdigris Diamond Shingles | Patinated copper diamonds | Waxed Oxidized Copper | Pickaxe | – | Oxidized Copper |
| 11 | Thatch | Golden combed straw | Hay Bale | Hoe | Hay | Hay Bale |
| 12 | Weathered Thatch | Aged straw with moss | Hay Bale | Hoe | Hay | 8 Thatch + Moss Block |
| 13 | Metal Roofing | Steel standing seam | Iron Block | Pickaxe | – | Iron Ingot |
| 14–17 | Red / Green / Charcoal / Blue Metal Roofing | Painted standing seam | Iron Block | Pickaxe | – | 8 Metal Roofing + dye |
| 18 | Corrugated Iron | Galvanized corrugated sheet | Iron Block | Pickaxe | – | Iron Bars |
| 19 | Rusty Corrugated Iron | Rusted sheet | Iron Block | Pickaxe | – | 8 Corrugated Iron + Water Bucket |
| 20 | Glass Roof Tiles | Antique green pressed glass, see-through | Glass | Any | – | Glass |

The "properties copied from" block (from `RoofMaterial.java`) supplies hardness, blast
resistance, sound, map colour and whether a tool is required. It is chosen for how the material
should feel, not for its crafting ingredient: the asphalt colours copy the matching terracotta, so
each has its own map colour, and verdigris copies the waxed copper so it never changes. The full
block uses these settings, and its stairs, slab and slope copy the full block's.

**Fire** uses vanilla's own odds (burn chance / spread chance): `WOOD` = 5/20 like planks,
`HAY` = 60/20 like a hay bale, `NONE` = does not burn. Fabric registers them with
`FlammableBlockRegistry`; Forge and NeoForge read them from the blocks' flammability hooks.

Cedar's stairs and slab are also in vanilla's `wooden_stairs` / `wooden_slabs` tags (`wooden=True`).

## Variants

Variants are crafted from another material rather than from a vanilla item (`dyed_from` in the
generator): 8 blocks of the source around one item in the middle give 8 variant blocks. The middle
item is a dye for the colours, a Moss Block for Weathered Thatch, and a Water Bucket for Rusty
Corrugated Iron. The bucket is returned empty, as in any vanilla recipe that uses one.

## Texture design

Each material has a 16×16 texture painted by a `paint_*` function in the generator (see
[06-assets-and-data.md](06-assets-and-data.md)). The shared rules:

- Rows run up-slope to down-slope. A course has a shadow row at the top (where the course above
  overlaps it) and a lit rim at the bottom.
- The texture must tile across a whole roof without a visible 16px repeat. Thatch, metal and iron
  are seamless; tile-based materials repeat by whole tiles only.
- Corrugated iron's joint line between sheets is deliberately faint.
- The glass texture is described in [05-glass.md](05-glass.md).

## Material history

- **1.0.0:** materials 1–10.
- **1.5.0:** thatch (2), metal roofing (5), corrugated iron (2) and glass roof tiles (1) added.
  These came from a research pass on real roofing materials. The textures were shown as flat
  previews and refined (thatch and iron continuity, a fainter corrugated joint, blue metal added)
  before going in game.
- Proposals not yet built (clay scale tiles, beaver-tail tiles) are in [backlog.md](backlog.md).
