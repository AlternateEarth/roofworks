# 6. Assets and data

## One generator

`tools/generate_assets.py` writes every texture, block and item model, blockstate, language entry,
recipe, advancement (recipe unlock), loot table and tag, from the `MATERIALS` list. It owns its
output outright and wipes it on each run:

- `src/main/resources/assets/roofworks/{blockstates,models,items,textures,lang}`
- `versions/data/` (all of it)

The mod icon (`assets/roofworks/icon.png`) is an in-game render made by the screenshot tool, not by
the generator.

```bash
python3 tools/generate_assets.py          # write everything
python3 tools/generate_assets.py --check  # compare with what's committed (CI); PNGs by pixels
```

Before writing anything, it checks that `MATERIALS` matches the constants in `RoofMaterial.java`.

## Textures

Each material names a painter in `TEXTURE_PAINTERS`. A painter is a function that draws a 16×16
RGBA image with a random generator seeded by the material's ID, so output is the same on every run.
Painters share helpers (`shade`, running-bond tiles, asphalt tabs, thatch, standing seam,
corrugated sheet, glass tile). The design rules are in [02-materials.md](02-materials.md#texture-design).

## Models and blockstates

| Block | Model |
|-------|-------|
| Full block | `cube_all` |
| Stairs, slab | vanilla's stairs, inner/outer stairs, slab and slab-top parents; stairs blockstates use `uvlock` like vanilla |
| Slope | `template_slope` (straight), `template_slope_outer` (hip), `template_slope_inner` (valley), with the stairs' rotations and **no** `uvlock` |

In game the slope templates are replaced by the true slope renderer (see
[04-slope-rendering.md](04-slope-rendering.md)), but they still provide the texture, the render
type, the item model and a fallback, so keep them right:

- `template_slope` (`slope_template()`) rises towards +X (east), like vanilla's stairs model. It is a
  thin plane along the block diagonal, rotated 45° with `rescale` so it spans corner to corner,
  resting on a 16-layer, 1px staircase that gives the gable ends a triangular profile. The plane
  must sit exactly on the staircase corners: lower and they overlap (see-through slivers at the
  gable ends), higher and a gap opens. The plane's top face has `"rotation": 90`, so tile courses
  run along the ridge.
- `template_slope_outer` (hip, height `min(x, z)`) and `template_slope_inner` (valley, `max(x, z)`),
  from `slope_corner_template()`, use the frame of vanilla's `outer_stairs` / `inner_stairs`
  (facing east, `*_right`), so `slope_variants()` reuses the stairs' rotations exactly. A rotated
  element is a rectangle, so each corner face is built from 1px strips cut at the diagonal. Each
  strip's UV is the part of the texture the straight slope shows there; keep those UV formulas in
  step with the straight slope's (and with `SlopeGeometry`'s).
- All slope models set `"ambientocclusion": false`.

Glass models get `"render_type": "minecraft:translucent"` (see [05-glass.md](05-glass.md)).

Item models are written twice: `models/item/` (read before 1.21.4) and `items/` (1.21.4 and later).

## Recipes

| Output | Recipe |
|--------|--------|
| 4 roof blocks | 4 base items, staggered like shingles: `## ` over ` ##` (no vanilla recipe uses this shape) |
| 1 roof block | Stonecutter, from 1 base item |
| 8 variant blocks | 8 source blocks around 1 dye, moss block or water bucket |
| 4 stairs | 6 roof blocks, stair pattern |
| 6 slabs | 3 roof blocks in a row |
| 6 slopes | 3 roof blocks: `# ` over `##` |
| Stairs, slabs, slopes | Stonecutter, from 1 roof block: 1 stairs, 2 slabs or 2 slopes |

Each recipe unlocks in the recipe book when the player picks up its ingredient (one advancement per
recipe).

## Data format groups

Data formats changed across the supported versions, so data is written once per format group, and
`build.gradle.kts` adds the right groups to each target's resources:

| Group | Used by | What's different |
|-------|---------|------------------|
| `1.20.1` | 1.20.1 | `recipes/`, `advancements/`, `loot_tables/`, `tags/blocks`; result `{"item"}` |
| `1.21.1` | 1.21.1 | `recipe/`, `advancement/`; result `{"id"}`; ingredients `{"item": ...}` |
| `1.21.11-plus` | 1.21.11, 26.2 | ingredients as bare strings |
| `1.21.1-plus` | 1.21.1 and later | `loot_table/`, `tags/block` |
