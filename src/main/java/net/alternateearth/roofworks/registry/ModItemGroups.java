package net.alternateearth.roofworks.registry;

import net.alternateearth.roofworks.Roofworks;
/*? if fabric && <26.2 {*/
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
/*?}*/
/*? if fabric && >=26.2 {*/
/*import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
*/
/*?}*/
/*? if <26.2 {*/
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
/*?} else {*/
/*import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
*/
/*?}*/
/*? if forge {*/
/*import net.minecraftforge.registries.RegisterEvent;
*/
/*?}*/
/*? if neoforge {*/
/*import net.neoforged.neoforge.registries.RegisterEvent;
*/
/*?}*/

/**
 * The mod's own creative inventory tab, holding every roof block grouped by material.
 */
public final class ModItemGroups {

	/*? if <26.2 {*/
	public static final RegistryKey<ItemGroup> ROOF_SHINGLES_GROUP = RegistryKey.of(
			RegistryKeys.ITEM_GROUP, ModBlocks.id("roof_shingles"));
	/*?} else {*/
	/*public static final ResourceKey<CreativeModeTab> ROOF_SHINGLES_GROUP = ResourceKey.create(
			Registries.CREATIVE_MODE_TAB, ModBlocks.id("roof_shingles"));*/
	/*?}*/

	private static final String TITLE_KEY = "itemGroup." + Roofworks.MOD_ID + ".main";

	private ModItemGroups() { }

	/** Fabric-only: registers directly. Forge/NeoForge instead use {@link #onRegisterCreativeTab}. */
	public static void register() {
		/*? if fabric && <26.2 {*/
		Registry.register(
			Registries.ITEM_GROUP,
			ROOF_SHINGLES_GROUP,
			FabricItemGroup.builder()
				.icon(ModItemGroups::icon)
				.displayName(Text.translatable(TITLE_KEY))
				.entries((displayContext, entries) -> ModBlocks.forEachBlock((name, block) -> entries.add(block)))
				.build());
		/*?}*/
		/*? if fabric && >=26.2 {*/
		/*Registry.register(
			BuiltInRegistries.CREATIVE_MODE_TAB,
			ROOF_SHINGLES_GROUP,
			FabricCreativeModeTab.builder()
				.icon(ModItemGroups::icon)
				.title(Component.translatable(TITLE_KEY))
				.displayItems((displayContext, entries) -> ModBlocks.forEachBlock((name, block) -> entries.accept(block)))
				.build());*/
		/*?}*/
	}

	private static ItemStack icon() {
		return new ItemStack(ModBlocks.get(RoofMaterial.TERRACOTTA_ROOF_TILES).slope());
	}

	/*? if forgeLike && <26.2 {*/
	/*public static void onRegisterCreativeTab(RegisterEvent event) {
		event.register(RegistryKeys.ITEM_GROUP, helper -> {
			ItemGroup group = ItemGroup.create(ItemGroup.Row.TOP, 0)
					.icon(ModItemGroups::icon)
					.displayName(Text.translatable(TITLE_KEY))
					.entries((displayContext, entries) -> ModBlocks.forEachBlock((name, block) -> entries.add(block)))
					.build();
			helper.register(ROOF_SHINGLES_GROUP.getValue(), group);
		});
	}*/
	/*?}*/
	/*? if neoforge && >=26.2 {*/
	/*public static void onRegisterCreativeTab(RegisterEvent event) {
		event.register(Registries.CREATIVE_MODE_TAB, helper -> {
			CreativeModeTab group = new CreativeModeTab.Builder(CreativeModeTab.Row.TOP, 0)
					.icon(ModItemGroups::icon)
					.title(Component.translatable(TITLE_KEY))
					.displayItems((displayContext, entries) -> ModBlocks.forEachBlock((name, block) -> entries.accept(block)))
					.build();
			helper.register(ROOF_SHINGLES_GROUP.identifier(), group);
		});
	}*/
	/*?}*/
}
