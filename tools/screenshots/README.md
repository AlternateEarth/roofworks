# Screenshots

Re-takes the Modrinth gallery and the mod icon in a real Minecraft client, so they can be kept in
step with the textures and models.

```bash
python3 tools/screenshots/take.py gallery   # every gallery image -> assets/modrinth/gallery/*.webp
python3 tools/screenshots/take.py icon      # assets/modrinth/icon.png (512) + the mod's icon.png (256)
```

Each command takes a few minutes. Review the results before committing: the scenes are built the
same way every time, but trees are placed by Minecraft's own random tree generator, so they vary
between runs.

## Requirements

- Linux with **Xvfb** (`xvfb-run`) and **Mesa** (software OpenGL). The client renders offscreen,
  so no display or GPU is needed.
- The JDKs the build needs (21, plus 25 for the 26.2 target) - see the main README.
- Python 3 with Pillow.

## How it works

`take.py` runs the **26.2 Fabric** client through `./gradlew :26.2-fabric:runClient` with the
Fabric client game-test API. For one run it copies the classes in `scenes/` into
`src/main/java/net/alternateearth/roofworks/devtest/` and registers one of them as a
`fabric-client-gametest` entrypoint in `fabric.mod.json`. That class creates a flat world, builds the
scenes with commands, moves the camera and takes each shot, then the client quits. Afterwards
`take.py` converts the shots and always restores `src/` and `fabric.mod.json`, even if the run fails.
If a run is killed hard (`kill -9`), delete the `devtest` folder and `git checkout` `fabric.mod.json`.

The scene classes are wrapped in a `fabric && >=26.2` Stonecutter condition, so while they are in
`src/` they compile for that target only.

| File | What it builds |
|------|----------------|
| `scenes/Showcase.java` | Shared helpers: walls, windows, doors, roofs (a union of 45-degree gables, so cross gables, dormers and saltboxes work), the camera. Also the per-material showcase and the village. |
| `scenes/Preview.java` | The farmstead (thatch, metal roofing, corrugated iron). |
| `scenes/Gallery.java` | Entry point for `gallery`: every scene and every shot, in file-name order. |
| `scenes/IconShot.java` | Entry point for `icon`: a cottage on a floating grass island in front of a magenta backdrop, which `take.py` makes transparent. |

## Adding or changing a shot

- **A new material** gets its showcase automatically: `Gallery` loops over every `RoofMaterial`, and
  the lineups and banded roof include it too. Add a caption for it to
  `assets/modrinth/README.md`.
- **A new view**: add a `shot(...)` call in `Gallery.runTest`. It takes the image name, the camera
  position and the point to look at, with heights given relative to the ground. Name it with a
  number prefix so it sorts into place.
- The client log of the last run is in `build/screenshots-client.log`.
