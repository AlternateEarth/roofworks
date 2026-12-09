#!/usr/bin/env python3
"""Generates every texture, model, blockstate, lang entry, recipe, advancement, loot table and
tag for Roofworks.

All output is checked in. Re-run after changing anything here:

    python3 tools/generate_assets.py

CI runs `python3 tools/generate_assets.py --check`, which fails if the committed files differ from
what this script produces, so never hand-edit the files it writes (listed in OUTPUT_DIRS) - edit
this script instead.

Minecraft changed its data formats several times across this mod's version matrix, so data files
are written once per *format group* (see build.gradle.kts for which target reads which group):

    versions/data/1.20.1        recipes/ + advancements/, {"item": ...} ingredients,
                                result {"item", "count"}, loot_tables/, tags/blocks|items
    versions/data/1.21.1        recipe/ + advancement/, {"item": ...} ingredients,
                                result {"id", "count"}
    versions/data/1.21.11-plus  recipe/ + advancement/, bare-string ingredients (1.21.2+)
    versions/data/1.21.1-plus   loot_table/, tags/block|item (singular folders)

Requires Pillow (pip install pillow).
"""

from __future__ import annotations

import json
import random
import re
import shutil
import sys
from dataclasses import dataclass
from pathlib import Path

from PIL import Image

MOD_ID = "roofworks"
ROOT = Path(__file__).resolve().parent.parent
RESOURCES = ROOT / "src" / "main" / "resources"
ASSETS = RESOURCES / "assets" / MOD_ID
VERSIONS_DATA = ROOT / "versions" / "data"

# Directories this script owns outright: wiped and rewritten on every run.
OUTPUT_DIRS = [
    ASSETS / "blockstates",
    ASSETS / "models",
    ASSETS / "items",
    ASSETS / "textures",
    ASSETS / "lang",
    VERSIONS_DATA,
]


# --------------------------------------------------------------------------------------------
# Materials
# --------------------------------------------------------------------------------------------

@dataclass(frozen=True)
class Material:
    block_id: str           # full block registry path, e.g. "terracotta_roof_tiles"
    stem: str               # singular stem for derived blocks, e.g. "terracotta_roof_tile"
    name: str               # English display name of the full block
    stem_name: str          # English stem for derived blocks, e.g. "Terracotta Roof Tile"
    texture: str            # key into TEXTURE_PAINTERS
    base: str | None        # vanilla item crafted into the full block (None: dyed, see `dyed_from`)
    tool: str = "pickaxe"   # mineable/<tool> tag: "pickaxe", "axe" or "hoe"
    wooden: bool = False    # also in vanilla's wooden_stairs / wooden_slabs tags
    glass: bool = False     # see-through: translucent render type
    dyed_from: tuple[str, str] | None = None  # (source material block_id, item crafted in the middle)

    @property
    def slab(self) -> str:
        return f"{self.stem}_slab"

    @property
    def stairs(self) -> str:
        return f"{self.stem}_stairs"

    @property
    def slope(self) -> str:
        return f"{self.stem}_slope"

    @property
    def all_blocks(self) -> list[str]:
        return [self.block_id, self.stairs, self.slab, self.slope]


# Must list the same materials, in the same order, as RoofMaterial.java - checked below.
MATERIALS = [
    Material("terracotta_roof_tiles", "terracotta_roof_tile", "Terracotta Roof Tiles", "Terracotta Roof Tile",
             "barrel_tiles", base="minecraft:terracotta"),
    Material("red_clay_roof_tiles", "red_clay_roof_tile", "Red Clay Roof Tiles", "Red Clay Roof Tile",
             "plain_tiles", base="minecraft:red_terracotta"),
    Material("slate_roof_tiles", "slate_roof_tile", "Slate Roof Tiles", "Slate Roof Tile",
             "slate", base="minecraft:cobbled_deepslate"),
    Material("fish_scale_shingles", "fish_scale_shingle", "Fish Scale Shingles", "Fish Scale Shingle",
             "fish_scale", base="minecraft:polished_deepslate"),
    Material("cedar_shingles", "cedar_shingle", "Cedar Shingles", "Cedar Shingle",
             "cedar_shakes", base="minecraft:spruce_planks", tool="axe", wooden=True),
    Material("asphalt_shingles", "asphalt_shingle", "Asphalt Shingles", "Asphalt Shingle",
             "asphalt_charcoal", base="minecraft:gravel"),
    Material("red_asphalt_shingles", "red_asphalt_shingle", "Red Asphalt Shingles", "Red Asphalt Shingle",
             "asphalt_red", base=None, dyed_from=("asphalt_shingles", "minecraft:red_dye")),
    Material("green_asphalt_shingles", "green_asphalt_shingle", "Green Asphalt Shingles", "Green Asphalt Shingle",
             "asphalt_green", base=None, dyed_from=("asphalt_shingles", "minecraft:green_dye")),
    Material("blue_asphalt_shingles", "blue_asphalt_shingle", "Blue Asphalt Shingles", "Blue Asphalt Shingle",
             "asphalt_blue", base=None, dyed_from=("asphalt_shingles", "minecraft:blue_dye")),
    Material("verdigris_diamond_shingles", "verdigris_diamond_shingle", "Verdigris Diamond Shingles",
             "Verdigris Diamond Shingle", "verdigris_diamond", base="minecraft:oxidized_copper"),
    Material("thatch", "thatch", "Thatch", "Thatch", "thatch_golden", base="minecraft:hay_block", tool="hoe"),
    Material("weathered_thatch", "weathered_thatch", "Weathered Thatch", "Weathered Thatch", "thatch_weathered",
             base=None, dyed_from=("thatch", "minecraft:moss_block"), tool="hoe"),
    Material("metal_roofing", "metal_roofing", "Metal Roofing", "Metal Roofing", "seam_steel", base="minecraft:iron_ingot"),
    Material("red_metal_roofing", "red_metal_roofing", "Red Metal Roofing", "Red Metal Roofing", "seam_red",
             base=None, dyed_from=("metal_roofing", "minecraft:red_dye")),
    Material("green_metal_roofing", "green_metal_roofing", "Green Metal Roofing", "Green Metal Roofing", "seam_green",
             base=None, dyed_from=("metal_roofing", "minecraft:green_dye")),
    Material("charcoal_metal_roofing", "charcoal_metal_roofing", "Charcoal Metal Roofing", "Charcoal Metal Roofing",
             "seam_charcoal", base=None, dyed_from=("metal_roofing", "minecraft:black_dye")),
    Material("blue_metal_roofing", "blue_metal_roofing", "Blue Metal Roofing", "Blue Metal Roofing",
             "seam_blue", base=None, dyed_from=("metal_roofing", "minecraft:blue_dye")),
    Material("corrugated_iron", "corrugated_iron", "Corrugated Iron", "Corrugated Iron", "corrugated_galvanized",
             base="minecraft:iron_bars"),
    Material("rusty_corrugated_iron", "rusty_corrugated_iron", "Rusty Corrugated Iron", "Rusty Corrugated Iron",
             "corrugated_rusty", base=None, dyed_from=("corrugated_iron", "minecraft:water_bucket")),
    Material("glass_roof_tiles", "glass_roof_tile", "Glass Roof Tiles", "Glass Roof Tile", "glass_antique",
             base="minecraft:glass", glass=True),
]


