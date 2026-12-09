# 8. Tooling and release

## Screenshots and icon

`tools/screenshots/take.py gallery|icon` builds scenes in a headless 26.2 Fabric client and takes
the Modrinth gallery (54 WebP images, 1920×1080) or the icon. It uses Fabric's client game-test API
under Xvfb with software OpenGL. Scenes are Java classes in `tools/screenshots/scenes/`:

| Scene | Content |
|-------|---------|
| `Showcase.java` | Shared helpers (walls, windows, gable roofs, hip roofs, corner updates, camera), the per-material showcase, the village |
| `Preview.java` | The farmstead (thatch, metal, corrugated iron) |
| `Gallery.java` | Every gallery shot: materials, lineups, swatches, the banded all-material roof, corner roofs |
| `IconShot.java` | The icon: a cottage on a floating island, against a magenta backdrop that is keyed out |

Details: [tools/screenshots/README.md](../../tools/screenshots/README.md). Re-take the gallery
whenever textures or models change.

## Modrinth page

`assets/modrinth/` holds everything for the Modrinth project page (none of it ships in the jar):

- `DESCRIPTION.md`: the project settings (summary, categories, links) and the description text;
- `README.md`: a title and caption for every gallery image, with the featured image marked;
- `icon.png` (512×512) and `gallery/`.

Project ID `bWQTqQFX`.

## Continuous integration

| Workflow | Runs on | Does |
|----------|---------|------|
| `build-pull-request-main.yml` | pull requests to `main` | Generator check, full matrix build |
| `build-push-main.yml` | pushes to `main` | The same, plus uploads the jars as an artifact and submits the dependency graph |
| `release-tag.yml` | tags `v*` | Checks the tag matches `mod.version` and that `CHANGELOG.md` has a section for it, builds, publishes to Modrinth, creates a GitHub release with the jars |

The shared steps are in `.github/actions/build-mod`. Changes to Markdown alone don't trigger
builds.

## Releasing

1. `mod.version` in `gradle.properties` (now `1.5.0`).
2. A `## [x.y.z]` section in `CHANGELOG.md`, written for players: it is published as the Modrinth
   changelog for every target.
3. Merge to `main`, tag `vx.y.z`, push the tag.
4. Publishing to Modrinth only happens with `DO_PUBLISH: "true"` in `release-tag.yml`; it is
   `"false"` until the maintainer switches it on. The tokens are organisation secrets
   (`PUBLISH_MODRINTH_TOKEN`, `PUBLISH_GITHUB_TOKEN`).
