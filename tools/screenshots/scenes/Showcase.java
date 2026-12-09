package net.alternateearth.roofworks.devtest;

// Shared scene-building helpers (walls, doors, union-of-gables roofs, camera), the
// per-material showcase scene and the village.
// Copied into src/ by tools/screenshots/take.py for one run only; see tools/screenshots/README.md.
/*? if fabric && >=26.2 {*/
/*import net.alternateearth.roofworks.registry.RoofMaterial;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CloudStatus;
import net.alternateearth.roofworks.registry.ModRoofSlopeBlock;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Showcase implements FabricClientGameTest {
	static final RoofMaterial[] M = RoofMaterial.values();
	final List<String> cmds = new ArrayList<>();
	int B; // first air block above the flat ground
	int dz = 0; // z offset applied to everything placed

	// ---------------------------------------------------------------- block ids
	static String full(RoofMaterial m) { return "roofworks:" + m.blockId(); }
	static String slab(RoofMaterial m) { return "roofworks:" + m.slabId(); }
	static String stairs(RoofMaterial m, String f) { return "roofworks:" + m.stairsId() + "[facing=" + f + "]"; }
	static String slope(RoofMaterial m, String f) { return "roofworks:" + m.slopeId() + "[facing=" + f + "]"; }
	static String slopeTop(RoofMaterial m, String f) { return "roofworks:" + m.slopeId() + "[facing=" + f + ",half=top]"; }

	void cmd(String c) { cmds.add(c); }
	void set(int x, int y, int z, String b) { z += dz; cmd("setblock " + x + " " + y + " " + z + " " + b); }
	void fill(int x1, int y1, int z1, int x2, int y2, int z2, String b) {
		z1 += dz; z2 += dz;
		cmd("fill " + x1 + " " + y1 + " " + z1 + " " + x2 + " " + y2 + " " + z2 + " " + b);
	}

	// ---------------------------------------------------------------- roofs
	// A 45-degree gable roof. Footprint (incl. overhang) x0..x1, z0..z1; eave cells at height y.
	record Gable(RoofMaterial m, boolean ridgeAlongX, int x0, int x1, int z0, int z1, int y,
				 int cx0, int cx1, int cz0, int cz1, // clip (columns outside are skipped)
				 int ix0, int ix1, int iz0, int iz1, // inner columns (filled below the surface)
				 Set<Integer> gableLines, String wall) { }

	record Cell(int h, String block, boolean inner, String fill) { }

	// Union of several gables: per column the highest surface wins (earlier gables win ties).
	void roofs(Gable... gables) {
		Map<Long, Cell> top = new LinkedHashMap<>();
		Map<Long, Integer> base = new HashMap<>();
		for (Gable g : gables) {
			for (int x = Math.max(g.x0, g.cx0); x <= Math.min(g.x1, g.cx1); x++) {
				for (int z = Math.max(g.z0, g.cz0); z <= Math.min(g.z1, g.cz1); z++) {
					int a = g.ridgeAlongX ? z - g.z0 : x - g.x0;
					int b = g.ridgeAlongX ? g.z1 - z : g.x1 - x;
					int d = Math.min(a, b);
					String block = a < b ? slope(g.m, g.ridgeAlongX ? "south" : "east")
							: a > b ? slope(g.m, g.ridgeAlongX ? "north" : "west")
							: slab(g.m);
					boolean inner = x >= g.ix0 && x <= g.ix1 && z >= g.iz0 && z <= g.iz1;
					int line = g.ridgeAlongX ? x : z;
					String fillB = g.gableLines.contains(line) ? g.wall : full(g.m);
					long key = ((long) x << 32) ^ (z & 0xffffffffL);
					Cell prev = top.get(key);
					if (prev == null || g.y + d > prev.h) {
						top.put(key, new Cell(g.y + d, block, inner, fillB));
						base.put(key, g.y);
					}
				}
			}
		}
		// gable walls first (so they win over roof-block fill), then the rest, then the surface
		for (int pass = 0; pass < 2; pass++) {
			for (var e : top.entrySet()) {
				Cell c = e.getValue();
				if (!c.inner) continue;
				boolean isWall = !c.fill.startsWith("roofworks:");
				if ((pass == 0) != isWall) continue;
				int x = (int) (e.getKey() >> 32), z = (int) (long) e.getKey().intValue();
				int y0 = base.get(e.getKey());
				if (c.h - 1 >= y0) fill(x, y0, z, x, c.h - 1, z, c.fill + " keep");
			}
		}
		for (var e : top.entrySet()) {
			int x = (int) (e.getKey() >> 32), z = e.getKey().intValue();
			set(x, e.getValue().h, z, e.getValue().block);
		}
	}

	// Simple symmetric gable over walls x0..x1, z0..z1 with a 1-block overhang.
	Gable gable(RoofMaterial m, boolean alongX, int x0, int x1, int z0, int z1, int y, String wall) {
		Set<Integer> lines = alongX ? Set.of(x0, x1) : Set.of(z0, z1);
		return new Gable(m, alongX, x0 - 1, x1 + 1, z0 - 1, z1 + 1, y,
				Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE,
				x0, x1, z0, z1, lines, wall);
	}

	// ---------------------------------------------------------------- walls
	void box(int x0, int z0, int x1, int z1, int y0, int h, String wall) {
		fill(x0, y0, z0, x1, y0 + h - 1, z1, wall);
		fill(x0 + 1, y0, z0 + 1, x1 - 1, y0 + h - 1, z1 - 1, "air");
	}

	void corners(int x0, int z0, int x1, int z1, int y0, int h, String b) {
		for (int[] c : new int[][]{{x0, z0}, {x0, z1}, {x1, z0}, {x1, z1}}) fill(c[0], y0, c[1], c[0], y0 + h - 1, c[1], b);
	}

	void windowsX(int x0, int x1, int z, int y, int step, String pane) {
		for (int x = x0; x <= x1; x += step) fill(x, y, z, x, y + 1, z, pane);
	}

	void windowsZ(int z0, int z1, int x, int y, int step, String pane) {
		for (int z = z0; z <= z1; z += step) fill(x, y, z, x, y + 1, z, pane);
	}

	void door(int x, int y, int z, String wood, String facing) {
		set(x, y, z, "minecraft:" + wood + "_door[facing=" + facing + ",half=lower]");
		set(x, y + 1, z, "minecraft:" + wood + "_door[facing=" + facing + ",half=upper]");
	}

	void tree(String feature, int x, int z) { cmd("place feature minecraft:" + feature + " " + x + " " + B + " " + (z + dz)); }

	// ---------------------------------------------------------------- scenes
	// Per-material display: the four shapes on a plinth, and a small cottage behind.
	void materialScene(RoofMaterial m, int ox, int oz) {
		fill(ox - 1, B, oz - 1, ox + 7, B, oz + 1, "minecraft:polished_andesite");
		set(ox, B + 1, oz, full(m));
		set(ox + 2, B + 1, oz, stairs(m, "east"));
		set(ox + 4, B + 1, oz, slab(m));
		set(ox + 6, B + 1, oz, slope(m, "east"));
		// a little cottage behind, 7 x 6, ridge along x
		int x0 = ox, x1 = ox + 6, z0 = oz - 9, z1 = oz - 4;
		box(x0, z0, x1, z1, B, 3, "minecraft:white_terracotta");
		corners(x0, z0, x1, z1, B, 3, "minecraft:stripped_spruce_log");
		windowsX(x0 + 1, x1 - 1, z1, B + 1, 4, "minecraft:glass_pane");
		door(x0 + 3, B, z1, "spruce", "south");
		roofs(gable(m, true, x0, x1, z0, z1, B + 3, "minecraft:white_terracotta"));
	}

	// All 40 blocks: materials left to right, shapes front to back.
	void lineup(int ox, int oz) {
		fill(ox - 2, B, oz - 8, ox + 2 * M.length, B, oz + 2, "minecraft:smooth_stone");
		for (int i = 0; i < M.length; i++) {
			int x = ox + i * 2;
			set(x, B + 1, oz, full(M[i]));
			set(x, B + 1, oz - 2, stairs(M[i], "north"));
			set(x, B + 1, oz - 4, slab(M[i]));
			set(x, B + 1, oz - 6, slope(M[i], "north"));
		}
	}

	// One long roof made of ten 4-wide bands, one per material.
	void bands(int ox, int oz) {
		Gable[] g = new Gable[M.length];
		for (int i = 0; i < M.length; i++) {
			int x0 = ox + i * 4;
			g[i] = new Gable(M[i], true, x0, x0 + 3, oz - 9, oz, B,
					Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE,
					x0, x0 + 3, oz - 8, oz - 1, Set.of(), "minecraft:stone");
		}
		roofs(g);
	}

	// A small village street.
	void village() {
		int y = B;
		fill(-14, y - 1, 4, 80, y - 1, 7, "minecraft:dirt_path");

		// --- Villa: terracotta roof tiles, cross gable -------------------------------------
		RoofMaterial tc = RoofMaterial.TERRACOTTA_ROOF_TILES;
		String plaster = "minecraft:white_terracotta";
		box(0, -7, 12, 0, y, 4, plaster);
		box(4, -3, 8, 3, y, 4, plaster);
		fill(5, y, -2, 7, y + 3, 0, "air");
		fill(0, y, -7, 12, y, 0, "minecraft:white_terracotta keep");
		windowsX(1, 11, 0, y + 1, 2, "minecraft:glass_pane");
		windowsZ(-6, -1, 0, y + 1, 2, "minecraft:glass_pane");
		windowsZ(-6, -1, 12, y + 1, 2, "minecraft:glass_pane");
		fill(4, y, -2, 4, y + 3, 0, plaster); fill(8, y, -2, 8, y + 3, 0, plaster);
		windowsZ(-2, 2, 4, y + 1, 2, "minecraft:glass_pane");
		windowsZ(-2, 2, 8, y + 1, 2, "minecraft:glass_pane");
		door(6, y, 3, "acacia", "south");
		set(5, y + 2, 3, "minecraft:glass_pane"); set(7, y + 2, 3, "minecraft:glass_pane");
		roofs(gable(tc, true, 0, 12, -7, 0, y + 4, plaster),
				new Gable(tc, false, 3, 9, -4, 4, y + 4, Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE,
						4, 8, -3, 3, Set.of(3), plaster));
		fill(10, y + 4, -5, 10, y + 10, -5, "minecraft:bricks");
		set(10, y + 11, -5, "minecraft:campfire[lit=false]");
		for (int x : new int[]{1, 3, 9, 11}) set(x, y, 1, "minecraft:potted_red_tulip".equals("") ? "" : "minecraft:flower_pot");

		// --- Slate cottage with dormers ---------------------------------------------------
		RoofMaterial sl = RoofMaterial.SLATE_ROOF_TILES;
		String stone = "minecraft:stone_bricks";
		box(18, -6, 28, 0, y, 4, stone);
		fill(18, y, -6, 28, y, 0, "minecraft:mossy_cobblestone keep");
		fill(18, y, -6, 28, y, -6, "minecraft:mossy_cobblestone");
		fill(18, y, 0, 28, y, 0, "minecraft:mossy_cobblestone");
		corners(18, -6, 28, 0, y, 4, "minecraft:cobblestone");
		windowsX(19, 27, 0, y + 1, 3, "minecraft:glass_pane");
		set(23, y + 1, 0, stone); set(23, y + 2, 0, stone);
		door(23, y, 0, "dark_oak", "south");
		// dormers: little gables facing south, sitting on the roof
		for (int dx : new int[]{20, 25}) {
			fill(dx, y + 4, -1, dx + 2, y + 5, 0, stone);
			set(dx + 1, y + 5, 0, "minecraft:glass_pane");
		}
		roofs(gable(sl, true, 18, 28, -6, 0, y + 4, stone),
				new Gable(sl, false, 19, 23, -3, 1, y + 6, Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE,
						20, 22, -3, 0, Set.of(0), stone),
				new Gable(sl, false, 24, 28, -3, 1, y + 6, Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE,
						25, 27, -3, 0, Set.of(0), stone));
		fill(27, y + 4, -4, 27, y + 11, -4, "minecraft:cobblestone");

		// --- Cedar cabin with slab porch ---------------------------------------------------
		RoofMaterial cd = RoofMaterial.CEDAR_SHINGLES;
		box(34, -6, 42, 0, y, 4, "minecraft:spruce_planks");
		corners(34, -6, 42, 0, y, 4, "minecraft:spruce_log");
		windowsX(35, 41, 0, y + 1, 2, "minecraft:glass_pane");
		set(38, y + 1, 0, "minecraft:spruce_planks"); set(38, y + 2, 0, "minecraft:spruce_planks");
		door(38, y, 0, "spruce", "south");
		windowsZ(-5, -1, 34, y + 1, 2, "minecraft:glass_pane");
		for (int px : new int[]{34, 38, 42}) fill(px, y, 3, px, y + 2, 3, "minecraft:spruce_fence");
		fill(33, y + 3, 1, 43, y + 3, 3, slab(cd));
		fill(35, y - 1, 1, 41, y - 1, 2, "minecraft:spruce_planks");
		roofs(gable(cd, true, 34, 42, -6, 0, y + 4, "minecraft:spruce_planks"));
		fill(35, y + 4, -3, 35, y + 10, -3, "minecraft:cobblestone");

		// --- Saltbox house: charcoal asphalt ------------------------------------------------
		RoofMaterial as = RoofMaterial.ASPHALT_SHINGLES;
		String brick = "minecraft:bricks";
		box(48, -8, 58, 0, y, 3, brick);
		fill(48, y, -8, 58, y + 5, -8, brick);
		windowsX(49, 57, 0, y + 1, 2, "minecraft:glass_pane");
		set(53, y + 1, 0, brick); set(53, y + 2, 0, brick);
		door(53, y, 0, "oak", "south");
		windowsX(50, 56, -8, y + 3, 3, "minecraft:glass_pane");
		roofs(new Gable(as, true, 47, 59, -12, 1, y + 3, Integer.MIN_VALUE, Integer.MAX_VALUE, -9, Integer.MAX_VALUE,
				48, 58, -8, 0, Set.of(48, 58), brick));
		windowsZ(-5, -2, 48, y + 4, 3, "minecraft:glass_pane");
		windowsZ(-5, -2, 58, y + 4, 3, "minecraft:glass_pane");

		dz = 8;
		// --- South side: chapel with saddleback tower --------------------------------------
		RoofMaterial vd = RoofMaterial.VERDIGRIS_DIAMOND_SHINGLES;
		RoofMaterial fs = RoofMaterial.FISH_SCALE_SHINGLES;
		String sb = "minecraft:polished_deepslate";
		box(2, 10, 14, 18, y, 5, "minecraft:stone_bricks");
		corners(2, 10, 14, 18, y, 5, sb);
		windowsX(4, 12, 10, y + 1, 2, "minecraft:glass_pane");
		windowsX(4, 12, 18, y + 1, 2, "minecraft:glass_pane");
		box(-4, 11, 0, 17, y, 12, "minecraft:stone_bricks");
		corners(-4, 11, 0, 17, y, 12, sb);
		box(-4, 12, 0, 16, y, 12, "minecraft:stone_bricks");
		fill(-4, y, 11, 0, y + 11, 17, "minecraft:air");
		box(-4, 12, 0, 16, y, 12, "minecraft:stone_bricks");
		corners(-4, 12, 0, 16, y, 12, sb);
		door(-2, y, 12, "dark_oak", "north");
		fill(-2, y + 7, 12, -2, y + 9, 12, "minecraft:glass_pane");
		fill(-4, y + 7, 14, -4, y + 9, 14, "minecraft:glass_pane");
		set(-2, y + 9, 16, "minecraft:bell[attachment=ceiling]");
		roofs(gable(vd, true, 2, 14, 10, 18, y + 5, "minecraft:stone_bricks"),
				gable(fs, false, -4, 0, 12, 16, y + 12, "minecraft:stone_bricks"));

		// --- Gazebo: red clay stairs hip roof ----------------------------------------------
		RoofMaterial rc = RoofMaterial.RED_CLAY_ROOF_TILES;
		fill(22, y - 1, 11, 28, y - 1, 17, "minecraft:polished_andesite");
		for (int[] p : new int[][]{{23, 12}, {27, 12}, {23, 16}, {27, 16}}) fill(p[0], y, p[1], p[0], y + 2, p[1], "minecraft:oak_fence");
		for (int k = 0; k < 3; k++) {
			int a0 = 22 + k, a1 = 28 - k, b0 = 11 + k, b1 = 17 - k, yy = y + 3 + k;
			// corners first, edges after, so the edges' updates give the corners their corner shape
			set(a0, yy, b0, stairs(rc, "south")); set(a1, yy, b0, stairs(rc, "west"));
			set(a0, yy, b1, stairs(rc, "east")); set(a1, yy, b1, stairs(rc, "north"));
			for (int x = a0 + 1; x < a1; x++) { set(x, yy, b0, stairs(rc, "south")); set(x, yy, b1, stairs(rc, "north")); }
			for (int z = b0 + 1; z < b1; z++) { set(a0, yy, z, stairs(rc, "east")); set(a1, yy, z, stairs(rc, "west")); }
			if (k < 2) fill(a0 + 1, yy, b0 + 1, a1 - 1, yy, b1 - 1, full(rc));
		}
		set(25, y + 6, 14, slab(rc));
		set(25, y + 2, 14, "minecraft:lantern[hanging=true]");

		// --- Garden shed (green) and garage (red), house (blue) ------------------------------
		box(33, 11, 37, 15, y, 3, "minecraft:oak_planks");
		door(35, y, 11, "oak", "north");
		roofs(gable(RoofMaterial.GREEN_ASPHALT_SHINGLES, false, 33, 37, 11, 15, y + 3, "minecraft:oak_planks"));
		box(41, 11, 48, 17, y, 3, "minecraft:white_concrete");
		fill(43, y, 11, 46, y + 1, 11, "minecraft:spruce_trapdoor[facing=north,half=top,open=false]");
		fill(43, y, 11, 46, y + 1, 11, "minecraft:iron_block");
		roofs(gable(RoofMaterial.RED_ASPHALT_SHINGLES, true, 41, 48, 11, 17, y + 3, "minecraft:white_concrete"));
		box(52, 11, 62, 19, y, 6, "minecraft:light_blue_terracotta");
		corners(52, 11, 62, 19, y, 6, "minecraft:white_terracotta");
		fill(52, y + 3, 11, 62, y + 3, 11, "minecraft:white_terracotta");
		windowsX(53, 61, 11, y + 1, 2, "minecraft:glass_pane");
		windowsX(53, 61, 11, y + 4, 2, "minecraft:glass_pane");
		set(57, y + 1, 11, "minecraft:light_blue_terracotta");
		door(57, y, 11, "birch", "north");
		roofs(gable(RoofMaterial.BLUE_ASPHALT_SHINGLES, true, 52, 62, 11, 19, y + 6, "minecraft:light_blue_terracotta"),
				new Gable(RoofMaterial.BLUE_ASPHALT_SHINGLES, false, 55, 59, 10, 16, y + 6, Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE,
						56, 58, 11, 16, Set.of(11), "minecraft:light_blue_terracotta"));
		fill(56, y + 6, 11, 58, y + 7, 11, "minecraft:light_blue_terracotta");
		set(57, y + 7, 11, "minecraft:glass_pane");

		dz = 0;
		// --- greenery -----------------------------------------------------------------------
		for (int[] t : new int[][]{{-8, -4}, {15, -10}, {31, -9}, {45, -3}, {63, -6}, {19, 23}, {30, 29}, {66, 24}, {-9, 28}, {8, -14}})
			tree(t[0] % 2 == 0 ? "fancy_oak" : "birch", t[0], t[1]);
		for (int x = -12; x <= 78; x += 3) {
			set(x, y, 3, (x / 3) % 3 == 0 ? "minecraft:poppy" : (x / 3) % 3 == 1 ? "minecraft:short_grass" : "minecraft:dandelion");
			set(x + 1, y, 8, (x / 3) % 2 == 0 ? "minecraft:short_grass" : "minecraft:cornflower");
		}
	}

	// ---------------------------------------------------------------- camera
	void shot(ClientGameTestContext ctx, TestServerContext s, String name, double ex, double ey, double ez, double tx, double ty, double tz) {
		double dx = tx - ex, dy = ty - ey, dz = tz - ez;
		double yaw = Math.toDegrees(Math.atan2(-dx, dz));
		double pitch = -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
		s.runCommand(String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f %.2f %.2f", ex, ey + B - 1.62, ez, yaw, pitch));
		ctx.waitTicks(30);
		ctx.waitFor(mc -> mc.levelRenderer.hasRenderedAllSections(), 3000);
		ctx.waitTicks(20);
		ctx.takeScreenshot(name);
	}

	// A hip roof over the rectangle x0..x1, z0..z1 (overhang included): rings of slopes facing
	// inwards, one block higher per ring. Corner cells face east/west; updateCorners() then lets the
	// game turn them into hips.
	void hipRoof(RoofMaterial m, int x0, int x1, int z0, int z1, int y) {
		for (int k = 0; x0 + k <= x1 - k && z0 + k <= z1 - k; k++) {
			int a0 = x0 + k, a1 = x1 - k, b0 = z0 + k, b1 = z1 - k, yy = y + k;
			for (int x = a0; x <= a1; x++) {
				for (int z = b0; z <= b1; z++) {
					if (x != a0 && x != a1 && z != b0 && z != b1) continue;
					String f = x == a0 ? "east" : x == a1 ? "west" : z == b0 ? "south" : "north";
					if (a0 == a1) f = z == b0 ? "south" : "north";
					set(x, yy, z, slope(m, f));
				}
			}
		}
	}

	// Slopes pick their corner shape from their neighbours when a neighbour changes, so a slope
	// placed after all of its neighbours by setblock keeps the shape it was given. This re-runs the
	// game's own neighbour update on every slope in the box, as if each had just been placed.
	void updateCorners(TestServerContext s, int x0, int y0, int z0, int x1, int y1, int z1) {
		s.runOnServer(server -> {
			ServerLevel level = server.overworld();
			for (BlockPos p : BlockPos.betweenClosed(x0, y0, z0, x1, y1, z1)) {
				BlockState st = level.getBlockState(p);
				if (st.getBlock() instanceof ModRoofSlopeBlock) {
					level.setBlock(p, Block.updateFromNeighbourShapes(st, level, p), 2);
				}
			}
		});
	}

	void flush(TestServerContext s) {
		List<String> todo = new ArrayList<>(cmds);
		cmds.clear();
		s.runOnServer(server -> {
			CommandSourceStack src = server.createCommandSourceStack().withSuppressedOutput();
			for (String c : todo) server.getCommands().performPrefixedCommand(src, c);
		});
	}

	@Override
	public void runTest(ClientGameTestContext ctx) {
		ctx.getInput().resizeWindow(1920, 1080);
		ctx.runOnClient(mc -> {
			mc.options.fov().set(60);
			mc.options.renderDistance().set(12);
			mc.options.cloudStatus().set(CloudStatus.FANCY);
		});
		try (TestSingleplayerContext sp = ctx.worldBuilder().setUseConsistentSettings(true).create()) {
			TestServerContext s = sp.getServer();
			B = s.computeOnServer(server -> server.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING, 0, 0));
			s.runCommand("gamemode spectator @a");
			s.runCommand("time set 5000");
			s.runCommand("weather clear");

			s.runCommand("forceload add 185 -25 800 10");
			s.runCommand("forceload add 185 135 320 165");
			ctx.waitTicks(100);
			lineup(200, 150);
			bands(260, 150);
			village();
			flush(s);
			ctx.getInput().pressKey(o -> o.keyToggleGui);
			ctx.waitTicks(40);

			for (int i = 0; i < M.length; i++) {
				int ox = 200;
				materialScene(M[i], ox, 0);
				flush(s);
				shot(ctx, s, String.format("%02d_%s", i + 1, M[i].blockId()), ox - 2.5, 5, 7.5, ox + 3.5, 1.8, -2.5);
				s.runCommand("fill 195 " + B + " -15 215 " + (B + 12) + " 5 air");
			}
			shot(ctx, s, "20_all_blocks", 209.5, 7.5, 158, 209.5, 0.5, 146.5);
			shot(ctx, s, "21_all_roofs", 255, 8, 161, 278, 2, 145);
			shot(ctx, s, "30_village_overview", 72, 24, 54, 28, 1, 8);
			shot(ctx, s, "31_village_street", -12, 4, 6, 20, 3, 5.5);
			shot(ctx, s, "32_villa", 16, 8, 15, 5, 3, -2);
			shot(ctx, s, "33_slate_cottage", 28, 7, 14, 23, 4, -2);
			shot(ctx, s, "34_cedar_cabin", 46, 6, 13, 38, 3, -1);
			shot(ctx, s, "35_saltbox", 64, 8, 14, 53, 4, -3);
			shot(ctx, s, "35b_saltbox_back", 66, 8, -20, 53, 4, -4);
			shot(ctx, s, "36_chapel", 16, 8, 6, 3, 7, 22);
			shot(ctx, s, "37_gazebo_and_sheds", 24, 8, 5, 36, 2, 21);
			shot(ctx, s, "38_blue_house", 52, 7, 6, 57, 4, 22);
			shot(ctx, s, "40_roofscape_from_above", 28, 38, 38, 28, 0, 6);
			s.runCommand("time set 12300");
			shot(ctx, s, "39_village_sunset", -16, 18, 40, 26, 4, 4);
		}
	}
}*/
/*?}*/
