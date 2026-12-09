# Decision log

Choices that shaped the mod, newest first. Each records what was chosen, what else was considered,
and why. Add an entry when you choose between alternatives.

### Glass texture: symmetric tiles (1.5.0)
- **Chose:** no ribs, no light bottom row, the diamond lattice centred in each tile with a clear
  margin each side.
- **Considered:** twin ribs in the same tone; softer one-sided lighting; joint only with diamonds
  across the whole tile.
- **Why:** the old near-white left rib looked lopsided in game and competed with the lattice. The
  joint alone frames each tile, and the clear margin does the ribs' job.

### Slope outline: unchanged for now (1.5.0)
- **Kept:** the 8-step staircase outline, the same as collision.
- **Options recorded:** stair-shaped (2-step) outline, 4-step, full cube, or a custom-drawn diagonal
  outline. See [backlog.md](backlog.md).

### Glass slopes: link faces like vanilla glass (1.5.0)
- **Chose:** hide a glass face only where neighbouring glass covers it completely, compared by face
  corner masks (`SlopeGeometry.faceCorners`).
- **Considered:** connected-texture mod support (Continuity, Fusion, Athena); our own connected
  textures; leaving glass slopes plain.
- **Why:** the lines players saw came from internal faces, not the texture, which already tiles
  without borders. The vanilla rule needs no new blockstate and can't open gaps.

### Glass slopes: drop the "filled" rules (1.5.0)
- **Chose:** remove the `filled` blockstate, the needs-based face rules and the two-sided sloped
  face.
- **Why:** they produced hollow-looking wedges at open gable ends and grew complicated. Keep the
  first release simple.

### Glass Roof Tiles: one colour, a real material (1.5.0)
- **Chose:** antique green only, as a full material with all four shapes.
- **Considered:** a second, dusty variant.
- **Why:** inspired by century-old pressed-glass roof tiles. One good colour was enough for the
  first release.

### True slope renderer (1.5.0)
- **Chose:** draw slopes from code (`SlopeGeometry`) on every target.
- **Considered:** keeping the JSON staircase models.
- **Why:** model JSON can only hold boxes. The staircase showed as a lipped, stepped edge at every
  gable end, which looked poor next to another mod's smooth slope. The JSON models remain as the
  texture source and fallback.

### Slope corners use vanilla's stair rules (1.5.0)
- **Chose:** the stairs' `shape` property and neighbour rules (a copy of `StairsBlock`'s), and the
  stairs' blockstate rotations.
- **Why:** players already know how stairs turn corners, and reusing the rotations kept the models
  and collision consistent. The serrated hip line of the JSON models was accepted, then replaced by
  the true renderer.

### No ambient occlusion on slopes (1.5.0)
- **Why:** smooth lighting drew a dark-to-light band across every slope block, striping seamless
  roofs.

### Rename to Roofworks (1.5.0)
- **Chose:** "Roofworks", mod ID `roofworks`, from a shortlist, after searching for existing mods
  with the name.
- **Why:** "Roof Shingles" undersold a mod with tiles, thatch, metal and glass. The mod ID changed
  with it, so block IDs changed from the earlier name.

### New materials: thatch, metal, corrugated iron (1.5.0)
- **Why:** a research pass on current and historical roofing found these the most common gaps. Each
  texture was previewed flat and iterated (continuity of thatch and iron, a fainter corrugated
  joint, a blue metal) before being implemented.

### Feel like vanilla (1.0.0)
- Each material copies a vanilla block's properties; stairs and slabs are vanilla's; recipes unlock
  in the recipe book; stairs and slabs are in the vanilla tags. Behaviour was checked in game:
  particles, walking and breaking sounds, blast resistance and drops.

### One source tree for all targets (1.0.0)
- **Chose:** Stonecraft/Stonecutter, mirroring Emerald Isle Flora.
- **Why:** one codebase for 8 targets, and shared knowledge between the two projects.
