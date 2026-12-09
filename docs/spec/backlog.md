# Backlog

Known limitations, open questions and proposals that aren't built. Nothing here is promised.

## Before or around the 1.5.0 release

- **In-game checks on more targets.** True slopes, corners and glass have only been looked at on
  some targets (see [04-slope-rendering.md](04-slope-rendering.md#verification) and
  [05-glass.md](05-glass.md)). Fabric 1.20.1, 1.21.1 and 1.21.11 and Forge 1.20.1 have only been
  built and launched.
- **Tag `v1.5.0`** once merged to `main`; switch `DO_PUBLISH` on when ready to publish.
- **Rename the GitHub repository** to `roofworks`, then update the links in `README.md`,
  `assets/modrinth/DESCRIPTION.md`, `fabric.mod.json`, `mods.toml` and `neoforge.mods.toml`, which
  point at `AlternateEarth/roofworks`.
- **`mod.description`** in `gradle.properties` doesn't mention glass yet.

## Slope outline

The outline is the 8-step collision staircase, which shows 8 boxes, clearly visible through glass.
Options:

1. Leave it.
2. Stair-shaped outline (2 steps, like vanilla stairs, corners included); collision stays 8 steps.
   Small and familiar. Recommended for a first fix.
3. 4-step outline: fewer lines, closer to the true slope.
4. Full-cube outline: cleanest, but clicking the empty space above a slope selects it.
5. Draw a true diagonal outline ourselves: the best look, but each loader and version has a
   different render event, so it's the most work.

Any of them could apply to all slopes or to glass only.

## Glass

- Vanilla glass walls under a glass roof show faint stepped lines (vanilla glass only hides faces
  against itself).
- From inside, the underside of each glass slope is visible as steps.
- Glass stairs and slabs don't link to glass slopes.

## Material proposals (not started)

- **Clay scale tiles** and **beaver-tail tiles**: textures were proposed (six beaver-tail options),
  awaiting a choice.
- A research collage of real roof types the mod doesn't cover yet was made; none of them is planned yet.

## Ideas

- Optional connected-texture resource support (Continuity, Fusion, Athena) for full blocks, if a
  future texture gains a border.
