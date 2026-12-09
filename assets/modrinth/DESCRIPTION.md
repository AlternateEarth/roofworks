# Modrinth project page

What to enter on the Roofworks Modrinth project page. Keep it in step with `README.md` and
`CHANGELOG.md` when materials or supported versions change.

## Project settings

| Field | Value |
|-------|-------|
| Name | Roofworks |
| Project ID | `bWQTqQFX` (set as `MODRINTH_ID` in `.github/workflows/release-tag.yml`) |
| URL | `modrinth.com/mod/roofworks` |
| Summary | Roof tiles, shingles, thatch, metal and glass roofing: 20 materials, each as a block, stairs, slab and a true 45-degree slope. |
| Categories | Decoration (primary) |
| Environment | Client: required. Server: required. |
| License | MIT |
| Source code | https://github.com/AlternateEarth/roofworks |
| Issues | https://github.com/AlternateEarth/roofworks/issues |
| Icon | `icon.png` in this folder |
| Gallery | `gallery/`; titles and descriptions are in `README.md` |

The summary is under Modrinth's 256-character limit. The client and the server both need the mod,
because it adds blocks.

## Description

Paste everything below the line into the Description tab. It is Modrinth-flavoured Markdown.

---

**Roofworks** adds roofing to Minecraft: 20 materials, from Spanish clay tiles and fish-scale
slate to thatch and corrugated iron, each in four shapes. The star is the **slope**, a smooth
45-degree roof surface that stacks into one continuous roof and turns its own hip and valley
corners, so you no longer have to build roofs out of stairs.

## Shapes

Every material comes in four shapes, so it covers the whole roof, from the ridge to the eaves:

- **Slope**: a smooth 45-degree surface. It places like stairs and rises away from you. Place it
  against the underside or the upper half of a block to turn it upside down, for eaves and ceilings.
  Slopes stack diagonally into one seamless roof, can be waterlogged, and are stepped inside, so you
  can walk up them without jumping.
- **Corners**: slopes turn corners by themselves, just like stairs. Two slopes meeting at a right
  angle become a **hip** (outside corner) or a **valley** (inside corner), so hip roofs, pyramid
  roofs and L-shaped houses all work, with the tiles running on unbroken round the corner.
- **Stairs**: vanilla stair behaviour, with inner and outer corners.
- **Slab**: vanilla slab behaviour, including double slabs.
- **Block**: a full cube, for ridges, gable walls and chimneys.

## Materials

**Tiles and shingles**

| Material | Look | Made from |
|----------|------|-----------|
| Terracotta Roof Tiles | Spanish barrel tiles | Terracotta |
| Red Clay Roof Tiles | Flat clay tiles | Red Terracotta |
| Slate Roof Tiles | Rectangular slates | Cobbled Deepslate |
| Fish Scale Shingles | Scalloped slate | Polished Deepslate |
| Cedar Shingles | Split wood shakes | Spruce Planks |
| Asphalt Shingles | Charcoal architectural asphalt, plus red, green and blue | Gravel, then dye |
| Verdigris Diamond Shingles | Patinated copper diamonds | Oxidized Copper |

**Thatch and metal**

| Material | Look | Made from |
|----------|------|-----------|
| Thatch | Golden combed straw | Hay Bale |
| Weathered Thatch | Aged straw with moss | Thatch + Moss Block |
| Metal Roofing | Steel standing seam, plus red, green, charcoal and blue | Iron Ingot, then dye |
| Corrugated Iron | Galvanized corrugated sheet | Iron Bars |
| Rusty Corrugated Iron | Rusted corrugated sheet | Corrugated Iron + Water Bucket |
| Glass Roof Tiles | See-through antique green pressed glass, for skylights and greenhouses | Glass |

That's 80 blocks in total, all in the **Roofworks** creative tab.

## Crafting

- **Roof blocks:** 4 of the base item in a staggered pattern (`## ` over ` ##`) make 4. Or use a
  stonecutter, one for one.
- **Colours and variants:** 8 roof blocks around a dye make 8 dyed ones. Thatch takes a moss block
  and corrugated iron a water bucket instead (you get the bucket back).
- **Stairs, slabs and slopes:** from roof blocks, in the usual stair and slab patterns. Slopes are
  3 blocks in an L (`# ` over `##`), making 6. The stonecutter gives 1 stairs, 2 slabs or 2 slopes
  per roof block.

Every recipe unlocks in the recipe book once you pick up its ingredient.

## Feels like vanilla

- Each material copies the vanilla block it's made from: its sounds, hardness, blast resistance and
  the tool it needs. Tiles, slate, asphalt and metal need a pickaxe. Cedar is mined with an axe, and
  thatch with a hoe.
- Cedar burns like planks, and thatch burns like a hay bale.
- The stairs and slabs are in vanilla's `stairs` and `slabs` tags, so other mods that use those
  tags recognise them.

## Versions

| Minecraft | Loaders |
|-----------|---------|
| 1.20.1 | Fabric, Forge |
| 1.21.1 | Fabric, NeoForge |
| 1.21.11 | Fabric, NeoForge |
| 26.2 | Fabric, NeoForge |

Fabric needs [Fabric API](https://modrinth.com/mod/fabric-api). Forge and NeoForge need nothing
else.

## Good to know

- Slope corners follow the vanilla stair rules: slopes only connect to other slopes of the same half.
- Install Roofworks on both the client and the server.

Found a bug or have an idea for a material? Open an issue on
[GitHub](https://github.com/AlternateEarth/roofworks/issues).
