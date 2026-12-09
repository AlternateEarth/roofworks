package net.alternateearth.roofworks.devtest;

// Entry point for `take.py gallery`: builds every scene and takes every gallery shot.
// Copied into src/ by tools/screenshots/take.py for one run only; see tools/screenshots/README.md.
/*? if fabric && >=26.2 {*/
/*import net.alternateearth.roofworks.registry.RoofMaterial;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CloudStatus;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Arrays;
import java.util.Set;

public class Gallery extends Preview {
	static final int FARM_DZ = 400;

	void row(RoofMaterial[] ms, int ox, int oz) {
		fill(ox - 2, B, oz - 8, ox + 2 * ms.length, B, oz + 2, "minecraft:smooth_stone");
		for (int i = 0; i < ms.length; i++) {
			int x = ox + i * 2;
			set(x, B + 1, oz, full(ms[i]));
			set(x, B + 1, oz - 2, stairs(ms[i], "north"));
			set(x, B + 1, oz - 4, slab(ms[i]));
			set(x, B + 1, oz - 6, slope(ms[i], "north"));
		}
	}

	// Patches of full blocks side by side, w wide and d deep, one layer on the grass.
	void swatches(RoofMaterial[] ms, int ox, int oz, int w, int d) {
		for (int i = 0; i < ms.length; i++) {
			fill(ox + i * w, B, oz, ox + i * w + w - 1, B, oz + d - 1, full(ms[i]));
		}
	}

	void bandRoof(int ox, int oz, int w) {
		Gable[] g = new Gable[M.length];
		for (int i = 0; i < M.length; i++) {
			int x0 = ox + i * w;
			g[i] = new Gable(M[i], true, x0, x0 + w - 1, oz - 9, oz, B, ANY_LO, ANY_HI, ANY_LO, ANY_HI,
					x0, x0 + w - 1, oz - 8, oz - 1, Set.of(), "minecraft:stone");
		}
		roofs(g);
	}

	static final int CORNERS_DZ = 800;

	// Hip and valley roofs, built from slopes alone (the game picks every corner).
	void corners() {
		dz = CORNERS_DZ;
		int y = B;
		String plaster = "minecraft:white_terracotta";
		fill(-6, y - 1, 18, 80, y - 1, 20, "minecraft:dirt_path");
		// hip-roofed cottage, terracotta
		box(1, 1, 9, 7, y, 3, plaster);
		corners(1, 1, 9, 7, y, 3, "minecraft:stripped_oak_log");
		windowsX(2, 8, 7, y + 1, 2, "minecraft:glass_pane");
		door(5, y, 7, "spruce", "south");
		hipRoof(RoofMaterial.TERRACOTTA_ROOF_TILES, 0, 10, 0, 8, y + 3);
		// L-shaped house, slate: the wing roof runs into the main roof in valleys
		String stone = "minecraft:stone_bricks";
		box(20, 0, 32, 6, y, 4, stone);
		box(27, 6, 31, 14, y, 4, stone);
		fill(28, y, 6, 30, y + 3, 6, "air");
		windowsX(21, 25, 6, y + 1, 2, "minecraft:glass_pane");
		windowsZ(8, 13, 27, y + 1, 2, "minecraft:glass_pane");
		door(29, y, 14, "dark_oak", "south");
		roofs(gable(RoofMaterial.SLATE_ROOF_TILES, true, 20, 32, 0, 6, y + 4, stone),
				new Gable(RoofMaterial.SLATE_ROOF_TILES, false, 26, 32, 3, 15, y + 4, ANY_LO, ANY_HI, ANY_LO, ANY_HI,
						27, 31, 3, 14, Set.of(14), stone));
		// pyramid-roof tower, fish scale
		box(42, 2, 47, 7, y, 9, "minecraft:polished_deepslate");
		windowsZ(4, 5, 47, y + 6, 1, "minecraft:glass_pane");
		hipRoof(RoofMaterial.FISH_SCALE_SHINGLES, 41, 48, 1, 8, y + 9);
		// hip-roofed pavilion (red metal) and thatched hip cottage
		for (int[] p : new int[][]{{55, 2}, {60, 2}, {55, 7}, {60, 7}}) fill(p[0], y, p[1], p[0], y + 2, p[1], "minecraft:dark_oak_fence");
		fill(55, y - 1, 2, 60, y - 1, 7, "minecraft:smooth_stone");
		hipRoof(RoofMaterial.RED_METAL_ROOFING, 54, 61, 1, 8, y + 3);
		box(68, 1, 76, 7, y, 3, "minecraft:spruce_planks");
		corners(68, 1, 76, 7, y, 3, "minecraft:spruce_log");
		door(72, y, 7, "spruce", "south");
		hipRoof(RoofMaterial.THATCH, 67, 77, 0, 8, y + 3);
		for (int x = -4; x <= 78; x += 3) set(x, y, 17, (x / 3) % 2 == 0 ? "minecraft:poppy" : "minecraft:short_grass");
		dz = 0;
	}

	void cornerShot(ClientGameTestContext ctx, TestServerContext s, String name, double ex, double ey, double ez, double tx, double ty, double tz) {
		shot(ctx, s, name, ex, ey, ez + CORNERS_DZ, tx, ty, tz + CORNERS_DZ);
	}

	void farmShot(ClientGameTestContext ctx, TestServerContext s, String name, double ex, double ey, double ez, double tx, double ty, double tz) {
		shot(ctx, s, name, ex, ey, ez + FARM_DZ, tx, ty, tz + FARM_DZ);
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
			s.runCommand("forceload add 185 -25 275 10");
			s.runCommand("forceload add -15 380 100 435");
			s.runCommand("forceload add -15 780 100 830");
			ctx.waitTicks(100);
			village();
			dz = FARM_DZ;
			farm();
			dz = 0;
			corners();
			flush(s);
			updateCorners(s, -20, B, -20, 100, B + 20, 40);
			updateCorners(s, -20, B, 380, 100, B + 20, 440);
			updateCorners(s, -20, B, 780, 100, B + 20, 830);
			ctx.getInput().pressKey(o -> o.keyToggleGui);
			ctx.waitTicks(40);

			String clearAir = "fill 190 " + B + " -15 270 " + (B + 12) + " 5 air";
			String regrass = "fill 190 " + (B - 1) + " -15 270 " + (B - 1) + " 5 minecraft:grass_block";
			for (int i = 0; i < M.length; i++) {
				materialScene(M[i], 200, 0);
				flush(s);
				shot(ctx, s, String.format("%02d_%s", i + 1, M[i].blockId()), 197.5, 5, 7.5, 203.5, 1.8, -2.5);
				s.runCommand(clearAir); s.runCommand(regrass);
			}
			RoofMaterial[] all = M;
			int split = RoofMaterial.THATCH.ordinal();
			row(Arrays.copyOfRange(all, 0, split), 200, 0);
			flush(s);
			shot(ctx, s, "20_all_blocks_tiles_and_shingles", 209.5, 7.5, 8, 209.5, 0.5, -3.5);
			s.runCommand(clearAir); s.runCommand(regrass);
			row(Arrays.copyOfRange(all, split, all.length), 200, 0);
			flush(s);
			shot(ctx, s, "21_all_blocks_thatch_and_metal", 209.5, 7.5, 8, 209.5, 0.5, -3.5);
			s.runCommand(clearAir); s.runCommand(regrass);
			row(all, 200, 0);
			flush(s);
			shot(ctx, s, "22_all_blocks_combined", 219.5, 11, 17, 219.5, 0.5, -3.5);
			s.runCommand(clearAir); s.runCommand(regrass);
			RoofMaterial[] classic = Arrays.copyOfRange(all, 0, split), modern = Arrays.copyOfRange(all, split, all.length);
			swatches(classic, 200, -10, 3, 6);
			flush(s);
			shot(ctx, s, "24_swatches_tiles_and_shingles", 215, 12.5, 4, 215, 0, -7.4);
			s.runCommand(clearAir); s.runCommand(regrass);
			swatches(modern, 200, -10, 3, 6);
			flush(s);
			shot(ctx, s, "25_swatches_thatch_and_metal", 215, 12.5, 4, 215, 0, -7.4);
			s.runCommand(clearAir); s.runCommand(regrass);
			swatches(classic, 200, -10, 4, 4);
			swatches(modern, 202, -6, 4, 4);
			flush(s);
			shot(ctx, s, "26_swatches_all_materials", 220.5, 17, 9, 220.5, 0, -6.4);
			s.runCommand(clearAir); s.runCommand(regrass);
			bandRoof(200, 0, 3);
			flush(s);
			shot(ctx, s, "23_all_roofs", 193, 9, 13, 222, 2, -5);
			s.runCommand(clearAir); s.runCommand(regrass);

			shot(ctx, s, "30_village_overview", 72, 24, 54, 28, 1, 8);
			shot(ctx, s, "31_village_street", -12, 4, 6, 20, 3, 5.5);
			shot(ctx, s, "32_villa", 16, 8, 15, 5, 3, -2);
			shot(ctx, s, "33_slate_cottage", 28, 7, 14, 23, 4, -2);
			shot(ctx, s, "34_cedar_cabin", 46, 6, 13, 38, 3, -1);
			shot(ctx, s, "35_saltbox", 64, 8, 14, 53, 4, -3);
			shot(ctx, s, "36_saltbox_back", 66, 8, -20, 53, 4, -4);
			shot(ctx, s, "37_chapel", 16, 8, 6, 3, 7, 22);
			shot(ctx, s, "38_gazebo_and_sheds", 24, 8, 5, 36, 2, 21);
			shot(ctx, s, "39_blue_house", 52, 7, 6, 57, 4, 22);
			shot(ctx, s, "40_roofscape_from_above", 28, 38, 38, 28, 0, 6);

			farmShot(ctx, s, "50_farmstead_overview", 44, 22, 42, 44, 0, 2);
			farmShot(ctx, s, "51_thatched_cottages", 14, 6, 17, 6, 3, 2);
			farmShot(ctx, s, "52_barn_and_lean_to", 40, 9, 22, 27, 5, 2);
			farmShot(ctx, s, "53_machine_and_rusty_shed", 58, 7, 18, 48, 3, 2);
			farmShot(ctx, s, "54_modern_house_pavilion_and_shed", 82, 8, 20, 74, 3, 1);
			farmShot(ctx, s, "55_barn_close", 36, 12, 4, 30, 8, 2);

			s.runCommand("time set 12300");
			shot(ctx, s, "41_village_sunset", -16, 18, 40, 26, 4, 4);
			farmShot(ctx, s, "56_farmstead_sunset", -8, 14, 34, 34, 3, 2);
			s.runCommand("time set 5000");
			cornerShot(ctx, s, "60_hip_roof_cottage", 16, 9, 19, 5, 3, 4);
			cornerShot(ctx, s, "61_hip_roof_from_above", 5, 16, 18, 5, 4, 4);
			cornerShot(ctx, s, "62_valley_l_house", 22, 18, 22, 28, 5, 7);
			cornerShot(ctx, s, "63_valley_closeup", 34, 10, 13, 29, 6, 6);
			cornerShot(ctx, s, "64_pyramid_tower", 54, 12, 18, 44.5, 9, 4.5);
			cornerShot(ctx, s, "65_metal_and_thatch_hips", 66, 10, 22, 66, 3, 4);
			cornerShot(ctx, s, "66_hip_closeup", 13, 6, 9, 9, 4, 3);
			cornerShot(ctx, s, "67_corner_roofs_overview", 38, 20, 34, 38, 0, 6);
		}
	}
}*/
/*?}*/
