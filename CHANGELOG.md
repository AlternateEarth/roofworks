# Changelog

All notable changes to this project are documented here. Each release's section is published as
its Modrinth changelog, so keep the `## [x.y.z]` headings exact.

## [1.5.0]

### Added
- Slope corners: slopes now turn corners by themselves, like stairs. Two slopes meeting at a right
  angle form a hip (outside corner) or a valley (inside corner), so hip roofs, pyramid roofs and
  L-shaped roofs can be built from slopes alone. The texture runs on unbroken round the corner,
  upside-down slopes form corners too, and corners can be walked up like straight slopes.
- Thatch and Weathered Thatch: combed straw roofing. Breaks quickly, is mined fastest with a hoe and
  burns as readily as a hay bale.
- Standing-seam Metal Roofing in steel, plus Red, Green, Charcoal and Blue painted variants.
- Corrugated Iron and Rusty Corrugated Iron.
- Glass Roof Tiles: antique green pressed-glass tiles, see-through. Use a few as a skylight in a
  clay roof, or roof a whole greenhouse. Glass slopes and blocks join each other and vanilla glass
  seamlessly, so a glass roof reads as one sheet.
- Each new material comes as a full block, stairs, slab and slope, like the existing ones
  (40 new blocks, 80 in total).

### Changed
- Slopes are now drawn as true slopes: their gable ends are clean triangles and hips meet in a
  straight line. Before, the slope models had a thin lip and a stepped, serrated edge at every
  gable end.
- The mod is now called **Roofworks** (previously Roof Shingles). Its mod ID is now `roofworks`, so
  block IDs are `roofworks:...`.
- Slopes no longer use smooth-lighting ambient occlusion, which drew a dark-to-light band across
  every slope block. Roofs now read as one continuous surface.

## [1.0.0]

### Added
- Ten roofing materials: Terracotta Roof Tiles, Red Clay Roof Tiles, Slate Roof Tiles, Fish Scale
  Shingles, Cedar Shingles, Asphalt Shingles (charcoal, red, green and blue) and Verdigris Diamond
  Shingles.
- Each material as a full block, stairs, slab and a 45-degree slope (40 blocks), in a new
  "Roofworks" creative tab.
- Slopes place like stairs (upside-down for eaves), can be waterlogged and have a walkable stepped
  collision shape.
- Crafting and stonecutter recipes, recipe-book unlocks, loot tables and vanilla tags.
- Support for Minecraft 1.20.1 (Fabric, Forge), 1.21.1, 1.21.11 and 26.2 (Fabric, NeoForge).
