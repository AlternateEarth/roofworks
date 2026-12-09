# Contributing to Roofworks

Thanks for helping. This guide covers the workflow and where things live; the
[spec](spec/README.md) covers what the mod does and why. Read
[spec/07-multiversion.md](spec/07-multiversion.md) before your first code change: one source tree
builds 8 targets, and a change that compiles on one can break another.

## Setting up

- **JDK 21** to run Gradle, plus **JDK 17** (1.20.1 targets) and **JDK 25** (26.2 targets)
  installed alongside it. Gradle finds them; it does not download them.
- **Python 3 with Pillow** (`pip install pillow`) for the asset generator.
- Optional, for in-game screenshots: Linux with Xvfb and Mesa (see
  [tools/screenshots](../tools/screenshots/README.md)).
- No Gradle install: use the wrapper (`./gradlew`, `gradlew.bat`).

The first build downloads Minecraft, mappings and dependencies for all 8 targets and takes a while.
If Maven Central answers `429 Too Many Requests`, re-run with `--no-parallel --max-workers=2`.

## Project layout

```
src/main/java/net/alternateearth/roofworks/
  Roofworks.java               Entrypoint for every loader (Fabric onInitialize; Forge/NeoForge
                               constructors that register blocks and, on the client, the model hook).
  client/RoofworksClient       Client setup: swaps each slope's model for the true-slope one;
                               registers glass as translucent on Fabric before 26.2.
  client/SlopeBakedModel       The true-slope model before 1.21.11.
  client/SlopeBlockStateModel  The true-slope model from 1.21.11.
  registry/RoofMaterial        The list of materials. One constant = four blocks.
  registry/ModBlocks           Creates and registers the four blocks per material.
  registry/ModItemGroups       The "Roofworks" creative tab.
  registry/ModRoof*Block       Block, Slab, Stairs and Slope classes.
  registry/ModGlass*Block      The glass full block and glass slope (face linking).
  registry/SlopeShapes         Collision staircase and blockstate rotation for slopes.
  registry/SlopeGeometry       True slope polygons, UVs and face-corner masks for the renderer.
src/main/resources/            fabric.mod.json, mods.toml, neoforge.mods.toml, and the generated
                               assets/ tree.
tools/generate_assets.py       Writes every texture, model, blockstate, lang entry, recipe,
                               advancement, loot table and tag.
tools/screenshots/             Re-takes the Modrinth gallery and the icon in game.
versions/data/<group>/         Generated data, one folder per data-format group.
versions/dependencies/         Dependency versions per Minecraft version.
assets/modrinth/               Modrinth page text, icon, gallery and captions (not in the jar).
docs/                          This guide and the spec.
```

## The golden rules

1. **Edit `src/`, never `versions/<target>/`.** The source is written once, in its 1.20.1 Fabric
   form, with every other version and loader in Stonecutter comment branches. The rules for those
   branches are in [spec/07-multiversion.md](spec/07-multiversion.md).
2. **Never edit generated files.** Textures, models, blockstates, lang, recipes, advancements, loot
   tables and tags come from `tools/generate_assets.py`. Edit the script and re-run it; CI fails
   on any difference. See [spec/06-assets-and-data.md](spec/06-assets-and-data.md).
3. **`RoofMaterial.java` and the generator's `MATERIALS` list must match**, in the same order. The
   generator stops with an error if they don't.
4. **Build the whole matrix** before you push.

## Making a change

1. Work on a branch; open a pull request into `main` using the
   [template](../.github/pull_request_template.md).
2. Make the change in `src/` (and the generator, if assets or data change).
3. Run the checks below.
4. Update the docs in the same pull request:
   - the [spec](spec/README.md) page for the area you changed, and the
     [decision log](spec/decisions.md) if you chose between alternatives;
   - this guide, if the layout, setup or workflow changed;
   - `CHANGELOG.md` for anything a player would notice, under the upcoming version;
   - `README.md` and `assets/modrinth/DESCRIPTION.md` if content, recipes or versions change.