def check_matches_java() -> None:
    """Fails fast if MATERIALS has drifted from the Java enum that actually registers blocks."""
    java = (ROOT / "src/main/java/net/alternateearth/roofworks/registry/RoofMaterial.java").read_text()
    java_ids = re.findall(r'^\s+[A-Z_]+\("([a-z_]+)", "([a-z_]+)"', java, re.MULTILINE)
    ours = [(m.block_id, m.stem) for m in MATERIALS]
    if java_ids != ours:
        sys.exit(f"MATERIALS does not match RoofMaterial.java\n  java:   {java_ids}\n  python: {ours}")


# --------------------------------------------------------------------------------------------
# Textures (16x16 pixel art)
#
# Convention: image rows run top-to-bottom = up-slope to down-slope. Each course of tiles is
# overlapped by the course above it, so a course starts with a shadow row and ends with a lit
# bottom rim. The slope model rotates its top face so this always points down the roof.
# --------------------------------------------------------------------------------------------

Color = tuple[int, int, int]


def shade(c: Color, amount: int) -> Color:
    return tuple(max(0, min(255, v + amount)) for v in c)  # type: ignore[return-value]


def new_texture() -> tuple[Image.Image, object]:
    img = Image.new("RGBA", (16, 16))
    return img, img.load()


def put(px, x: int, y: int, c: Color) -> None:
    px[x % 16, y % 16] = (*c, 255)


def paint_barrel_tiles(rng: random.Random) -> Image.Image:
    """Spanish/barrel clay tiles: alternating convex caps and concave pans in 8px courses."""
    img, px = new_texture()
    cap = [(204, 108, 58), (226, 136, 80), (214, 120, 66), (160, 76, 40)]   # left..right across a cap
    pan = [(150, 70, 38), (128, 58, 32), (162, 80, 44), (174, 88, 50)]      # concave trough between caps
    for y in range(16):
        row = y % 8
        for x in range(16):
            col = x % 8
            is_cap = col < 4
            base = cap[col] if is_cap else pan[col - 4]
            if row == 0:
                c = shade(base, -46)                    # shadow cast by the course above
            elif row == 1:
                c = shade(base, -20)
            elif row == 7:
                c = shade(base, 22) if is_cap else shade(base, 8)   # lit lower rim
            else:
                c = shade(base, (row - 4) * 3)
            if is_cap and row == 7 and col in (1, 2):
                c = (110, 46, 26)                       # open end of the barrel
            put(px, x, y, shade(c, rng.randint(-6, 6)))
    return img


