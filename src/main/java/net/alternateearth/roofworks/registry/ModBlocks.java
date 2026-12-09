package net.alternateearth.roofworks.registry;

import net.alternateearth.roofworks.Roofworks;
/*? if <26.2 {*/
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
/*?} else {*/
/*import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
*/
/*?}*/
/*? if forge {*/
/*import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
*/
/*?}*/
/*? if neoforge {*/
/*import net.neoforged.neoforge.registries.RegisterEvent;
*/
/*?}*/
/*? if fabric {*/
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
/*?}*/

import java.util.EnumMap;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Builds and registers the four blocks (full, slab, stairs, slope) for every {@link RoofMaterial}.
 *
 * <p>Blocks are created lazily, on first registration, rather than in static fields: that keeps
 * construction inside Forge/NeoForge's {@code RegisterEvent} and avoids touching vanilla's
 * {@code Blocks} before it is ready.
 */
public final class ModBlocks {

    /** The four blocks one roof material produces. */
    public record RoofBlockSet(Block full, Block slab, Block stairs, Block slope) { }

    private static final Map<RoofMaterial, RoofBlockSet> BLOCKS = new EnumMap<>(RoofMaterial.class);

    private ModBlocks() { }

    public static RoofBlockSet get(RoofMaterial material) {
        createAll();
        return BLOCKS.get(material);
    }

    /**
     * Visits every (registry path, block) pair this mod registers, grouped by material in the
     * order full, stairs, slab, slope - also the creative-tab order.
     */
    public static void forEachBlock(BiConsumer<String, Block> consumer) {
        createAll();
        for (RoofMaterial material : RoofMaterial.values()) {
            RoofBlockSet set = BLOCKS.get(material);
            consumer.accept(material.blockId(), set.full());
            consumer.accept(material.stairsId(), set.stairs());
            consumer.accept(material.slabId(), set.slab());
            consumer.accept(material.slopeId(), set.slope());
        }
    }

    private static synchronized void createAll() {
        if (!BLOCKS.isEmpty()) {
            return;
        }
        for (RoofMaterial material : RoofMaterial.values()) {
            int burn = material.burnChance();
            int spread = material.spreadChance();
            Block full = material.glass()
                    ? new ModGlassBlock(settings(material.propertiesSource(), material.blockId()), burn, spread)
                    : new ModRoofBlock(settings(material.propertiesSource(), material.blockId()), burn, spread);
            Block stairs = new ModRoofStairsBlock(defaultState(full), settings(full, material.stairsId()), burn, spread);
            Block slab = new ModRoofSlabBlock(settings(full, material.slabId()), burn, spread);
            Block slope = material.glass()
                    ? new ModGlassSlopeBlock(settings(full, material.slopeId()), burn, spread)
                    : new ModRoofSlopeBlock(settings(full, material.slopeId()), burn, spread);
            BLOCKS.put(material, new RoofBlockSet(full, slab, stairs, slope));
        }
    }

    /*? if <26.2 {*/
    public static Identifier id(String name) {
        return Identifier.of(Roofworks.MOD_ID, name);
    }

    private static net.minecraft.block.BlockState defaultState(Block block) {
        return block.getDefaultState();
    }

    // 1.21.11+ requires the registry key on the settings before construction (NPE otherwise).
    private static AbstractBlock.Settings settings(Block copyFrom, String name) {
        return AbstractBlock.Settings.copy(copyFrom)
                /*? if >=1.21.11 {*/
                /*.registryKey(RegistryKey.of(RegistryKeys.BLOCK, id(name)))*/
                /*?}*/
                ;
    }

    private static Item blockItem(Block block, String name) {
        return new BlockItem(block, new Item.Settings()
                /*? if >=1.21.11 {*/
                /*.registryKey(RegistryKey.of(RegistryKeys.ITEM, id(name)))
                // 1.21.11 changed the item translation key default from block-prefixed to
                // item-prefixed; request block-prefixed explicitly or names show raw keys.
                .useBlockPrefixedTranslationKey()*/
                /*?}*/
        );
    }
    /*?} else {*/
    /*public static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(Roofworks.MOD_ID, name);
    }

    private static net.minecraft.world.level.block.state.BlockState defaultState(Block block) {
        return block.defaultBlockState();
    }

    private static BlockBehaviour.Properties settings(Block copyFrom, String name) {
        return BlockBehaviour.Properties.ofFullCopy(copyFrom).setId(ResourceKey.create(Registries.BLOCK, id(name)));
    }

    // 26.2: useBlockPrefixedTranslationKey() was renamed useBlockDescriptionPrefix(), same behavior.
    private static Item blockItem(Block block, String name) {
        return new BlockItem(block, new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, id(name)))
                .useBlockDescriptionPrefix());
    }
    */
    /*?}*/

    /** Fabric-only: registers directly. Forge/NeoForge instead use {@link #onRegister}, deferred to their RegisterEvent. */
    public static void register() {
        /*? if fabric {*/
        Roofworks.LOGGER.info("Registering Blocks for " + Roofworks.MOD_ID);

        forEachBlock((name, block) -> {
            /*? if <26.2 {*/
            Registry.register(Registries.BLOCK, id(name), block);
            Registry.register(Registries.ITEM, id(name), blockItem(block, name));
            /*?} else {*/
            /*Registry.register(BuiltInRegistries.BLOCK, id(name), block);
            Registry.register(BuiltInRegistries.ITEM, id(name), blockItem(block, name));*/
            /*?}*/
        });

        for (RoofMaterial material : RoofMaterial.values()) {
            if (material.flammable()) {
                RoofBlockSet set = BLOCKS.get(material);
                for (Block block : new Block[]{set.full(), set.stairs(), set.slab(), set.slope()}) {
                    FlammableBlockRegistry.getDefaultInstance().add(block, material.burnChance(), material.spreadChance());
                }
            }
        }

        Roofworks.LOGGER.info("Finished registering Blocks for " + Roofworks.MOD_ID);
        /*?}*/
    }

    // Flat, mutually-exclusive loader/version blocks rather than nesting a version marker inside
    // an already-disabled comment block - see AGENTS.md's Stonecutter nesting gotcha.
    /*? if forge {*/
    /*public static void onRegister(RegisterEvent event) {
        event.register(ForgeRegistries.Keys.BLOCKS, helper -> forEachBlock((name, block) -> helper.register(id(name), block)));
        event.register(ForgeRegistries.Keys.ITEMS, helper -> forEachBlock((name, block) -> helper.register(id(name), blockItem(block, name))));
    }*/
    /*?}*/
    /*? if neoforge && <26.2 {*/
    /*public static void onRegister(RegisterEvent event) {
        event.register(RegistryKeys.BLOCK, helper -> forEachBlock((name, block) -> helper.register(id(name), block)));
        event.register(RegistryKeys.ITEM, helper -> forEachBlock((name, block) -> helper.register(id(name), blockItem(block, name))));
    }*/
    /*?}*/
    /*? if neoforge && >=26.2 {*/
    /*public static void onRegister(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> forEachBlock((name, block) -> helper.register(id(name), block)));
        event.register(Registries.ITEM, helper -> forEachBlock((name, block) -> helper.register(id(name), blockItem(block, name))));
    }*/
    /*?}*/
}
