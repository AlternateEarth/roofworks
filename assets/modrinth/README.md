# Modrinth assets

Images for the [Modrinth](https://modrinth.com) project page and for sharing (Discord, etc.).
None of this ships in the mod jar.

- `DESCRIPTION.md` - what to enter on the project page: the summary, categories and other settings,
  and the full description text to paste in.
- `icon.png` - the project icon (512x512, transparent). It is the same render as the mod's own
  icon, `src/main/resources/assets/roofworks/icon.png` (256x256).
- `gallery/` - in-game screenshots, 1920x1080 WebP, taken on Minecraft 26.2 (Fabric) with the GUI
  hidden. Modrinth and Discord both display WebP.

Re-take them whenever textures or models change, so the gallery matches the current release:

```bash
python3 tools/screenshots/take.py gallery   # the gallery
python3 tools/screenshots/take.py icon      # icon.png here and the mod's own icon
```

See [tools/screenshots/README.md](../../tools/screenshots/README.md) for how it works and what it
needs.

## Gallery captions

Suggested title and description for each image when uploading to the Modrinth gallery. The
featured image is marked.

| File | Title | Description |
|------|-------|-------------|
| `30_village_overview.webp` | **Featured.** A village of roofs | Every building's roof is made from Roofworks blocks. |
| `50_farmstead_overview.webp` | Farmstead | Thatch, metal roofing and corrugated iron on a small farm. |
| `23_all_roofs.webp` | All 20 materials | One long roof with a band of every roofing material. |
| `20_all_blocks_tiles_and_shingles.webp` | Tiles and shingles | Block, stairs, slab and slope for the ten tile and shingle materials. |
| `21_all_blocks_thatch_and_metal.webp` | Thatch, metal and glass | Block, stairs, slab and slope for thatch, metal roofing, corrugated iron and glass roof tiles. |
| `22_all_blocks_combined.webp` | All 80 blocks | Every block in the mod, in one row. |
| `24_swatches_tiles_and_shingles.webp` | Tile and shingle swatches | Every tile and shingle material as full blocks, side by side. |
| `25_swatches_thatch_and_metal.webp` | Thatch, metal and glass swatches | Thatch, metal roofing, corrugated iron and glass as full blocks, side by side. |
| `26_swatches_all_materials.webp` | All materials | All 20 materials as full-block swatches. |
| `01_terracotta_roof_tiles.webp` | Terracotta Roof Tiles | Spanish barrel tiles. |
| `02_red_clay_roof_tiles.webp` | Red Clay Roof Tiles | Flat plain clay tiles. |
| `03_slate_roof_tiles.webp` | Slate Roof Tiles | Rectangular slates. |
| `04_fish_scale_shingles.webp` | Fish Scale Shingles | Scalloped slate. |
| `05_cedar_shingles.webp` | Cedar Shingles | Split cedar shakes. Flammable. |
| `06_asphalt_shingles.webp` | Asphalt Shingles | Charcoal architectural asphalt. |
| `07_red_asphalt_shingles.webp` | Red Asphalt Shingles | Dyed from asphalt shingles. |
| `08_green_asphalt_shingles.webp` | Green Asphalt Shingles | Dyed from asphalt shingles. |
| `09_blue_asphalt_shingles.webp` | Blue Asphalt Shingles | Dyed from asphalt shingles. |
| `10_verdigris_diamond_shingles.webp` | Verdigris Diamond Shingles | Patinated copper diamonds. |
| `11_thatch.webp` | Thatch | Golden combed straw. Burns like a hay bale. |
| `12_weathered_thatch.webp` | Weathered Thatch | Aged straw with moss. |
| `13_metal_roofing.webp` | Metal Roofing | Steel standing-seam panels. |
| `14_red_metal_roofing.webp` | Red Metal Roofing | Painted standing seam. |
| `15_green_metal_roofing.webp` | Green Metal Roofing | Painted standing seam. |
| `16_charcoal_metal_roofing.webp` | Charcoal Metal Roofing | Painted standing seam. |
| `17_blue_metal_roofing.webp` | Blue Metal Roofing | Painted standing seam. |
| `18_corrugated_iron.webp` | Corrugated Iron | Galvanized corrugated sheet. |
| `19_rusty_corrugated_iron.webp` | Rusty Corrugated Iron | Rusted with a water bucket. |
| `20_glass_roof_tiles.webp` | Glass Roof Tiles | See-through pressed glass, for skylights and greenhouses. |
| `31_village_street.webp` | Village street | A street-level view. |
| `32_villa.webp` | Villa | Terracotta tiles with a cross-gable wing, meeting the main roof in valleys. |
| `33_slate_cottage.webp` | Slate cottage | Slate roof with dormers. |
| `34_cedar_cabin.webp` | Cedar cabin | Cedar shingles with a slab porch roof. |
| `35_saltbox.webp` | Saltbox house | An asymmetric asphalt roof. |
| `36_saltbox_back.webp` | Saltbox, rear | The short, steep side of the saltbox. |
| `37_chapel.webp` | Chapel | Verdigris roof with a fish-scale saddleback tower. |
| `38_gazebo_and_sheds.webp` | Gazebo and sheds | A hip roof made from red clay stairs, with asphalt sheds. |
| `39_blue_house.webp` | Blue house | Blue asphalt with a front gable. |
| `40_roofscape_from_above.webp` | Roofscape | The village from above. |
| `41_village_sunset.webp` | Sunset | The village at sunset. |
| `51_thatched_cottages.webp` | Thatched cottages | Golden and weathered thatch. |
| `52_barn_and_lean_to.webp` | Barn | Red metal roofing with a corrugated iron lean-to. |
| `53_machine_and_rusty_shed.webp` | Machine shed | Steel standing seam and a rusty corrugated shed. |
| `54_modern_house_pavilion_and_shed.webp` | Modern house | Charcoal, green and blue metal roofing. |
| `55_barn_close.webp` | Close-up | Red standing seam over corrugated iron. |
| `56_farmstead_sunset.webp` | Farm at sunset | The farmstead at sunset. |
| `60_hip_roof_cottage.webp` | Hip roof | Slopes turn their own corners: a hip roof built from slopes alone. |
| `61_hip_roof_from_above.webp` | Hips from above | The four hips of a hip roof. |
| `62_valley_l_house.webp` | Valleys | An L-shaped house whose wing roof meets the main roof in valleys. |
| `63_valley_closeup.webp` | Valley close-up | The tile courses meet cleanly in the valley. |
| `64_pyramid_tower.webp` | Pyramid roof | A tower with a pyramid roof of fish-scale slate. |
| `65_metal_and_thatch_hips.webp` | Metal and thatch hips | A red metal pavilion and a thatched cottage, both hip-roofed. |
| `66_hip_closeup.webp` | Hip close-up | Tiles running round a hip. |
| `67_corner_roofs_overview.webp` | Corner roofs | Hip, valley and pyramid roofs side by side. |
