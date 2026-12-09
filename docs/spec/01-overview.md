# 1. Overview

## Purpose

Roofworks adds roofing to Minecraft. Each roofing material comes as a full block, stairs, slab and
a **slope**: a true 45-degree roof surface. Slopes stack into one continuous roof and turn their own
hip and valley corners, so roofs no longer have to be built from stairs.

## Scope

- **In:** roofing materials (tiles, shingles, thatch, metal, glass) in four shapes; crafting and
  stonecutter recipes; vanilla-like behaviour (sounds, hardness, tools, fire, tags, drops); support
  for 8 Minecraft version × loader targets from one codebase.
- **Out (so far):** gutters, ridge caps, chimneys, decorative trims, new mechanics, world
  generation, dependencies on other mods. See [backlog.md](backlog.md) for proposals.

## Supported targets

| Minecraft | Loaders | Mappings |
|-----------|---------|----------|
| 1.20.1 | Fabric, Forge | Yarn |
| 1.21.1 | Fabric, NeoForge | Yarn |
| 1.21.11 | Fabric, NeoForge | Yarn |
| 26.2 | Fabric, NeoForge (beta) | Mojmap (the game ships unobfuscated) |

Fabric targets need Fabric API. There are no other dependencies. The mod adds blocks, so it is
needed on both client and server.

## Identity

| | |
|-|-|
| Name | Roofworks (renamed from "Roof Shingles" in 1.5.0) |
| Mod ID | `roofworks` |
| Java package | `net.alternateearth.roofworks` |
| Modrinth | project `bWQTqQFX`, `modrinth.com/mod/roofworks` |
| GitHub | `AlternateEarth/roofworks` |
| Licence | MIT |

## Design principles

1. **Feel like vanilla.** Each material copies a vanilla block's hardness, sound, tool and map
   colour. Stairs and slabs behave exactly like vanilla's, and slopes place and connect like stairs.
2. **One source, many versions.** No per-version copies of code. Differences live in Stonecutter
   branches (see [07-multiversion.md](07-multiversion.md)).
3. **Data from one list.** Blocks, items, recipes, loot, tags, models and textures all follow from
   the material list. Adding a material needs no per-block code (see
   [06-assets-and-data.md](06-assets-and-data.md)).
4. **Seamless roofs.** Textures must tile without visible repeats or seams across a whole roof,
   because players see them across many blocks.
5. **Keep the first release simple.** When a feature grows complicated (the first glass slope
   rules, for example), prefer the simpler, predictable version and note the rest in the backlog.