def paint_running_bond(rng: random.Random, *, tile_w: int, palette: list[Color], gap: Color,
                       shadow: int, rim: int, speckle: int) -> Image.Image:
    """Flat rectangular tiles/slates in 4px courses, each course offset by half a tile."""
    img, px = new_texture()
    for course in range(4):
        offset = (course % 2) * (tile_w // 2)
        for tile in range(16 // tile_w):
            base = rng.choice(palette)
            for dx in range(tile_w):
                x = tile * tile_w + dx + offset
                for row in range(4):
                    y = course * 4 + row
                    if row == 0:
                        c = shade(base, shadow)
                    elif dx == 0:
                        c = gap
                    elif row == 3:
                        c = shade(base, rim)
                    else:
                        c = base
                    put(px, x, y, shade(c, rng.randint(-speckle, speckle)))
    return img


def paint_plain_tiles(rng: random.Random) -> Image.Image:
    return paint_running_bond(
        rng, tile_w=4,
        palette=[(150, 52, 40), (166, 62, 46), (138, 46, 36), (176, 72, 52)],
        gap=(84, 28, 24), shadow=-52, rim=26, speckle=5)


def paint_slate(rng: random.Random) -> Image.Image:
    return paint_running_bond(
        rng, tile_w=8,
        palette=[(72, 78, 92), (66, 72, 86), (80, 86, 100), (60, 66, 78)],
        gap=(34, 36, 46), shadow=-30, rim=24, speckle=4)


def paint_fish_scale(rng: random.Random) -> Image.Image:
    """Scalloped slate shingles: 8px-wide scales in 4px courses, staggered by half a scale, whose
    rounded tips hang 2px over the course below."""
    img, px = new_texture()
    outline = (50, 56, 68)
    palette = [(118, 126, 140), (108, 116, 130), (126, 134, 148), (114, 122, 136)]
    # Scale silhouette, by row: (first x, last x) inclusive within the 8px-wide scale.
    silhouette = [(0, 7), (0, 7), (0, 7), (0, 7), (1, 6), (2, 5)]

    def draw_scale(x0: int, y0: int, base: Color, rows: range) -> None:
        for row in rows:
            first, last = silhouette[row]
            for dx in range(first, last + 1):
                edge = dx in (first, last) or row == len(silhouette) - 1
                if row == 0:
                    c = shade(base, -42)                  # shadow under the course above
                elif edge and row >= 3:
                    c = outline                           # the scale's rounded rim
                elif dx == first:
                    c = shade(base, -16)
                elif row == 1 and dx in (2, 3):
                    c = shade(base, 24)                   # highlight
                else:
                    c = shade(base, rng.randint(-5, 5))
                put(px, x0 + dx, y0 + row, c)

    scales = []
    for course in range(4):
        for scale in range(2):
            scales.append((scale * 8 + (course % 2) * 4, course * 4, rng.choice(palette)))
    # Paint the lowest course first so each course above overlaps it; then repaint the bottom
    # course's tips, which wrap round onto the top course when the texture tiles.
    for x0, y0, base in sorted(scales, key=lambda s: -s[1]):
        draw_scale(x0, y0, base, range(len(silhouette)))
    for x0, y0, base in scales:
        if y0 == 12:
            draw_scale(x0, y0, base, range(4, len(silhouette)))
    return img


def paint_cedar_shakes(rng: random.Random) -> Image.Image:
    """Split cedar shakes: irregular widths, vertical grain, weathered warm browns."""
    img, px = new_texture()
    palette = [(150, 100, 62), (138, 90, 55), (162, 112, 70), (128, 82, 50), (146, 96, 58)]
    for course in range(4):
        start = rng.randrange(16)
        widths, total = [], 0
        while total < 16:
            w = min(rng.choice([2, 3, 3, 4, 5]), 16 - total)
            widths.append(w)
            total += w
        x = start
        for w in widths:
            base = rng.choice(palette)
            grain = [rng.randint(-14, 8) for _ in range(w)]
            for dx in range(w):
                for row in range(4):
                    y = course * 4 + row
                    if row == 0:
                        c = shade(base, -58)
                    elif dx == 0:
                        c = (78, 50, 32)                  # keyway between shakes
                    elif row == 3:
                        c = shade(base, 18 + grain[dx] // 2)
                    else:
                        c = shade(base, grain[dx] + rng.randint(-3, 3))
                    put(px, x + dx, y, c)
            x += w
    return img


def paint_asphalt(rng: random.Random, palette: list[Color], shadow: Color) -> Image.Image:
    """Architectural (laminated) asphalt shingles: speckled mineral granules on tabs of uneven
    width, each a slightly different tone, with a dark shadow line under every course."""
    img, px = new_texture()
    for course in range(4):
        x, end = rng.randrange(16), None
        end = x + 16
        while x < end:
            width = min(rng.choice([3, 4, 4, 5, 6]), end - x)
            tone = rng.choice([-10, -4, 0, 4, 8])
            for dx in range(width):
                for row in range(4):
                    y = course * 4 + row
                    if row == 0:
                        c = shadow
                    elif dx == 0 and row < 3:
                        c = shade(shadow, 10)             # cut-out between tabs
                    else:
                        c = shade(rng.choice(palette), tone)
                        if rng.random() < 0.08:
                            c = shade(c, 24)              # bright granule
                        if row == 3:
                            c = shade(c, 6)
                    put(px, x + dx, y, c)
            x += width
    return img


def paint_verdigris_diamond(rng: random.Random) -> Image.Image:
    """Diamond-pattern copper shingles with a verdigris patina."""
    img, px = new_texture()
    palette = [(78, 160, 138), (70, 148, 128), (88, 170, 148), (74, 154, 134)]
    for y in range(16):
        for x in range(16):
            u, v = (x + y) % 8, (x - y) % 8
            if u == 0 or v == 0:
                c = (40, 96, 84)                          # folded seam
            else:
                c = rng.choice(palette)
                if u == 1:
                    c = shade(c, 20)                      # seam catches the light on one side
                elif v == 7:
                    c = shade(c, -16)
                if rng.random() < 0.07:
                    c = shade(c, 28)                      # chalky patina bloom
            put(px, x, y, c)
    return img


def paint_thatch(rng: random.Random, palette: list[Color], gap: Color, moss: float = 0.0) -> Image.Image:
    """Thatch: one continuous mat of combed straw. Every column is a run of overlapping stems that
    wraps from the bottom edge back to the top, each stem starting at its own random height, so
    nothing lines up across the block and no seam or course shows between blocks. Neighbouring
    columns differ only softly; short dark slivers between stems and the odd sunlit stem give
    depth without forming a pattern that repeats visibly every 16 px."""
    img, px = new_texture()
    # Soft per-column drift: random steps, smoothed over neighbours (wrapping), so columns don't
    # read as distinct stripes.
    raw = [rng.randint(-6, 6) for _ in range(16)]
    drift = [(raw[(x - 1) % 16] + 2 * raw[x] + raw[(x + 1) % 16]) // 4 for x in range(16)]
    for x in range(16):
        y = rng.randrange(16)
        covered = 0
        while covered < 16:
            length = rng.randint(5, 12)
            base = shade(rng.choice(palette), drift[x] + rng.randint(-3, 3))
            for i in range(min(length, 16 - covered)):
                put(px, x, y + i, shade(base, rng.randint(-2, 2)))
            y += length
            covered += length
    # Shadowed slivers where one stem tucks under the next: short, scattered, never aligned.
    for _ in range(14):
        x, y = rng.randrange(16), rng.randrange(16)
        for i in range(rng.randint(1, 3)):
            r, g, b, _ = px[x, (y + i) % 16]
            put(px, x, y + i, tuple((v + w) // 2 for v, w in zip((r, g, b), gap)))
    # A few sunlit stems catching the light.
    for _ in range(6):
        x, y = rng.randrange(16), rng.randrange(16)
        for i in range(rng.randint(2, 4)):
            r, g, b, _ = px[x, (y + i) % 16]
            put(px, x, y + i, shade((r, g, b), 14))
    # Moss and lichen: a few small flecks, half-blended into the straw so they don't line up
    # into a visible dotted grid across a roof.
    for _ in range(round(moss * 75)):
        x, y = rng.randrange(16), rng.randrange(16)
        for dx, dy in ((0, 0), (rng.choice((-1, 1)), rng.randint(0, 1))):
            r, g, b, _ = px[(x + dx) % 16, (y + dy) % 16]
            put(px, x + dx, y + dy, tuple((v + w) // 2 for v, w in zip((r, g, b), (88, 104, 52))))
    return img


def paint_standing_seam(rng: random.Random, base: Color) -> Image.Image:
    """Standing-seam metal: smooth 8px panels running down the roof, separated by raised seams
    that catch the light on one side and cast a shadow on the other."""
    img, px = new_texture()
    profile = [44, -34, -10, -2, 0, 0, 2, 8]                  # brightness across one panel
    for x in range(16):
        for y in range(16):
            c = shade(base, profile[x % 8] + rng.randint(-2, 2))
            put(px, x, y, c)
    return img


def paint_corrugated(rng: random.Random, palette: list[Color], rust: float) -> Image.Image:
    """Corrugated iron: a 4px wave across the sheet, a faint lapped joint and staggered screws.

    Built to read as one continuous sheet across a roof of many blocks: every feature other than the
    wave is either faint (the lap, the mottling) or runs straight through the tile edges (patches and
    streaks are drawn mod 16, so they continue into the blocks above, below and beside). `rust`
    (0..1) is the share of the sheet that has rusted, in soft patches, with dark streaks running
    down the troughs from the screws."""
    img, px = new_texture()
    wave = [34, 14, -30, -10]                         # crest, falling flank, trough, rising flank

    def smooth_field(step_x: int, step_y: int) -> list[list[float]]:
        """Tileable value noise in 0..1: random values on a lattice, smoothly blended."""
        nx, ny = 16 // step_x, 16 // step_y
        grid = [[rng.random() for _ in range(nx)] for _ in range(ny)]
        field = []
        for y in range(16):
            gy, fy = divmod(y, step_y)
            ty = fy / step_y
            ty = ty * ty * (3 - 2 * ty)
            row = []
            for x in range(16):
                gx, fx = divmod(x, step_x)
                tx = fx / step_x
                tx = tx * tx * (3 - 2 * tx)
                a, b = grid[gy][gx], grid[gy][(gx + 1) % nx]
                c, d = grid[(gy + 1) % ny][gx], grid[(gy + 1) % ny][(gx + 1) % nx]
                row.append((a + (b - a) * tx) * (1 - ty) + (c + (d - c) * tx) * ty)
            field.append(row)
        return field

    mottle = smooth_field(4, 4)                          # gentle weathering, no hard-edged blobs
    sheet = [[shade(rng.choice(palette), rng.randint(-2, 2) + round((mottle[y][x] - 0.5) * 10))
              for x in range(16)] for y in range(16)]
    screws = [(0, 4), (8, 12)]                        # crests, staggered: an 8px diagonal lattice
    if rust:
        rust_palette = [(150, 76, 38), (138, 68, 34), (160, 86, 44), (128, 62, 32)]
        # Patches are stretched down the slope (rust runs with the water) and mix two scales, so
        # they are irregular and spill over the tile edges instead of forming one blob per block.
        coarse, fine = smooth_field(4, 16), smooth_field(2, 4)
        patches = [[0.55 * coarse[y][x] + 0.45 * fine[y][x] for x in range(16)] for y in range(16)]
        tone = smooth_field(4, 4)
        cut = sorted(v for row in patches for v in row)[int((1 - rust) * 255)]
        for y in range(16):
            for x in range(16):
                if patches[y][x] >= cut:              # rusted; below the cut stays bare grey
                    c = rust_palette[min(3, int(tone[y][x] * 4))]
                    sheet[y][x] = shade(c, rng.randint(-4, 4))
        # Streaks run down the troughs from each screw and wrap into the block below; extra faint
        # ones start at random heights so they don't all begin on the 16px grid.
        streaks = [(sx + 2, sy + 1, rng.randint(9, 14)) for sx, sy in screws]
        streaks += [(rng.randrange(4) * 4 + rng.choice((1, 2, 3)), rng.randrange(16), rng.randint(5, 11))
                    for _ in range(3)]
        for sx, sy, length in streaks:
            for i in range(length):
                fade = i * 24 // length               # darkest at the source, fading downhill
                c = sheet[(sy + i) % 16][sx % 16]
                sheet[(sy + i) % 16][sx % 16] = shade(((c[0] + 96) // 2, (c[1] + 44) // 2, (c[2] + 22) // 2), fade - 8)
    for x in range(16):
        for y in range(16):
            c = shade(sheet[y][x], wave[x % 4])
            if y == 0:
                c = shade(c, -9 if wave[x % 4] > 0 else -5)    # faint shadow of the lap above
            put(px, x, y, c)
    for sx, sy in screws:
        head = (112, 116, 120) if rust < 0.5 else (92, 52, 30)
        put(px, sx, sy, head)
        put(px, sx, sy + 1, shade(sheet[(sy + 1) % 16][sx], wave[sx % 4] - 22))   # its tiny shadow
    return img

def paint_glass_tile(rng: random.Random, tint: Color, body_alpha: int) -> Image.Image:
    """Pressed-glass roof tiles (RGBA): two 8px-wide tiles per block, one course per block. Each
    has a dark joint on its left edge, an embossed diamond lattice down its middle (mirrored about
    the tile's centre, column 4, with a clear margin each side) and a denser headlap band at the top
    where the tile above overlaps it. The glass between is see-through; the lattice less so."""
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for x in range(16):
        col = x % 8
        d = abs(col - 4)                                             # distance from the tile's centre
        for y in range(16):
            c, a = tint, body_alpha
            if y in (0, 1):
                c, a = shade(tint, -34 if y == 0 else -18), 200     # headlap: two layers of glass
            elif col == 0:
                c, a = shade(tint, -40), 210                         # joint between tiles
            elif d <= 2 and ((y + d) % 6 == 0 or (y - d) % 6 == 0):
                c, a = shade(tint, 24), 160                          # embossed diamond lattice
            else:
                c = shade(tint, rng.randint(-6, 6))
            px[x, y] = (*c, a)
    return img


TEXTURE_PAINTERS = {
    "barrel_tiles": paint_barrel_tiles,
    "plain_tiles": paint_plain_tiles,
    "slate": paint_slate,
    "fish_scale": paint_fish_scale,
    "cedar_shakes": paint_cedar_shakes,
    "asphalt_charcoal": lambda rng: paint_asphalt(
        rng, [(58, 58, 60), (66, 66, 68), (50, 50, 53), (72, 72, 74)], (32, 32, 34)),
    "asphalt_red": lambda rng: paint_asphalt(
        rng, [(122, 48, 42), (134, 56, 48), (110, 42, 38), (142, 64, 54)], (68, 26, 24)),
    "asphalt_green": lambda rng: paint_asphalt(
        rng, [(58, 88, 62), (66, 98, 70), (50, 78, 56), (74, 106, 76)], (30, 48, 34)),
    "asphalt_blue": lambda rng: paint_asphalt(
        rng, [(52, 70, 104), (60, 80, 116), (46, 62, 94), (68, 88, 124)], (28, 38, 60)),
    "verdigris_diamond": paint_verdigris_diamond,
    "thatch_golden": lambda rng: paint_thatch(
        rng, [(200, 164, 86), (190, 154, 76), (210, 174, 96), (178, 142, 66), (196, 160, 82)], (138, 104, 54)),
    "thatch_weathered": lambda rng: paint_thatch(
        rng, [(146, 126, 92), (134, 116, 85), (156, 137, 101), (124, 107, 79)], (92, 78, 58), moss=0.04),
    "seam_steel": lambda rng: paint_standing_seam(rng, (150, 156, 162)),
    "seam_red": lambda rng: paint_standing_seam(rng, (148, 42, 38)),
    "seam_green": lambda rng: paint_standing_seam(rng, (54, 98, 66)),
    "seam_charcoal": lambda rng: paint_standing_seam(rng, (60, 64, 70)),
    "seam_blue": lambda rng: paint_standing_seam(rng, (64, 96, 132)),
    "corrugated_galvanized": lambda rng: paint_corrugated(
        rng, [(170, 176, 180), (162, 168, 172), (178, 184, 188)], rust=0.0),
    "glass_antique": lambda rng: paint_glass_tile(rng, (176, 220, 204), 110),
    "corrugated_rusty": lambda rng: paint_corrugated(
        rng, [(128, 100, 80), (120, 94, 76)], rust=0.7),          # bare patches weathered dull
}


# --------------------------------------------------------------------------------------------
# Models and blockstates
# --------------------------------------------------------------------------------------------

def block_ref(name: str) -> str:
    return f"{MOD_ID}:block/{name}"


def slope_template() -> dict:
    """Parent model for every slope, rising towards +X (east) like vanilla's stairs model.

    Two parts:
      * the roof surface: a 1px slab rotated 45 degrees about Z with rescale (which stretches it
        to the full corner-to-corner diagonal and its thickness to ~1.4px). It is raised so its
        underside rests exactly on the corners of the staircase below - any lower and the two
        overlap, leaving see-through slivers or z-fighting at the gable ends. Its top and bottom
        faces are rotated 90 degrees so tile courses run along the ridge and point down the slope;
      * a 16-layer, 1px staircase under it, which gives the gable ends their triangular profile
        and fills the east and bottom faces. Each layer also gets its top and riser faces so the
        tiny gaps between the staircase and the surface never show the sky through the block.
    """
    elements = [{
        "from": [0, 8.5, 0],
        "to": [16, 9.5, 16],
        "rotation": {"origin": [8, 8, 8], "axis": "z", "angle": 45, "rescale": True},
        "faces": {
            "up": {"texture": "#top", "rotation": 90},
            "down": {"texture": "#top", "rotation": 90},
            "north": {"texture": "#side"},
            "south": {"texture": "#side"},
            "east": {"texture": "#side"},
            "west": {"texture": "#side"},
        },
    }]
    for layer in range(16):
        faces = {
            "north": {"texture": "#side", "cullface": "north"},
            "south": {"texture": "#side", "cullface": "south"},
            "east": {"texture": "#side", "cullface": "east"},
            "west": {"texture": "#side"},
            "up": {"texture": "#top"},
        }
        if layer == 0:
            faces["down"] = {"texture": "#bottom", "cullface": "down"}
            faces["west"]["cullface"] = "west"
        elements.append({"from": [layer, layer, 0], "to": [16, layer + 1, 16], "faces": faces})
    return {
        "parent": "minecraft:block/block",
        "ambientocclusion": False,
        "textures": {"particle": "#side"},
        "elements": elements,
    }



def slope_corner_template(kind: str) -> dict:
    """Parent model for a slope corner, in the same frame as vanilla's stairs corner models (facing
    east, `outer_right` / `inner_right`): the roof rises towards +X *and* +Z.

      * outer (hip): height = min(x, z), low along the west and north edges, high only in the
        south-east corner - where two roof slopes turn round the outside of a building;
      * inner (valley): height = max(x, z), low only in the north-west corner - where two roof
        slopes meet in the inside angle of an L-shaped building.

    Each corner has two sloped faces that meet on the diagonal: face A rises towards +X like the
    straight slope (rotated about Z), face B rises towards +Z (rotated about X). A rotated element
    is always a rectangle, so each face is built from 1px strips, each cut off at the diagonal;
    the hip or valley line is therefore a fine 1px staircase. Every strip carries the part of the
    texture that the matching straight slope (east-facing for A, south-facing for B, which the
    blockstates make by turning the east model) shows at that spot, so tile courses run on
    unbroken from a straight slope into the corner. Under the faces is the same 1px staircase as
    the straight slope, cut to the corner's shape.
    """
    # Every strip keeps its end faces, including along the hip/valley line: without them the
    # staircase underneath shows through the 1px steps of the cut as a ladder of tiny ledges.
    def face_a(x0: float, x1: float, z0: float, z1: float) -> dict:
        # Up-face UV with rotation 90: u follows z, v follows (16 - x), as on the straight slope.
        faces = {
            "up": {"texture": "#top", "uv": [z0, 16 - x1, z1, 16 - x0], "rotation": 90},
            "north": {"texture": "#side"}, "south": {"texture": "#side"},
            "east": {"texture": "#side"}, "west": {"texture": "#side"},
        }
        return {
            "from": [x0, 8.5, z0], "to": [x1, 9.5, z1],
            "rotation": {"origin": [8, 8, 8], "axis": "z", "angle": 45, "rescale": True},
            "faces": faces,
        }

    def face_b(x0: float, x1: float, z0: float, z1: float) -> dict:
        # The straight slope turned 90 degrees (south-facing): u follows (16 - x), v follows (16 - z).
        faces = {
            "up": {"texture": "#top", "uv": [16 - x0, 16 - z0, 16 - x1, 16 - z1]},
            "north": {"texture": "#side"}, "south": {"texture": "#side"},
            "east": {"texture": "#side"}, "west": {"texture": "#side"},
        }
        return {
            "from": [x0, 8.5, z0], "to": [x1, 9.5, z1],
            "rotation": {"origin": [8, 8, 8], "axis": "x", "angle": -45, "rescale": True},
            "faces": faces,
        }

    elements = []
    for i in range(16):
        if kind == "outer":
            if i + 1 < 16:
                elements.append(face_a(i, i + 1, i + 1, 16))      # A where z > x
            elements.append(face_b(i, 16, i, i + 1))               # B where x >= z
        else:
            elements.append(face_a(i, i + 1, 0, i + 1))       # A where x >= z
            if i > 0:
                elements.append(face_b(0, i, i, i + 1))            # B where z > x

    def layer_faces(*, west_cull: bool, north_cull: bool, down: bool) -> dict:
        faces = {
            "east": {"texture": "#side", "cullface": "east"},
            "south": {"texture": "#side", "cullface": "south"},
            "west": {"texture": "#side"},
            "north": {"texture": "#side"},
            "up": {"texture": "#top"},
        }
        if west_cull:
            faces["west"]["cullface"] = "west"
        if north_cull:
            faces["north"]["cullface"] = "north"
        if down:
            faces["down"] = {"texture": "#bottom", "cullface": "down"}
        return faces

    for j in range(16):
        if kind == "outer":
            elements.append({"from": [j, j, j], "to": [16, j + 1, 16],
                             "faces": layer_faces(west_cull=j == 0, north_cull=j == 0, down=j == 0)})
        else:
            # Everything with x >= j, plus the strip along the south side with x < j and z >= j.
            elements.append({"from": [j, j, 0], "to": [16, j + 1, 16],
                             "faces": layer_faces(west_cull=j == 0, north_cull=True, down=j == 0)})
            if j > 0:
                faces = layer_faces(west_cull=True, north_cull=False, down=False)
                del faces["east"]                                  # against the part above
                elements.append({"from": [0, j, j], "to": [j, j + 1, 16], "faces": faces})
    return {
        "parent": "minecraft:block/block",
        "ambientocclusion": False,
        "textures": {"particle": "#side"},
        "elements": elements,
    }

def textures3(tex: str) -> dict:
    return {"bottom": tex, "top": tex, "side": tex}


def stairs_variants(m: Material) -> dict:
    base_y = {"east": 0, "south": 90, "west": 180, "north": 270}
    variants = {}
    for facing in ("east", "north", "south", "west"):
        for half in ("bottom", "top"):
            for shape in ("inner_left", "inner_right", "outer_left", "outer_right", "straight"):
                model = {"straight": m.stairs}.get(shape, f"{m.stairs}_{shape.split('_')[0]}")
                y = base_y[facing]
                if shape != "straight":
                    if half == "bottom" and shape.endswith("left"):
                        y -= 90
                    if half == "top" and shape.endswith("right"):
                        y += 90
                v = {"model": block_ref(model)}
                if half == "top":
                    v["x"] = 180
                if y % 360:
                    v["y"] = y % 360
                if "x" in v or "y" in v:
                    v["uvlock"] = True
                variants[f"facing={facing},half={half},shape={shape}"] = v
    return {"variants": variants}


def slope_variants(m: Material) -> dict:
    """Same five shapes and the same rotations as vanilla stairs (see stairs_variants), so corners
    turn exactly like stair corners. No uvlock: the texture turns with the roof."""
    base_y = {"east": 0, "south": 90, "west": 180, "north": 270}
    models = {"straight": m.slope, "inner": f"{m.slope}_inner", "outer": f"{m.slope}_outer"}
    variants = {}
    for facing in ("east", "north", "south", "west"):
        for half in ("bottom", "top"):
            for shape in ("inner_left", "inner_right", "outer_left", "outer_right", "straight"):
                y = base_y[facing]
                if shape != "straight":
                    if half == "bottom" and shape.endswith("left"):
                        y -= 90
                    if half == "top" and shape.endswith("right"):
                        y += 90
                v = {"model": block_ref(models[shape.split("_")[0]])}
                if half == "top":
                    v["x"] = 180
                if y % 360:
                    v["y"] = y % 360
                variants[f"facing={facing},half={half},shape={shape}"] = v
    return {"variants": variants}

def write_assets(out: dict[Path, bytes | dict | str]) -> None:
    lang = {f"itemGroup.{MOD_ID}.main": "Roofworks"}
    painted: dict[str, Image.Image] = {}

    out[ASSETS / "models/block/template_slope.json"] = slope_template()
    out[ASSETS / "models/block/template_slope_outer.json"] = slope_corner_template("outer")
    out[ASSETS / "models/block/template_slope_inner.json"] = slope_corner_template("inner")

    for m in MATERIALS:
        rng = random.Random(m.block_id)                   # stable per material
        texture = TEXTURE_PAINTERS[m.texture](rng)
        painted[m.block_id] = texture
        out[ASSETS / f"textures/block/{m.block_id}.png"] = texture
        tex = block_ref(m.block_id)

        # Block models
        out[ASSETS / f"models/block/{m.block_id}.json"] = {
            "parent": "minecraft:block/cube_all", "textures": {"all": tex}}
        out[ASSETS / f"models/block/{m.slab}.json"] = {
            "parent": "minecraft:block/slab", "textures": textures3(tex)}
        out[ASSETS / f"models/block/{m.slab}_top.json"] = {
            "parent": "minecraft:block/slab_top", "textures": textures3(tex)}
        out[ASSETS / f"models/block/{m.stairs}.json"] = {
            "parent": "minecraft:block/stairs", "textures": textures3(tex)}
        out[ASSETS / f"models/block/{m.stairs}_inner.json"] = {
            "parent": "minecraft:block/inner_stairs", "textures": textures3(tex)}
        out[ASSETS / f"models/block/{m.stairs}_outer.json"] = {
            "parent": "minecraft:block/outer_stairs", "textures": textures3(tex)}
        template = "template_slope"
        out[ASSETS / f"models/block/{m.slope}.json"] = {
            "parent": block_ref(template), "textures": textures3(tex)}
        for corner in ("inner", "outer"):
            out[ASSETS / f"models/block/{m.slope}_{corner}.json"] = {
                "parent": block_ref(f"{template}_{corner}"), "textures": textures3(tex)}

        if m.glass:
            # Forge/NeoForge read the render layer from the model (Fabric registers it in code, and
            # 26.2 reads it from the texture); vanilla ignores the field.
            for name in (m.block_id, m.slab, f"{m.slab}_top", m.stairs, f"{m.stairs}_inner", f"{m.stairs}_outer",
                         m.slope, f"{m.slope}_inner", f"{m.slope}_outer"):
                out[ASSETS / f"models/block/{name}.json"]["render_type"] = "minecraft:translucent"

        # Blockstates
        out[ASSETS / f"blockstates/{m.block_id}.json"] = {"variants": {"": {"model": tex}}}
        out[ASSETS / f"blockstates/{m.slab}.json"] = {"variants": {
            "type=bottom": {"model": block_ref(m.slab)},
            "type=double": {"model": tex},
            "type=top": {"model": block_ref(f"{m.slab}_top")},
        }}
        out[ASSETS / f"blockstates/{m.stairs}.json"] = stairs_variants(m)
        out[ASSETS / f"blockstates/{m.slope}.json"] = slope_variants(m)

        # Item models: models/item/ is read by <1.21.4, items/ (item model definitions) by 1.21.4+.
        for block in m.all_blocks:
            out[ASSETS / f"models/item/{block}.json"] = {"parent": block_ref(block)}
            out[ASSETS / f"items/{block}.json"] = {"model": {"type": "minecraft:model", "model": block_ref(block)}}

        lang[f"block.{MOD_ID}.{m.block_id}"] = m.name
        lang[f"block.{MOD_ID}.{m.stairs}"] = f"{m.stem_name} Stairs"
        lang[f"block.{MOD_ID}.{m.slab}"] = f"{m.stem_name} Slab"
        lang[f"block.{MOD_ID}.{m.slope}"] = f"{m.stem_name} Slope"

    out[ASSETS / "lang/en_us.json"] = lang


# --------------------------------------------------------------------------------------------
# Recipes, advancements, loot tables, tags
# --------------------------------------------------------------------------------------------

@dataclass(frozen=True)
class Recipe:
    name: str               # recipe id path
    kind: str               # "shaped" | "stonecutting"
    result: str             # mod-local block id
    count: int
    unlock_item: str        # item whose pickup unlocks the recipe
    pattern: tuple[str, ...] = ()
    key: tuple[tuple[str, str], ...] = ()
    ingredient: str = ""


def mod(path: str) -> str:
    return f"{MOD_ID}:{path}"


def recipes() -> list[Recipe]:
    out: list[Recipe] = []
    for m in MATERIALS:
        full = mod(m.block_id)
        if m.dyed_from:
            source, dye = m.dyed_from
            out.append(Recipe(m.block_id, "shaped", m.block_id, 8, mod(source),
                              pattern=("###", "#D#", "###"), key=(("#", mod(source)), ("D", dye))))
        else:
            # Staggered like overlapping shingles - a shape no vanilla recipe uses.
            out.append(Recipe(m.block_id, "shaped", m.block_id, 4, m.base,
                              pattern=("## ", " ##"), key=(("#", m.base),)))
            out.append(Recipe(f"{m.block_id}_from_{m.base.split(':')[1]}_stonecutting", "stonecutting",
                              m.block_id, 1, m.base, ingredient=m.base))
        out.append(Recipe(m.stairs, "shaped", m.stairs, 4, full,
                          pattern=("#  ", "## ", "###"), key=(("#", full),)))
        out.append(Recipe(m.slab, "shaped", m.slab, 6, full, pattern=("###",), key=(("#", full),)))
        out.append(Recipe(m.slope, "shaped", m.slope, 6, full, pattern=("# ", "##"), key=(("#", full),)))
        for result, count in ((m.stairs, 1), (m.slab, 2), (m.slope, 2)):
            out.append(Recipe(f"{result}_from_{m.block_id}_stonecutting", "stonecutting", result, count, full,
                              ingredient=full))
    return out


def recipe_json(r: Recipe, fmt: str) -> dict:
    """fmt: '1.20.1' | '1.21.1' | '1.21.11-plus'"""
    def ingredient(item: str):
        return item if fmt == "1.21.11-plus" else {"item": item}

    if r.kind == "shaped":
        data = {
            "type": "minecraft:crafting_shaped",
            "category": "building",
            "pattern": list(r.pattern),
            "key": {k: ingredient(v) for k, v in r.key},
        }
        if fmt == "1.20.1":
            data["result"] = {"item": mod(r.result), "count": r.count}
        else:
            data["result"] = {"id": mod(r.result), "count": r.count}
        return data

    data = {"type": "minecraft:stonecutting", "ingredient": ingredient(r.ingredient)}
    if fmt == "1.20.1":
        data["result"] = mod(r.result)
        data["count"] = r.count
    else:
        data["result"] = {"id": mod(r.result), "count": r.count}
    return data


def advancement_json(r: Recipe, fmt: str) -> dict:
    items = r.unlock_item if fmt == "1.21.11-plus" else [r.unlock_item]
    has_item = "has_" + r.unlock_item.split(":")[1]
    data = {
        "parent": "minecraft:recipes/root",
        "criteria": {
            "has_the_recipe": {"conditions": {"recipe": mod(r.name)}, "trigger": "minecraft:recipe_unlocked"},
            has_item: {"conditions": {"items": [{"items": items}]}, "trigger": "minecraft:inventory_changed"},
        },
        "requirements": [["has_the_recipe", has_item]],
        "rewards": {"recipes": [mod(r.name)]},
    }
    if fmt == "1.20.1":
        data["sends_telemetry_event"] = False
    return data


def loot_json(block: str, slab: bool) -> dict:
    entry = {"type": "minecraft:item", "name": mod(block)}
    if slab:
        entry["functions"] = [
            {
                "function": "minecraft:set_count",
                "count": 2,
                "add": False,
                "conditions": [{
                    "condition": "minecraft:block_state_property",
                    "block": mod(block),
                    "properties": {"type": "double"},
                }],
            },
            {"function": "minecraft:explosion_decay"},
        ]
    pool = {"rolls": 1, "bonus_rolls": 0, "entries": [entry]}
    if not slab:
        pool["conditions"] = [{"condition": "minecraft:survives_explosion"}]
    return {"type": "minecraft:block", "pools": [pool]}


def tags() -> dict[tuple[str, str], list[str]]:
    """(registry, tag path) -> values; registry is 'block' or 'item'."""
    t: dict[tuple[str, str], list[str]] = {}

    def add(registry: str, tag: str, value: str) -> None:
        t.setdefault((registry, tag), []).append(mod(value))

    for m in MATERIALS:
        for block in m.all_blocks:
            add("block", f"mineable/{m.tool}", block)
        for registry in ("block", "item"):
            add(registry, "stairs", m.stairs)
            add(registry, "slabs", m.slab)
            if m.wooden:
                add(registry, "wooden_stairs", m.stairs)
                add(registry, "wooden_slabs", m.slab)
    return t


def write_data(out: dict[Path, bytes | dict | str]) -> None:
    all_recipes = recipes()
    layouts = {
        "1.20.1": ("recipes", "advancements"),
        "1.21.1": ("recipe", "advancement"),
        "1.21.11-plus": ("recipe", "advancement"),
    }
    for fmt, (recipe_dir, adv_dir) in layouts.items():
        data = VERSIONS_DATA / fmt / "src/main/resources/data" / MOD_ID
        for r in all_recipes:
            out[data / recipe_dir / f"{r.name}.json"] = recipe_json(r, fmt)
            out[data / adv_dir / "recipes/building_blocks" / f"{r.name}.json"] = advancement_json(r, fmt)

    for fmt, loot_dir, tag_dirs in (
        ("1.20.1", "loot_tables", {"block": "blocks", "item": "items"}),
        ("1.21.1-plus", "loot_table", {"block": "block", "item": "item"}),
    ):
        res = VERSIONS_DATA / fmt / "src/main/resources/data"
        for m in MATERIALS:
            for block in m.all_blocks:
                out[res / MOD_ID / loot_dir / "blocks" / f"{block}.json"] = loot_json(block, block == m.slab)
        for (registry, tag), values in tags().items():
            out[res / "minecraft/tags" / tag_dirs[registry] / f"{tag}.json"] = {"replace": False, "values": values}


# --------------------------------------------------------------------------------------------

def serialise(content: dict | str) -> str:
    return json.dumps(content, indent=2) + "\n"


def check(out: dict[Path, bytes | dict | str]) -> int:
    """Compares what would be written against the checked-in files. PNGs are compared by pixels,
    not bytes, since PNG encoding can differ between Pillow/zlib versions."""
    on_disk = {p for d in OUTPUT_DIRS if d.exists() for p in d.rglob("*") if p.is_file()}
    on_disk |= {p for p in out if p.exists()}
    problems = []
    for path in sorted(on_disk - out.keys()):
        problems.append(f"stale (no longer generated): {path.relative_to(ROOT)}")
    for path, content in sorted(out.items()):
        rel = path.relative_to(ROOT)
        if not path.exists():
            problems.append(f"missing: {rel}")
        elif isinstance(content, Image.Image):
            with Image.open(path) as existing:
                if existing.convert("RGBA").tobytes() != content.convert("RGBA").tobytes() \
                        or existing.size != content.size:
                    problems.append(f"differs: {rel}")
        elif path.read_text() != serialise(content):
            problems.append(f"differs: {rel}")
    for problem in problems:
        print(problem)
    if problems:
        print(f"{len(problems)} generated file(s) out of date - run: python3 tools/generate_assets.py")
        return 1
    print(f"All {len(out)} generated files are up to date")
    return 0


def main() -> int:
    check_matches_java()
    out: dict[Path, bytes | dict | str] = {}
    write_assets(out)
    write_data(out)

    if "--check" in sys.argv[1:]:
        return check(out)

    for d in OUTPUT_DIRS:
        if d.exists():
            shutil.rmtree(d)
    for path, content in sorted(out.items()):
        path.parent.mkdir(parents=True, exist_ok=True)
        if isinstance(content, Image.Image):
            content.save(path, optimize=True)
        else:
            path.write_text(serialise(content))
    print(f"Wrote {len(out)} files")
    return 0


if __name__ == "__main__":
    sys.exit(main())
