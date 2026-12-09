package net.alternateearth.roofworks.devtest;

// Entry point for `take.py icon`: the mod/Modrinth icon, a cottage on a grass island in front of a
// magenta backdrop that take.py keys out.
// Copied into src/ by tools/screenshots/take.py for one run only; see tools/screenshots/README.md.
/*? if fabric && >=26.2 {*/
/*import net.alternateearth.roofworks.registry.RoofMaterial;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CloudStatus;

import java.util.Set;

public class IconShot extends Showcase {
	static final int OX = 1000, OZ = 1000;

	void island() {
		fill(OX - 2, B - 1, OZ - 2, OX + 8, B - 1, OZ + 7, "minecraft:grass_block");
		fill(OX - 1, B - 2, OZ - 1, OX + 7, B - 2, OZ + 6, "minecraft:dirt");
		fill(OX, B - 3, OZ, OX + 6, B - 3, OZ + 5, "minecraft:dirt");
		fill(OX + 1, B - 4, OZ + 1, OX + 5, B - 4, OZ + 4, "minecraft:stone");
		set(OX + 2, B - 5, OZ + 2, "minecraft:stone"); set(OX + 3, B - 5, OZ + 3, "minecraft:stone");
	}

	void cottage(RoofMaterial... bands) {
		int x0 = OX, x1 = OX + 6, z0 = OZ, z1 = OZ + 5;
		String wall = "minecraft:white_terracotta";
		box(x0, z0, x1, z1, B, 3, wall);
		corners(x0, z0, x1, z1, B, 3, "minecraft:stripped_oak_log");
		set(x0 + 1, B + 1, z1, "minecraft:glass_pane"); set(x1 - 1, B + 1, z1, "minecraft:glass_pane");
		door(x0 + 3, B, z1, "spruce", "south");
		set(x1, B + 1, z0 + 2, "minecraft:glass_pane"); set(x1, B + 1, z0 + 3, "minecraft:glass_pane");
		Gable[] g = new Gable[bands.length];
		int len = (x1 + 1) - (x0 - 1) + 1;
		for (int i = 0; i < bands.length; i++) {
			int a = x0 - 1 + i * len / bands.length, b = x0 - 1 + (i + 1) * len / bands.length - 1;
			g[i] = new Gable(bands[i], true, x0 - 1, x1 + 1, z0 - 1, z1 + 1, B + 3, a, b, Integer.MIN_VALUE, Integer.MAX_VALUE,
					x0, x1, z0, z1, Set.of(x0, x1), wall);
		}
		roofs(g);
		fill(x0 + 1, B + 3, z0 + 1, x0 + 1, B + 7, z0 + 1, "minecraft:bricks");
		set(x0 + 5, B, z1 + 1, "minecraft:poppy");
		set(x0 + 1, B, z1 + 1, "minecraft:dandelion");
		set(x1 + 1, B, z0 + 1, "minecraft:short_grass");
		set(x0 - 1, B, z0 + 4, "minecraft:cornflower");
	}

	@Override
	public void runTest(ClientGameTestContext ctx) {
		ctx.getInput().resizeWindow(1200, 1200);
		ctx.runOnClient(mc -> {
			mc.options.fov().set(30);
			mc.options.renderDistance().set(12);
			mc.options.cloudStatus().set(CloudStatus.OFF);
		});
		try (TestSingleplayerContext sp = ctx.worldBuilder().setUseConsistentSettings(true).create()) {
			TestServerContext s = sp.getServer();
			B = 200;
			s.runCommand("gamemode spectator @a");
			s.runCommand("time set 5000");
			s.runCommand("weather clear");
			s.runCommand("forceload add " + (OX - 64) + " " + (OZ - 64) + " " + (OX + 64) + " " + (OZ + 64));
			ctx.waitTicks(100);
			String key = "minecraft:magenta_concrete";
			fill(OX - 60, B - 14, OZ - 60, OX + 40, B - 14, OZ + 40, key);
			fill(OX - 30, B - 14, OZ - 60, OX - 30, B + 50, OZ + 40, key);
			fill(OX - 60, B - 14, OZ - 30, OX + 40, B + 50, OZ - 30, key);
			flush(s);
			ctx.getInput().pressKey(o -> o.keyToggleGui);

			RoofMaterial[][] variants = {
					{RoofMaterial.TERRACOTTA_ROOF_TILES, RoofMaterial.SLATE_ROOF_TILES, RoofMaterial.VERDIGRIS_DIAMOND_SHINGLES},
			};
			String[] names = {"icon"};
			for (int v = 0; v < variants.length; v++) {
				fill(OX - 3, B - 6, OZ - 3, OX + 9, B + 10, OZ + 9, "air");
				island();
				cottage(variants[v]);
				flush(s);
				// target the middle of the cottage, look from front-right and above
				double tx = OX + 3.5, ty = 1.5, tz = OZ + 3;
				double dist = 30, yaw = Math.toRadians(40), pitch = Math.toRadians(30);
				double ex = tx + dist * Math.cos(pitch) * Math.sin(yaw);
				double ez = tz + dist * Math.cos(pitch) * Math.cos(yaw);
				double ey = ty + dist * Math.sin(pitch);
				shot(ctx, s, names[v], ex, ey, ez, tx, ty, tz);
			}
		}
	}
}*/
/*?}*/
