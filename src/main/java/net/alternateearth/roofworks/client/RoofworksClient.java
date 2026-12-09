package net.alternateearth.roofworks.client;

// Client-only setup: swaps every slope block state's baked JSON model for one that draws the true
// slope geometry (SlopeBakedModel before 1.21.11, SlopeBlockStateModel from 1.21.11).
// Fabric: the "client" entrypoint in fabric.mod.json. Forge/NeoForge: Roofworks registers
// onModifyBakingResult on the mod event bus, on the client only.
//
// One flat block per loader and version range (see AGENTS.md: markers must not nest inside a block
// that is disabled in the source).

import net.alternateearth.roofworks.Roofworks;
import net.alternateearth.roofworks.registry.ModBlocks;
import net.alternateearth.roofworks.registry.ModRoofSlopeBlock;
import net.alternateearth.roofworks.registry.RoofMaterial;
/*? if fabric {*/
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
/*?}*/
/*? if forge {*/
/*import net.minecraftforge.client.event.ModelEvent;*/
/*?}*/
/*? if neoforge {*/
/*import net.neoforged.neoforge.client.event.ModelEvent;*/
/*?}*/
/*? if <1.21.11 {*/
import net.minecraft.client.util.ModelIdentifier;
/*?}*/

/*? if fabric && <1.21 {*/
public class RoofworksClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Before 26.2 a block's render layer is registered, not read from its texture: glass is translucent.
        ModBlocks.RoofBlockSet g = ModBlocks.get(RoofMaterial.GLASS_ROOF_TILES);
        net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap.INSTANCE.putBlocks(
                net.minecraft.client.render.RenderLayer.getTranslucent(), g.full(), g.stairs(), g.slab(), g.slope());
        ModelLoadingPlugin.register(plugin -> plugin.modifyModelAfterBake().register((model, context) ->
                model != null && context.id() instanceof ModelIdentifier id
                        && isSlope(id.getNamespace(), id.getPath(), id.getVariant())
                        ? new SlopeBakedModel(model) : model));
    }
/*?}*/
/*? if fabric && >=1.21 && <1.21.11 {*/
/*public class RoofworksClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModBlocks.RoofBlockSet g = ModBlocks.get(RoofMaterial.GLASS_ROOF_TILES);
        net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap.INSTANCE.putBlocks(
                net.minecraft.client.render.RenderLayer.getTranslucent(), g.full(), g.stairs(), g.slab(), g.slope());
        ModelLoadingPlugin.register(plugin -> plugin.modifyModelAfterBake().register((model, context) -> {
            ModelIdentifier id = context.topLevelId();
            return model != null && id != null && isSlope(id.id().getNamespace(), id.id().getPath(), id.variant())
                    ? new SlopeBakedModel(model) : model;
        }));
    }*/
/*?}*/
/*? if fabric && >=1.21.11 && <26.2 {*/
/*public class RoofworksClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModBlocks.RoofBlockSet g = ModBlocks.get(RoofMaterial.GLASS_ROOF_TILES);
        net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap.putBlocks(
                net.minecraft.client.render.BlockRenderLayer.TRANSLUCENT, g.full(), g.stairs(), g.slab(), g.slope());
        ModelLoadingPlugin.register(plugin -> plugin.modifyBlockModelAfterBake().register((model, context) ->
                context.state().getBlock() instanceof ModRoofSlopeBlock
                        ? new SlopeBlockStateModel(model, context.state()) : model));
    }*/
/*?}*/
/*? if fabric && >=26.2 {*/
/*public class RoofworksClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // 26.2 reads the render layer from the texture: glass needs no registration.
        ModelLoadingPlugin.register(plugin -> plugin.modifyBlockModelAfterBake().register((model, context) ->
                context.state().getBlock() instanceof ModRoofSlopeBlock
                        ? new SlopeBlockStateModel(model, context.state()) : model));
    }*/
/*?}*/
/*? if forge {*/
/*public class RoofworksClient {
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        event.getModels().replaceAll((id, model) ->
                id instanceof ModelIdentifier mi && isSlope(mi.getNamespace(), mi.getPath(), mi.getVariant())
                        ? new SlopeBakedModel(model) : model);
    }*/
/*?}*/
/*? if neoforge && <1.21.11 {*/
/*public class RoofworksClient {
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        event.getModels().replaceAll((id, model) ->
                isSlope(id.id().getNamespace(), id.id().getPath(), id.variant()) ? new SlopeBakedModel(model) : model);
    }*/
/*?}*/
/*? if neoforge && >=1.21.11 {*/
/*public class RoofworksClient {
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        event.getBakingResult().blockStateModels().replaceAll((state, model) ->
                state.getBlock() instanceof ModRoofSlopeBlock ? new SlopeBlockStateModel(model, state) : model);
    }*/
/*?}*/

    // A placed slope's model (not its item model): roofworks:<anything>_slope with a block-state variant.
    static boolean isSlope(String namespace, String path, String variant) {
        return Roofworks.MOD_ID.equals(namespace) && path.endsWith("_slope") && !"inventory".equals(variant);
    }
}
