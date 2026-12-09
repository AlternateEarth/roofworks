# 4. Slope rendering

## What players see

A slope is a real wedge: one smooth sloped face, true triangles at the gable ends, and a full back
and bottom. A hip is two sloped triangles meeting on the diagonal over a square base; a valley is
the inverse. The texture runs on unbroken from one slope to the next, round corners and onto full
blocks.

## How it works

Block model JSON can only contain boxes, so it can't describe a triangle. Slopes are therefore
drawn from code:

1. **`SlopeGeometry`** (mapping-free, in `registry/`) produces the polygons of one slope as quads:
   position, UV, face direction, cull direction and normal. It builds the straight, hip (outer)
   and valley (inner) shapes in a fixed frame that rises towards +X, then turns them for the
   blockstate. The frame and rotations are the same as vanilla's stairs (east 0°, south 90°,
   west 180°, north 270°; `x: 180` for the top half; corners shifted by ±90°), computed by
   `SlopeShapes.quarterTurns(facing, top, shape)`.
2. **`RoofworksClient`** replaces the baked model of every slope blockstate with a wrapper that
   returns those quads, textured with the sprite of the slope's own JSON model.
3. The **JSON models** (written by the generator) stay as the fallback and the texture source. They
   fake the triangles with a staircase of thin boxes and a diagonal plane. Before the true renderer
   existed, that staircase showed as a stepped, lipped edge at every gable end.

Each quad that lies on a block face is culled against the neighbour like any block face. The sloped
faces are never culled.

### UVs

The sloped face's UVs follow the JSON model's (`SLOPE_A`: `(z, 16 - x)`; `SLOPE_B` for the second
face of a corner: `(16 - x, 16 - z)`), so tile courses run along the ridge, and textures meet across
straight slopes, corners and full blocks. Flat faces use the default per-face UVs. Slope blockstates
do **not** use `uvlock`, so the tiles turn with the roof.

### Lighting

Slopes switch off ambient occlusion (`useAmbientOcclusion` returns false, and the JSON models set
`"ambientocclusion": false`). With smooth lighting on, AO drew a dark-to-light band across every
slope block, which showed as stripes on seamless textures such as metal and thatch.

## Per-version hooks

The model API changed several times, so there are three model classes and a hook per loader and
version range, each in its own flat Stonecutter branch:

| Target | Model class | Quad format | Hook |
|--------|-------------|-------------|------|
| Fabric 1.20.1 | `SlopeBakedModel` (`BakedModel`) | `int[]` vertex data | `ModelLoadingPlugin.modifyModelAfterBake`, by `ModelIdentifier` |
| Fabric 1.21.1 | `SlopeBakedModel` | `int[]` vertex data | `modifyModelAfterBake`, by `context.topLevelId()` |
| Fabric 1.21.11 | `SlopeBlockStateModel` (Yarn) | position vectors, packed UVs | `modifyBlockModelAfterBake`, by block state |
| Fabric 26.2 | `SlopeBlockStateModel` (Mojmap) | position vectors, packed UVs, `MaterialInfo` | `modifyBlockModelAfterBake` |
| Forge 1.20.1 | `SlopeBakedModel` | `int[]` | `ModelEvent.ModifyBakingResult.getModels()` |
| NeoForge 1.21.1 | `SlopeBakedModel` | `int[]` | `ModifyBakingResult.getModels()` |
| NeoForge 1.21.11, 26.2 | `SlopeBlockStateModel` | vectors | `ModifyBakingResult.getBakingResult().blockStateModels()` |

On Forge and NeoForge the hook is registered on the client only (`Roofworks` constructor, by
`Dist`). The models pass the JSON model's render type through (`getRenderTypes` /
`getRenderType`), which glass needs (see [05-glass.md](05-glass.md)).

Before 1.21.11, the wrapper builds and caches the quads per state on first use. From 1.21.11 the
state is known when the model is baked, so the quads are built once up front.

## Verification

Checked in game, from several angles: 26.2 Fabric,
1.21.11 NeoForge, 1.21.1 NeoForge. Fabric 1.20.1, 1.21.1 and 1.21.11 and Forge 1.20.1 build and
launch, but haven't been looked at in game.