5. If textures or models changed, re-take the gallery (below) so the Modrinth page matches.

## Checks before you push

```bash
python3 tools/generate_assets.py          # regenerate, if you touched the generator
python3 tools/generate_assets.py --check  # what CI runs: fails if committed files differ
./gradlew build                           # all 8 targets
./gradlew :1.21.11-fabric:build           # one target, much faster while you work
```

There is no automated test suite. For anything that touches registration, blocks, models, textures
or rendering, also look at it in game. Model and texture mistakes only show up there:

- **Installed instance (most reliable):** `./gradlew :<target>:deployToPrism` copies the jar into a
  matching Prism Launcher instance.
- **Dev client:** `./gradlew :<target>:runClient`. Loom's dev launch is broken on some targets for
  reasons unrelated to this mod (1.20.1 Forge fails at Forge's own bootstrap; see
  `versions/dependencies/1.20.1.properties`).
- **Headless, scripted (26.2 Fabric):** the screenshot tool's client game test builds a scene and
  takes screenshots without a display. Copy its approach for one-off checks. Put temporary test
  classes in `src/main/java/net/alternateearth/roofworks/devtest/`, never commit them, and restore
  `fabric.mod.json` afterwards.

Say in the pull request which targets you checked in game.

## Adding a roofing material

1. Add a constant to `RoofMaterial.java`: block ID, singular stem, the vanilla block whose
   properties to copy (hardness, sound, tool requirement, map colour) and its `Fire` odds (`NONE`,
   `WOOD` like planks, `HAY` like a hay bale).
2. Add the matching `Material(...)` to `MATERIALS` in `tools/generate_assets.py`, **in the same
   position**: display names, the base crafting item (or `dyed_from` for a variant crafted from
   another material), the mining tool (`tool=`, default pickaxe), `wooden=True` for vanilla's wooden
   stairs and slab tags, `glass=True` for a see-through material, and a texture painter name.
3. Write a `paint_*` function and register it in `TEXTURE_PAINTERS`. Follow the texture rules in
   [spec/02-materials.md](spec/02-materials.md#texture-design). Check a large tiled preview before
   going in game: a roof shows the same texture on every block, and a feature that looks fine on
   one block can stripe a whole roof.
4. Run `python3 tools/generate_assets.py` and build the whole matrix.

The blocks, items, creative-tab entries, recipes, loot tables, tags and translations all follow
from those two lists; there is no per-block code to write. Then add the material to `README.md`,
`assets/modrinth/DESCRIPTION.md`, `CHANGELOG.md` and [spec/02-materials.md](spec/02-materials.md),
add a gallery caption to `assets/modrinth/README.md`, and re-take the gallery.

## Screenshots and the Modrinth page

```bash
python3 tools/screenshots/take.py gallery   # assets/modrinth/gallery/*.webp
python3 tools/screenshots/take.py icon      # the Modrinth icon and the mod's icon.png
```

Each takes a few minutes and runs a real 26.2 Fabric client offscreen. While it runs it adds
temporary files to `src/` and edits `fabric.mod.json`. It removes them itself, so don't commit
during a run. See [tools/screenshots/README.md](../tools/screenshots/README.md).

## Releasing

1. Set `mod.version` in `gradle.properties`.
2. Make sure `CHANGELOG.md` has a `## [x.y.z]` section for it. That section is published as the
   Modrinth changelog, so write it for players.
3. Merge to `main`, then push a tag `vx.y.z`. The release workflow checks that the tag, the version
   and the changelog agree, builds every target, publishes to Modrinth, and creates a GitHub release
   with the jars.
4. Publishing is off until `DO_PUBLISH` in `.github/workflows/release-tag.yml` is `"true"`. The
   maintainer controls that switch; leave it alone in pull requests.

Builds of `main` upload the jars as a workflow artifact (Actions, "build-push-main").

## Licence

By contributing you agree that your contribution is released under the project's
[MIT License](../LICENSE).
