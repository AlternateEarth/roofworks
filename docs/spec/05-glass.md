# 5. Glass Roof Tiles

Antique green pressed-glass roof tiles, inspired by century-old glass roof tiles: use a few as a
skylight in a clay roof, or roof a whole greenhouse. One colour only (a "dusty" variant was
considered and dropped).

## Block properties

- Copies vanilla Glass's properties: hardness, sound, no tool needed (a pickaxe is fastest).
- Drops itself without Silk Touch (see [03-blocks-and-shapes.md](03-blocks-and-shapes.md#drops)).
- Crafted from Glass with the usual roof-block recipe or a stonecutter.
- `RoofMaterial#glass()` is true only for this material. The generator's `glass=True` gives its
  models a translucent render type.

## Translucency

The glass is semi-transparent, so it must render in the translucent layer. Each loader and version
does this differently:

| Target | How |
|--------|-----|
| 26.2 (both loaders) | Read from the texture's alpha automatically. |
| Fabric before 26.2 | Registered in `RoofworksClient` with Fabric's `BlockRenderLayerMap` (two API versions). |
| Forge, NeoForge before 26.2 | `"render_type": "minecraft:translucent"` in the generated models; the slope models pass it through. |

## Linked faces: one sheet of glass

Through glass you see every face behind it, so a roof of separate wedges shows a line at every block
boundary and cloudy layers inside. Like vanilla glass, which hides its faces against other glass,
Roofworks glass hides a face **only where the glass next to it covers that face completely**:

- `SlopeGeometry.faceCorners(shape, top, turns, dir)` gives each flat face of a slope as a 4-bit
  mask of the block-side corners it touches: 15 = a full square, 3 bits = a triangle, 0 = no face.
- `ModGlassSlopeBlock` hides its face towards a neighbour when the neighbour is glass (a glass slope,
  a Glass Roof Tiles block or vanilla glass) and the neighbour's opposite face contains this face:
  a triangle against the same triangle or a full face, a full face only against a full face. Faces
  that match cover each other exactly, so no gap can open.
- `ModGlassBlock` (the full block) hides a face against our glass block, vanilla glass, and a glass
  slope's full face.
- Faces against air or any other block always show. The end of a glass roof is a closed glass wedge,
  and the underside of each slope is visible from inside.

Vanilla `isSideInvisible` (Yarn) / `skipRendering` (Mojmap) do the hiding, so it works the same on
every loader.

### How we got here

1. **First version:** a "filled" blockstate and rules that drew a slope's back, bottom and side
   faces only when needed, with a two-sided sloped face. It looked clean from inside, but open gable
   ends showed hollow wedges, and the rules kept growing.
2. **Plain slopes:** glass slopes became ordinary slopes, for simplicity. Every internal face then
   showed through as lines at each block boundary. Reviewers asked to "link" the glass.
3. **Linked (current):** the simple vanilla-glass rule above. It gives one continuous sheet without
   a new blockstate. See [decisions.md](decisions.md).

Connected-texture mods (Continuity, Fusion, Athena) were looked at and not needed: the texture has
no border for them to merge, and they wouldn't reach slopes drawn from code.

## Texture

`paint_glass_tile` in the generator, tint `(176, 220, 204)`, body alpha 110:

- two 8px tiles side by side per block, one course per block;
- a dark joint (column 0 of each tile), the only vertical line;
- a two-row headlap band at the top, where the course above overlaps;
- an embossed diamond lattice centred in each tile, mirrored about its middle (column 4), within
  two pixels of the centre, leaving clear glass at each side;
- faint noise in the clear glass.

The first texture had raised ribs: a near-white stripe down each tile's left edge, a shaded one down
its right, and a light bottom row. In game the white stripe read as lopsided, so the ribs and the
light row were removed and the lattice centred.

## Known limitations

- Vanilla glass only hides its faces against itself, so where a glass roof sits on a vanilla glass
  wall the vanilla glass still shows faint stepped lines.
- Glass stairs and slabs are ordinary stairs and slabs: they don't link to glass slopes.
- The slope outline (8 boxes) is very visible through glass. See [backlog.md](backlog.md).
