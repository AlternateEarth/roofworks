package net.alternateearth.roofworks.registry;

/*? if <26.2 {*/
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
/*?} else {*/
/*import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;*/
/*?}*/

import java.util.function.Supplier;

/**
 * Every roof texture this mod ships. Each material produces four blocks - the full block, a
 * slab, stairs and a slope - registered by {@link ModBlocks}.
 *
 * <p>Adding a material: add a constant here, then add the matching entry to
 * {@code MATERIALS} in {@code tools/generate_assets.py} (which owns the texture, every
 * model/blockstate, the recipes, loot tables, tags and lang entries) and re-run it. The
 * generator refuses to run if the two lists disagree.
 */
public enum RoofMaterial {
	TERRACOTTA_ROOF_TILES("terracotta_roof_tiles", "terracotta_roof_tile", () -> Blocks.TERRACOTTA, Fire.NONE),
	RED_CLAY_ROOF_TILES("red_clay_roof_tiles", "red_clay_roof_tile", RoofMaterial::redTerracotta, Fire.NONE),
	SLATE_ROOF_TILES("slate_roof_tiles", "slate_roof_tile", () -> Blocks.DEEPSLATE_TILES, Fire.NONE),
	FISH_SCALE_SHINGLES("fish_scale_shingles", "fish_scale_shingle", () -> Blocks.DEEPSLATE_TILES, Fire.NONE),
	CEDAR_SHINGLES("cedar_shingles", "cedar_shingle", () -> Blocks.SPRUCE_PLANKS, Fire.WOOD),
	ASPHALT_SHINGLES("asphalt_shingles", "asphalt_shingle", RoofMaterial::grayTerracotta, Fire.NONE),
	RED_ASPHALT_SHINGLES("red_asphalt_shingles", "red_asphalt_shingle", RoofMaterial::redTerracotta, Fire.NONE),
	GREEN_ASPHALT_SHINGLES("green_asphalt_shingles", "green_asphalt_shingle", RoofMaterial::greenTerracotta, Fire.NONE),
	BLUE_ASPHALT_SHINGLES("blue_asphalt_shingles", "blue_asphalt_shingle", RoofMaterial::blueTerracotta, Fire.NONE),
	VERDIGRIS_DIAMOND_SHINGLES("verdigris_diamond_shingles", "verdigris_diamond_shingle", RoofMaterial::waxedOxidizedCopper, Fire.NONE),
	THATCH("thatch", "thatch", () -> Blocks.HAY_BLOCK, Fire.HAY),
	WEATHERED_THATCH("weathered_thatch", "weathered_thatch", () -> Blocks.HAY_BLOCK, Fire.HAY),
	METAL_ROOFING("metal_roofing", "metal_roofing", () -> Blocks.IRON_BLOCK, Fire.NONE),
	RED_METAL_ROOFING("red_metal_roofing", "red_metal_roofing", () -> Blocks.IRON_BLOCK, Fire.NONE),
	GREEN_METAL_ROOFING("green_metal_roofing", "green_metal_roofing", () -> Blocks.IRON_BLOCK, Fire.NONE),
	CHARCOAL_METAL_ROOFING("charcoal_metal_roofing", "charcoal_metal_roofing", () -> Blocks.IRON_BLOCK, Fire.NONE),
	BLUE_METAL_ROOFING("blue_metal_roofing", "blue_metal_roofing", () -> Blocks.IRON_BLOCK, Fire.NONE),
	CORRUGATED_IRON("corrugated_iron", "corrugated_iron", () -> Blocks.IRON_BLOCK, Fire.NONE),
	RUSTY_CORRUGATED_IRON("rusty_corrugated_iron", "rusty_corrugated_iron", () -> Blocks.IRON_BLOCK, Fire.NONE),
	GLASS_ROOF_TILES("glass_roof_tiles", "glass_roof_tile", () -> Blocks.GLASS, Fire.NONE);

	/**
	 * How readily a material catches fire and burns away. The odds are vanilla's own, passed to
	 * Fabric's FlammableBlockRegistry and returned from Forge/NeoForge's flammability hooks.
	 */
	public enum Fire {
		NONE(0, 0),
		/** Like vanilla planks. */
		WOOD(5, 20),
		/** Like a vanilla hay bale: catches very easily. */
		HAY(60, 20);

		final int burnChance;
		final int spreadChance;

		Fire(int burnChance, int spreadChance) {
			this.burnChance = burnChance;
			this.spreadChance = spreadChance;
		}
	}

	private final String blockId;
	private final String stem;
	private final Supplier<Block> propertiesSource;
	private final Fire fire;

	RoofMaterial(String blockId, String stem, Supplier<Block> propertiesSource, Fire fire) {
		this.blockId = blockId;
		this.stem = stem;
		this.propertiesSource = propertiesSource;
		this.fire = fire;
	}

	/** Registry path of the full block, e.g. {@code terracotta_roof_tiles}. */
	public String blockId() {
		return blockId;
	}

	public String slabId() {
		return stem + "_slab";
	}

	public String stairsId() {
		return stem + "_stairs";
	}

	public String slopeId() {
		return stem + "_slope";
	}

	/**
	 * The vanilla block whose hardness, sound, map colour and tool requirement this material
	 * copies (thatch copies the hay bale, the metals the iron block). A supplier, because enum constants initialise before vanilla's {@code Blocks}
	 * is guaranteed to be ready on Forge/NeoForge.
	 */
	public Block propertiesSource() {
		return propertiesSource.get();
	}

	/** See-through: gets the glass block and slope classes, which hide faces only where not needed. */
	public boolean glass() {
		return this == GLASS_ROOF_TILES;
	}

	public boolean flammable() {
		return fire != Fire.NONE;
	}

	public int burnChance() {
		return fire.burnChance;
	}

	public int spreadChance() {
		return fire.spreadChance;
	}

	// 26.2 folded the sixteen dyed terracottas into a ColorCollection and the copper family into a
	// WeatheringCopperCollection, so these lookups differ by version.
	/*? if <26.2 {*/
	private static Block redTerracotta() { return Blocks.RED_TERRACOTTA; }
	private static Block grayTerracotta() { return Blocks.GRAY_TERRACOTTA; }
	private static Block greenTerracotta() { return Blocks.GREEN_TERRACOTTA; }
	private static Block blueTerracotta() { return Blocks.BLUE_TERRACOTTA; }
	private static Block waxedOxidizedCopper() { return Blocks.WAXED_OXIDIZED_COPPER; }
	/*?} else {*/
	/*private static Block redTerracotta() { return Blocks.DYED_TERRACOTTA.red(); }
	private static Block grayTerracotta() { return Blocks.DYED_TERRACOTTA.gray(); }
	private static Block greenTerracotta() { return Blocks.DYED_TERRACOTTA.green(); }
	private static Block blueTerracotta() { return Blocks.DYED_TERRACOTTA.blue(); }
	private static Block waxedOxidizedCopper() { return Blocks.COPPER_BLOCK.waxed().oxidized(); }*/
	/*?}*/
}
