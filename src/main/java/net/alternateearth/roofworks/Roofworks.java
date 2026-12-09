package net.alternateearth.roofworks;

import net.alternateearth.roofworks.registry.ModBlocks;
import net.alternateearth.roofworks.registry.ModItemGroups;
/*? if fabric {*/
import net.fabricmc.api.ModInitializer;
/*?}*/
/*? if forge {*/
/*import net.alternateearth.roofworks.client.RoofworksClient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
*/
/*?}*/
/*? if neoforge {*/
/*import net.alternateearth.roofworks.client.RoofworksClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
*/
/*?}*/
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main (common) entrypoint, running on both client and dedicated server. Registration timing
 * differs by loader (Fabric registers directly, Forge/NeoForge defer to RegisterEvent), so the
 * loader bodies aren't shared.
 *
 * <p>The client side only swaps the slopes' baked models for ones drawing true slope geometry
 * ({@code client/RoofworksClient}): Fabric through its "client" entrypoint, Forge/NeoForge through
 * a model event registered here on the client only.
 */
/*? if forgeLike {*/
/*@Mod(Roofworks.MOD_ID)*/
/*?}*/
/*? if fabric {*/
public class Roofworks implements ModInitializer {
/*?}*/
/*? if forgeLike {*/
/*public class Roofworks {*/
/*?}*/

	/** Must match the "id" field in fabric.mod.json / mods.toml. */
	public static final String MOD_ID = "roofworks";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/*? if forge {*/
	/*public Roofworks() {
		LOGGER.info("Initializing Roofworks...");

		var modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
		modEventBus.addListener(ModBlocks::onRegister);
		modEventBus.addListener(ModItemGroups::onRegisterCreativeTab);
		if (FMLEnvironment.dist == Dist.CLIENT) {
			modEventBus.addListener(RoofworksClient::onModifyBakingResult);
		}

		LOGGER.info("Roofworks has loaded!");
	}*/
	/*?}*/

	/*? if neoforge {*/
	/*public Roofworks(IEventBus modEventBus, Dist dist) {
		LOGGER.info("Initializing Roofworks...");

		modEventBus.addListener(ModBlocks::onRegister);
		modEventBus.addListener(ModItemGroups::onRegisterCreativeTab);
		if (dist.isClient()) {
			modEventBus.addListener(RoofworksClient::onModifyBakingResult);
		}

		LOGGER.info("Roofworks has loaded!");
	}*/
	/*?}*/

	/*? if fabric {*/
	@Override
	public void onInitialize() {
		LOGGER.info("Initializing Roofworks...");

		ModBlocks.register();
		ModItemGroups.register();

		LOGGER.info("Roofworks has loaded!");
	}
	/*?}*/
}
