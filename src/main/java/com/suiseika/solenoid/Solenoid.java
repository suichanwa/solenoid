package com.suiseika.solenoid;

import com.suiseika.solenoid.energy.EmfBlocks;
import com.suiseika.solenoid.recipe.SolenoidRecipes;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

public class Solenoid implements ModInitializer {
    public static final String MODID = "solenoid";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static CreativeModeTab SOLENOID_TAB;

    @Override
    public void onInitialize() {
        Config.load();

        SolenoidDataComponents.register();
        MagnetiteBlocks.register();
        MagnetiteItems.register();
        OreProcessingItems.register();
        MagnetometerItems.register();
        EmfBlocks.register();
        SolenoidMenus.register();
        SolenoidRecipes.register();

        SOLENOID_TAB = Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                SolenoidRegistry.id("solenoid_tab"),
                FabricCreativeModeTab.builder()
                        .title(Component.translatable("itemGroup.solenoid"))
                        .icon(MagnetiteItems.MAGNETITE_INGOT::toStack)
                        .displayItems((parameters, output) -> {
                            output.accept(MagnetiteBlocks.MAGNETITE_ORE_ITEM);
                            output.accept(MagnetiteBlocks.DEEPSLATE_MAGNETITE_ORE_ITEM);
                            output.accept(MagnetiteBlocks.MONAZITE_ORE_ITEM);
                            output.accept(MagnetiteBlocks.DEEPSLATE_MONAZITE_ORE_ITEM);

                            output.accept(MagnetiteItems.RAW_MAGNETITE);
                            output.accept(MagnetiteItems.RAW_MONAZITE);
                            output.accept(MagnetiteItems.CRUSHED_MONAZITE);
                            output.accept(MagnetiteItems.MONAZITE_CONCENTRATE);
                            output.accept(MagnetiteItems.RARE_EARTH_CAKE);
                            output.accept(MagnetiteItems.THORIUM_SLUDGE);
                            output.accept(MagnetiteItems.PHOSPHATE);
                            output.accept(MagnetiteItems.SAWDUST);
                            output.accept(MagnetiteItems.LYE);
                            output.accept(MagnetiteItems.MAGNETITE_INGOT);
                            output.accept(MagnetiteItems.CERIUM_INGOT);
                            output.accept(MagnetiteItems.NEODYMIUM_INGOT);
                            output.accept(MagnetiteItems.THORIUM_INGOT);
                            output.accept(MagnetiteItems.CERIUM_DUST);
                            output.accept(MagnetiteItems.NEODYMIUM_DUST);
                            output.accept(MagnetiteItems.THORIUM_DUST);
                            output.accept(MagnetiteItems.THORIUM_PELLET);
                            output.accept(MagnetiteItems.COPPER_CERIUM_BATTERY);

                            for (ProcessedForm form : ProcessedForm.values()) {
                                for (ProcessedOre ore : ProcessedOre.values()) {
                                    output.accept(OreProcessingItems.getItem(ore, form));
                                }
                            }

                            output.accept(MagnetiteItems.MAGNET);
                            output.accept(MagnetiteItems.COPPER_COIL);
                            output.accept(MagnetiteItems.GRINDING_GEAR);
                            output.accept(MagnetometerItems.MAGNETOMETER);
                            output.accept(MagnetiteItems.WRENCH);
                            output.accept(MagnetiteItems.MULTIMETER);
                            output.accept(MagnetiteItems.SCREEN);
                            output.accept(MagnetiteItems.INDUCTION_SURVEYOR);
                            output.accept(MagnetiteItems.MACHINE_FRAME);
                            output.accept(MagnetiteItems.SCREW);
                            output.accept(MagnetiteItems.MAGNET_CHARM);
                            output.accept(MagnetiteItems.REPULSOR);
                            output.accept(MagnetiteItems.FORCE_FIELD_GENERATOR);

                            output.accept(EmfBlocks.HAND_CRANK_GENERATOR_ITEM);
                            output.accept(EmfBlocks.CRUSHER_ITEM);
                            output.accept(EmfBlocks.SEPARATOR_ITEM);
                            output.accept(EmfBlocks.INDUCTION_FURNACE_ITEM);
                            output.accept(EmfBlocks.CAPACITOR_ITEM);
                            output.accept(EmfBlocks.CERIUM_CAPACITOR_ITEM);
                            output.accept(EmfBlocks.CHEMICAL_REACTOR_ITEM);
                            output.accept(EmfBlocks.DIGESTER_ITEM);
                            output.accept(EmfBlocks.CENTRIFUGE_ITEM);
                            output.accept(EmfBlocks.THORIUM_RTG_ITEM);
                            output.accept(EmfBlocks.RECHARGER_ITEM);
                            output.accept(EmfBlocks.MOB_MAGNET_ITEM);
                            output.accept(EmfBlocks.MAGNETIC_CRANE_ITEM);
                            output.accept(EmfBlocks.VACUUM_TUBE_ITEM);
                            output.accept(EmfBlocks.EMF_SOURCE_ITEM);
                            output.accept(EmfBlocks.COPPER_CABLE_ITEM);
                            output.accept(EmfBlocks.EMF_SINK_ITEM);
                        }).build());

        // Energy & item lookups (blocks + powered items)
        EmfBlocks.registerCapabilities();
        MagnetometerItem.registerCapabilities();
        InductionSurveyorItem.registerCapabilities();
        MagnetCharmItem.registerCapabilities();
        RepulsorItem.registerCapabilities();
        ForceFieldGeneratorItem.registerCapabilities();

        // Combat/damage protection events for Force Field Generator & Repulsor
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (!ForceFieldGeneratorItem.onAllowDamage(entity, source, amount)) {
                return false;
            }
            return RepulsorItem.onAllowDamage(entity, source, amount);
        });

        // Worldgen biome injections (replaces NeoForge biome_modifier JSONs)
        registerOreGeneration("magnetite_ore");
        registerOreGeneration("monazite_ore");

        LOGGER.info("Solenoid Fabric initialized.");
    }

    private static void registerOreGeneration(String featureName) {
        ResourceKey<PlacedFeature> placedKey = ResourceKey.create(
                Registries.PLACED_FEATURE,
                Identifier.fromNamespaceAndPath(MODID, featureName));
        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Decoration.UNDERGROUND_ORES,
                placedKey);
    }
}
