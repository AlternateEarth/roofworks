# 3. Blocks and shapes

Each material registers four blocks (`ModBlocks`): `<material>` (full block), `<stem>_stairs`,
`<stem>_slab` and `<stem>_slope`. For example `terracotta_roof_tiles`, `terracotta_roof_tile_stairs`,
`terracotta_roof_tile_slab` and `terracotta_roof_tile_slope`. All 80 are in the **Roofworks**
creative tab (`ModItemGroups`).

| Shape | Class | Behaviour |
|-------|-------|-----------|
| Block | `ModRoofBlock` (`ModGlassBlock` for glass) | A full cube. |
| Stairs | `ModRoofStairsBlock` | Vanilla stairs, including inner and outer corners and waterlogging. |
| Slab | `ModRoofSlabBlock` | Vanilla slab: bottom, top and double. |
| Slope | `ModRoofSlopeBlock` (`ModGlassSlopeBlock` for glass) | A 45-degree roof surface (below). |

Every class also carries Forge/NeoForge's flammability hooks. On Fabric, flammability is registered
with `FlammableBlockRegistry` instead.

## Slope

### Placement

- `facing` is the direction the slope **rises towards** (its tall, flat back), the same as vanilla
  stairs: place it while looking up the roof.
- `half=top` is the upside-down slope, for eaves and ceilings. You get it by clicking the underside
  of a block or the upper half of a block's side, as with stairs.
- Slopes can be waterlogged.
- Mirroring swaps left and right corner shapes; rotation turns `facing`.

### Corners

A slope carries vanilla's stair `shape` property (`straight`, `inner_left`, `inner_right`,
`outer_left`, `outer_right`). It picks the shape from its neighbours with vanilla's stair rules
(`ModRoofSlopeBlock#cornerShape`, a copy of `StairsBlock`'s), on placement and whenever a
horizontal neighbour changes.

- **Outer** shapes are **hips**: two slopes turning round the outside of a building. The height is
  `min(x, z)`, so two sloped triangles meet on the diagonal.
- **Inner** shapes are **valleys**: two roofs meeting in an inside angle. The height is `max(x, z)`.
- A slope only connects to other slopes (of any material), and only to ones of the same half.

With corners, hip roofs, pyramid roofs and L-shaped houses can be built from slopes alone.

### Collision and outline

The collision and outline shape is an **8-step staircase** (2px per step, `SlopeShapes.boxes`),
built for every shape and rotation and cached. Players and mobs walk up a slope without jumping.
The outline is the same staircase, so it shows 8 boxes. That is most visible through glass; the
options for simplifying it are in [backlog.md](backlog.md).

### Rendering

Slopes are drawn as true slopes from code, not from their JSON models. See
[04-slope-rendering.md](04-slope-rendering.md).

## Drops

Every block drops itself (generated loot tables). Double slabs drop two. Glass Roof Tiles drop
themselves too, without Silk Touch, unlike vanilla glass. Non-slab drops need to survive explosions; slab drops use explosion decay.

## Tags

- `mineable/<tool>` (block tag) for every block: pickaxe, axe (cedar) or hoe (thatch). Glass Roof
  Tiles are in the pickaxe tag, so a pickaxe breaks them fastest, but like glass they need no tool
  to drop.
- `stairs` and `slabs` (block and item tags) for every stairs and slab, so other mods that use these
  tags recognise them.
- `wooden_stairs` and `wooden_slabs` for cedar.
