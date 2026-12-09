#!/usr/bin/env python3
"""Re-takes the Modrinth gallery screenshots or the mod icon, in game.

    python3 tools/screenshots/take.py gallery   # -> assets/modrinth/gallery/*.webp
    python3 tools/screenshots/take.py icon      # -> assets/modrinth/icon.png + the mod's icon.png

Runs the 26.2 Fabric client headless (under Xvfb, software OpenGL) with the Fabric client
game-test API. For the length of one run it:
  1. copies the scene classes in tools/screenshots/scenes/ into src/ (package `devtest`),
  2. registers the chosen one as a `fabric-client-gametest` entrypoint in fabric.mod.json,
  3. runs `./gradlew :26.2-fabric:runClient -Dfabric.client.gametest`, which builds the scenes,
     takes the shots and quits,
  4. converts the shots (gallery: WebP; icon: keys out the magenta backdrop, crops, resizes),
and always puts src/ and fabric.mod.json back as they were, even on failure or Ctrl+C.

Needs: Xvfb (`xvfb-run`), Mesa (software OpenGL), the JDKs the build needs (21 and 25), and
Pillow. See tools/screenshots/README.md.
"""

from __future__ import annotations

import json
import os
import shutil
import subprocess
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
SCENES = Path(__file__).resolve().parent / "scenes"
DEVTEST = ROOT / "src/main/java/net/alternateearth/roofworks/devtest"
FABRIC_MOD_JSON = ROOT / "src/main/resources/fabric.mod.json"
RUN_DIR = ROOT / "run"
SHOTS = RUN_DIR / "screenshots"
MODRINTH = ROOT / "assets/modrinth"
MOD_ICON = ROOT / "src/main/resources/assets/roofworks/icon.png"

MODES = {
    # mode: (entrypoint class, window width x height)
    "gallery": ("Gallery", "1920x1080"),
    "icon": ("IconShot", "1920x1200"),
}


def run_client(entrypoint: str, screen: str) -> list[Path]:
    """Installs the scenes, runs the client game test, and returns the screenshots it took."""
    if DEVTEST.exists():
        sys.exit(f"{DEVTEST.relative_to(ROOT)} already exists - remove it first (left over from a crashed run?)")
    original_json = FABRIC_MOD_JSON.read_bytes()
    try:
        shutil.copytree(SCENES, DEVTEST)
        mod = json.loads(original_json)
        mod.setdefault("entrypoints", {})["fabric-client-gametest"] = [
            f"net.alternateearth.roofworks.devtest.{entrypoint}"]
        FABRIC_MOD_JSON.write_text(json.dumps(mod, indent="\t") + "\n")
        shutil.rmtree(SHOTS, ignore_errors=True)

        env = dict(os.environ)
        env["JAVA_TOOL_OPTIONS"] = (env.get("JAVA_TOOL_OPTIONS", "") + " -Dfabric.client.gametest").strip()
        env["LIBGL_ALWAYS_SOFTWARE"] = "1"   # Mesa llvmpipe
        env["ALSOFT_DRIVERS"] = "null"        # OpenAL with no sound card: a silent device
        cmd = ["xvfb-run", "-a", "-s", f"-screen 0 {screen}x24",
               str(ROOT / "gradlew"), ":26.2-fabric:runClient", "--console=plain", "--no-parallel", "--max-workers=2"]
        print("Running the 26.2 Fabric client (takes a few minutes)...", flush=True)
        log = RUN_DIR.parent / "build" / "screenshots-client.log"
        log.parent.mkdir(exist_ok=True)
        with log.open("w") as out:
            result = subprocess.run(cmd, cwd=ROOT, env=env, stdout=out, stderr=subprocess.STDOUT)
        if result.returncode != 0:
            sys.exit(f"The client run failed (exit {result.returncode}); see {log.relative_to(ROOT)}")
        shots = sorted(SHOTS.glob("*.png"))
        if not shots:
            sys.exit(f"The client run took no screenshots; see {log.relative_to(ROOT)}")
        return shots
    finally:
        FABRIC_MOD_JSON.write_bytes(original_json)
        shutil.rmtree(DEVTEST, ignore_errors=True)


def shot_name(path: Path) -> str:
    """Fabric prefixes each screenshot with a counter: '0003_30_village_overview.png' -> '30_village_overview'."""
    return path.stem.split("_", 1)[1]


def gallery(shots: list[Path]) -> None:
    out = MODRINTH / "gallery"
    shutil.rmtree(out, ignore_errors=True)
    out.mkdir(parents=True)
    for shot in shots:
        # WebP at quality 92: about a tenth of the PNG's size, no visible loss at gallery size.
        Image.open(shot).convert("RGB").save(out / f"{shot_name(shot)}.webp", quality=92, method=6)
    print(f"Wrote {len(shots)} images to {out.relative_to(ROOT)}/")


def is_backdrop(r: int, g: int, b: int) -> bool:
    """The magenta concrete backdrop, in any of its lit or shaded tones (nothing in the scene is magenta)."""
    return r - g > 0.3 * r and b - g > 0.3 * b and abs(r - b) < 0.45 * max(r, b) + 4


def icon(shots: list[Path]) -> None:
    img = Image.open(shots[0]).convert("RGBA")
    px = img.load()
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, _ = px[x, y]
            if is_backdrop(r, g, b):
                px[x, y] = (0, 0, 0, 0)
    left, top, right, bottom = img.getbbox()
    side = int(max(right - left, bottom - top) * 1.06)                # a little padding
    square = Image.new("RGBA", (side, side))
    square.paste(img.crop((left, top, right, bottom)),
                 ((side - (right - left)) // 2, (side - (bottom - top)) // 2))
    # 256 colours keep both files small (Modrinth caps icons at 256 KiB) with no visible loss.
    for size, path in ((512, MODRINTH / "icon.png"), (256, MOD_ICON)):
        resized = square.resize((size, size), Image.LANCZOS)
        resized.quantize(colors=256, method=Image.Quantize.FASTOCTREE, dither=Image.Dither.NONE).save(path, optimize=True)
        print(f"Wrote {path.relative_to(ROOT)} ({size}x{size}, {path.stat().st_size // 1024} KiB)")


def main() -> None:
    if len(sys.argv) != 2 or sys.argv[1] not in MODES:
        sys.exit(f"usage: {sys.argv[0]} {{{'|'.join(MODES)}}}")
    mode = sys.argv[1]
    entrypoint, screen = MODES[mode]
    shots = run_client(entrypoint, screen)
    (gallery if mode == "gallery" else icon)(shots)


if __name__ == "__main__":
    main()
