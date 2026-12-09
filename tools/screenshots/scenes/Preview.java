package net.alternateearth.roofworks.devtest;

// The farmstead scene (thatch, metal roofing, corrugated iron).
// Copied into src/ by tools/screenshots/take.py for one run only; see tools/screenshots/README.md.
/*? if fabric && >=26.2 {*/
/*import net.alternateearth.roofworks.registry.RoofMaterial;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CloudStatus;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Set;

import static net.alternateearth.roofworks.registry.RoofMaterial.*;

public class Preview extends Showcase {
	static final int ANY_LO = Integer.MIN_VALUE, ANY_HI = Integer.MAX_VALUE;

	void farm() {
		int y = B;
		fill(-6, y - 1, 10, 84, y - 1, 12, "minecraft:dirt_path");

		// thatched cottage
		String plaster = "minecraft:white_terracotta";
		box(0, 0, 8, 5, y, 3, plaster);
		corners(0, 0, 8, 5, y, 3, "minecraft:dark_oak_log");
		fill(0, y + 2, 5, 8, y + 2, 5, "minecraft:dark_oak_log[axis=x]");
		windowsX(1, 7, 5, y + 1, 2, "minecraft:glass_pane");
		set(4, y + 1, 5, plaster);
		door(4, y, 5, "dark_oak", "south");
		roofs(gable(THATCH, true, 0, 8, 0, 5, y + 3, plaster));
		fill(7, y + 3, 2, 7, y + 8, 2, "minecraft:cobblestone");
		// weathered thatch outbuilding
		box(12, 1, 16, 5, y, 3, "minecraft:cobblestone");
		door(14, y, 5, "spruce", "south");
		roofs(gable(WEATHERED_THATCH, false, 12, 16, 1, 5, y + 3, "minecraft:cobblestone"));

		// barn (red metal) with a galvanized corrugated lean-to
		String wood = "minecraft:spruce_planks";
		box(22, -4, 30, 8, y, 7, wood);
		corners(22, -4, 30, 8, y, 7, "minecraft:stripped_spruce_log");
		fill(25, y, 8, 27, y + 3, 8, "air");
		fill(24, y + 4, 8, 28, y + 4, 8, "minecraft:stripped_spruce_log[axis=x]");
		set(26, y + 7, 8, "minecraft:spruce_trapdoor[facing=south,open=true]");
		box(30, -2, 34, 6, y, 3, wood);
		fill(34, y, 1, 34, y + 1, 3, "air");
		roofs(gable(RED_METAL_ROOFING, false, 22, 30, -4, 8, y + 7, wood),
				new Gable(CORRUGATED_IRON, false, 26, 35, -3, 7, y + 3, 31, ANY_HI, ANY_LO, ANY_HI,
						31, 34, -2, 6, Set.of(-2, 6), wood));
		for (int[] h : new int[][]{{19, 9}, {20, 9}, {19, 8}, {32, 8}}) set(h[0], y, h[1], "minecraft:hay_block");
		set(19, y + 1, 9, "minecraft:hay_block");

		// machine shed: steel standing seam, open front
		box(40, -2, 48, 6, y, 4, "minecraft:oak_planks");
		fill(41, y, 6, 47, y + 2, 6, "air");
		for (int x : new int[]{44}) fill(x, y, 6, x, y + 2, 6, "minecraft:oak_log");
		roofs(gable(METAL_ROOFING, true, 40, 48, -2, 6, y + 4, "minecraft:oak_planks"));

		// rusty corrugated shed
		box(52, 1, 56, 5, y, 3, "minecraft:mossy_cobblestone");
		corners(52, 1, 56, 5, y, 3, "minecraft:cobblestone");
		door(54, y, 5, "oak", "south");
		roofs(gable(RUSTY_CORRUGATED_IRON, false, 52, 56, 1, 5, y + 3, "minecraft:mossy_cobblestone"));

		// modern house: charcoal metal; green metal pavilion
		String white = "minecraft:white_concrete";
		box(60, -3, 70, 5, y, 4, white);
		fill(61, y + 1, 5, 69, y + 2, 5, "minecraft:glass_pane");
		set(65, y + 1, 5, white); set(65, y + 2, 5, white);
		door(65, y, 5, "spruce", "south");
		fill(70, y + 1, -2, 70, y + 2, 4, "minecraft:glass_pane");
		roofs(gable(CHARCOAL_METAL_ROOFING, true, 60, 70, -3, 5, y + 4, white));
		for (int[] p : new int[][]{{74, 0}, {80, 0}, {74, 6}, {80, 6}}) fill(p[0], y, p[1], p[0], y + 2, p[1], "minecraft:dark_oak_fence");
		fill(74, y - 1, 0, 80, y - 1, 6, "minecraft:smooth_stone");
		roofs(new Gable(GREEN_METAL_ROOFING, true, 73, 81, -1, 7, y + 3, ANY_LO, ANY_HI, ANY_LO, ANY_HI,
				74, 80, 0, 6, Set.of(), "minecraft:air"));

		// blue metal garden shed
		box(85, 0, 89, 4, y, 3, "minecraft:birch_planks");
		door(87, y, 4, "birch", "south");
		roofs(gable(BLUE_METAL_ROOFING, false, 85, 89, 0, 4, y + 3, "minecraft:birch_planks"));

		for (int[] t : new int[][]{{-6, -4}, {10, -6}, {18, -8}, {37, -8}, {50, -6}, {58, -8}, {84, -4}, {20, 18}, {70, 18}})
			tree(t[0] % 3 == 0 ? "birch" : "fancy_oak", t[0], t[1]);
		for (int x = -4; x <= 82; x += 3) {
			set(x, y, 9, (x / 3) % 3 == 0 ? "minecraft:poppy" : (x / 3) % 3 == 1 ? "minecraft:short_grass" : "minecraft:dandelion");
			set(x + 1, y, 13, (x / 3) % 2 == 0 ? "minecraft:short_grass" : "minecraft:oxeye_daisy");
		}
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
			s.runCommand("forceload add 185 -70 230 10");
			ctx.waitTicks(80);
			farm();
			flush(s);
			ctx.getInput().pressKey(o -> o.keyToggleGui);
			ctx.waitTicks(40);

			RoofMaterial[] news = {THATCH, WEATHERED_THATCH, METAL_ROOFING, RED_METAL_ROOFING, GREEN_METAL_ROOFING,
					CHARCOAL_METAL_ROOFING, BLUE_METAL_ROOFING, CORRUGATED_IRON, RUSTY_CORRUGATED_IRON};
			for (int i = 0; i < news.length; i++) {
				materialScene(news[i], 200, 0);
				flush(s);
				shot(ctx, s, String.format("p%02d_%s", i + 1, news[i].blockId()), 197.5, 5, 7.5, 203.5, 1.8, -2.5);
				s.runCommand("fill 195 " + B + " -15 215 " + (B + 12) + " 5 air");
			}
			// large test roofs, to judge how continuous each texture looks
			RoofMaterial[] big = {THATCH, WEATHERED_THATCH, CORRUGATED_IRON, RUSTY_CORRUGATED_IRON, RED_METAL_ROOFING};
			for (int i = 0; i < big.length; i++) {
				roofs(gable(big[i], true, 200, 215, -60, -49, B, "minecraft:stone"));
				flush(s);
				shot(ctx, s, String.format("p3%d_big_%s", i, big[i].blockId()), 196, 10, -36, 207.5, 2, -54.5);
				s.runCommand("fill 195 " + B + " -65 220 " + (B + 10) + " -44 air");
			}
			shot(ctx, s, "p20_farm_overview", 40, 22, 42, 40, 0, 2);
			shot(ctx, s, "p21_thatched_cottages", 14, 6, 17, 6, 3, 2);
			shot(ctx, s, "p22_barn_and_lean_to", 40, 9, 22, 27, 5, 2);
			shot(ctx, s, "p23_machine_and_rusty_shed", 58, 7, 18, 48, 3, 2);
			shot(ctx, s, "p24_modern_and_pavilion", 82, 8, 20, 74, 3, 1);
			shot(ctx, s, "p25_barn_close", 36, 12, 4, 30, 8, 2);
		}
	}
}*/
/*?}*/
