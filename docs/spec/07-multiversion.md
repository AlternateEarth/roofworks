# 7. Multi-version, multi-loader

One source tree builds 8 jars. The build setup mirrors
[Emerald Isle Flora](https://github.com/AlternateEarth/emerald-isle-flora), so what you learn there
applies here.

## Toolchain

- [Stonecraft](https://stonecraft.meza.gg) wires [Stonecutter](https://stonecutter.kikugie.dev/)
  (multi-version) and Architectury Loom (multi-loader).
- `settings.gradle.kts` lists the targets; the source is written in its **1.20.1 Fabric** form
  (`vcsVersion`).
- Per-version dependency versions live in `versions/dependencies/<mc>.properties` (Fabric loader
  and API, Yarn, Forge/NeoForge, and the NeoForge Yarn patch). The mod version is `mod.version` in
  `gradle.properties`.
- JDK 21 runs Gradle; the 1.20.1 targets compile with JDK 17 and 26.2 with JDK 25.

## Stonecutter branches

Code that differs between targets sits in comment branches. The branch that is active for the source
form (1.20.1 Fabric) is plain Java; every other branch is wrapped in a real `/* */` comment:

```java
/*? if <26.2 {*/
import net.minecraft.block.Block;
/*?} else {*/
/*import net.minecraft.world.level.block.Block;*/
/*?}*/
```

At build time Stonecutter writes a copy of the source for each target, under
`versions/<target>/build/`, with that target's branches switched on and the rest commented out.
Conditions test the Minecraft version (`<1.21.11`, `>=26.2`, combined with `&&`) and/or the loader
(`fabric`, `forge`, `neoforge`, `forgeLike`).

Rules (all learnt the hard way, here or in Emerald Isle Flora):

1. **Version comparisons are numeric per component**, so `26.2 >= 1.21.11` is true. Bound ranges
   explicitly (`>=1.21.11 && <26.2`) when a newer version should not inherit an older branch.
2. **Never nest a marker inside a branch that is disabled in the source form**, for example a
   version check inside a `forge` branch. Java comments can't nest, so it corrupts the file. Use flat
   sibling branches instead (`neoforge && <1.21.11`, `neoforge && >=1.21.11`); see
   `RoofworksClient` and `ModBlocks`. Nesting inside the *active* branch is fine.
3. **No `/** */` comments inside a branch that gets commented out**; use `//`.
4. **Close a disabled branch** with `*/` at the end of its last code line, then `/*?}*/` on its own
   line.
5. **Don't put a `//` comment straight after a `{*/` marker**, before the branch's own `/*` opens.

## Mappings

Every target up to 1.21.11 uses **Yarn** names (`net.minecraft.block.SlabBlock`,
`AbstractBlock.Settings`, `isSideInvisible`, `getOutlineShape`). 26.2 ships unobfuscated and uses
**Mojang's** names (`net.minecraft.world.level.block.SlabBlock`, `BlockBehaviour.Properties`,
`skipRendering`, `getShape`), often with different method names too. Most classes therefore have a
`<26.2` / `else` split. Check names against the real jar (`javap -classpath <jar> -p <Class>`);
never guess.

Code that doesn't touch Minecraft types (`SlopeShapes`, `SlopeGeometry`) is mapping-free and shared
by every target.

## API changes this code handles

| Change | Where |
|--------|-------|
| 1.21.2+: block and item settings need their registry key before construction (`.registryKey(...)`); block items need `.useBlockPrefixedTranslationKey()` (26.2: `useBlockDescriptionPrefix()`) | `ModBlocks` |
| 1.21.2+: `getStateForNeighborUpdate` gained a `ScheduledTickView` parameter (26.2: `updateShape`) | `ModRoofSlopeBlock` |
| 1.21.4+: item model definitions under `items/` | generator |
| 1.21.11: block models became `BlockStateModel` with parts; quads use vectors and packed UVs | `SlopeBlockStateModel` |
| 26.2: quads carry `MaterialInfo`; render layer read from the texture | `SlopeBlockStateModel`, `RoofworksClient` |
| Fabric render-layer API moved between 1.21.1 and 1.21.11 | `RoofworksClient` |
| Data format paths and recipe JSON shapes | generator (format groups) |

The full per-loader model hooks are tabled in [04-slope-rendering.md](04-slope-rendering.md).

## Known toolchain issues

- `./gradlew :1.20.1-forge:runClient` fails at Forge's own bootstrap, before this mod's code runs.
  `build` works. See `versions/dependencies/1.20.1.properties`.
- NeoForge 26.2 is a beta line.
- If Maven Central rate-limits the first download, use `--no-parallel --max-workers=2`.
