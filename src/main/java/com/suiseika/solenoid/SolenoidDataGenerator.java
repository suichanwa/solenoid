package com.suiseika.solenoid;

import com.suiseika.solenoid.energy.EmfBlocks;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class SolenoidDataGenerator implements DataGeneratorEntrypoint {

    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {
        FabricDataGenerator.Pack pack = generator.createPack();

        pack.addProvider(ModLanguageProvider::new);
        pack.addProvider(ModBlockLoot::new);
        pack.addProvider(ModBlockTagsProvider::new);
        pack.addProvider(ModItemTagsProvider::new);
        pack.addProvider((FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) ->
                new ModItemModelDefinitionProvider(output));
        pack.addProvider(ModWorldgenProvider::new);
    }

    @Override
    public void buildRegistry(RegistrySetBuilder registryBuilder) {
        registryBuilder.add(Registries.CONFIGURED_FEATURE, bootstrap -> {
            bootstrap.register(
                    ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            Identifier.fromNamespaceAndPath(Solenoid.MODID, "magnetite_ore")),
                    new ConfiguredFeature<>(
                            Feature.ORE,
                            new OreConfiguration(
                                    List.of(
                                            OreConfiguration.target(
                                                    new TagMatchTest(STONE_ORE_REPLACEABLES),
                                                    MagnetiteBlocks.MAGNETITE_ORE.get().defaultBlockState()),
                                            OreConfiguration.target(
                                                    new TagMatchTest(DEEPSLATE_ORE_REPLACEABLES),
                                                    MagnetiteBlocks.DEEPSLATE_MAGNETITE_ORE.get().defaultBlockState())),
                                    7,
                                    0.0f)));

            bootstrap.register(
                    ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            Identifier.fromNamespaceAndPath(Solenoid.MODID, "monazite_ore")),
                    new ConfiguredFeature<>(
                            Feature.ORE,
                            new OreConfiguration(
                                    List.of(
                                            OreConfiguration.target(
                                                    new TagMatchTest(STONE_ORE_REPLACEABLES),
                                                    MagnetiteBlocks.MONAZITE_ORE.get().defaultBlockState()),
                                            OreConfiguration.target(
                                                    new TagMatchTest(DEEPSLATE_ORE_REPLACEABLES),
                                                    MagnetiteBlocks.DEEPSLATE_MONAZITE_ORE.get().defaultBlockState())),
                                    4,
                                    0.0f)));
        });

        registryBuilder.add(Registries.PLACED_FEATURE, bootstrap -> {
            var magCfKey = ResourceKey.create(Registries.CONFIGURED_FEATURE,
                    Identifier.fromNamespaceAndPath(Solenoid.MODID, "magnetite_ore"));
            bootstrap.register(
                    ResourceKey.create(Registries.PLACED_FEATURE,
                            Identifier.fromNamespaceAndPath(Solenoid.MODID, "magnetite_ore")),
                    new PlacedFeature(
                            bootstrap.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(magCfKey),
                            List.of(
                                    CountPlacement.of(5),
                                    InSquarePlacement.spread(),
                                    HeightRangePlacement.uniform(
                                            VerticalAnchor.absolute(-48),
                                            VerticalAnchor.absolute(48)),
                                    BiomeFilter.biome())));

            var monCfKey = ResourceKey.create(Registries.CONFIGURED_FEATURE,
                    Identifier.fromNamespaceAndPath(Solenoid.MODID, "monazite_ore"));
            bootstrap.register(
                    ResourceKey.create(Registries.PLACED_FEATURE,
                            Identifier.fromNamespaceAndPath(Solenoid.MODID, "monazite_ore")),
                    new PlacedFeature(
                            bootstrap.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(monCfKey),
                            List.of(
                                    CountPlacement.of(net.minecraft.util.valueproviders.UniformInt.of(3, 16)),
                                    InSquarePlacement.spread(),
                                    HeightRangePlacement.triangle(
                                            VerticalAnchor.absolute(-48),
                                            VerticalAnchor.absolute(128)),
                                    BiomeFilter.biome())));
        });
    }

    // ---- Item Model Definitions ----

    private static class ModItemModelDefinitionProvider implements DataProvider {
        private final PackOutput output;

        ModItemModelDefinitionProvider(PackOutput output) {
            this.output = output;
        }

        @Override
        public CompletableFuture<?> run(CachedOutput cache) {
            List<CompletableFuture<?>> futures = new java.util.ArrayList<>();
            PackOutput.PathProvider pathProvider = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "items");

            for (ProcessedOre ore : ProcessedOre.values()) {
                for (ProcessedForm form : ProcessedForm.values()) {
                    String id = form.getPrefix() + ore.getName() + form.getSuffix();
                    com.google.gson.JsonObject json = new com.google.gson.JsonObject();
                    com.google.gson.JsonObject model = new com.google.gson.JsonObject();
                    model.addProperty("type", "minecraft:model");
                    model.addProperty("model", "solenoid:item/" + form.getTemplateModel());

                    com.google.gson.JsonArray tints = new com.google.gson.JsonArray();
                    com.google.gson.JsonObject tint = new com.google.gson.JsonObject();
                    tint.addProperty("type", "minecraft:constant");
                    tint.addProperty("value", ore.getColor());
                    tints.add(tint);
                    model.add("tints", tints);
                    json.add("model", model);

                    futures.add(DataProvider.saveStable(cache, json,
                            pathProvider.json(Identifier.fromNamespaceAndPath(Solenoid.MODID, id))));
                }
            }

            List.of("machine_frame", "screw", "magnet_charm", "repulsor", "thorium_pellet", "vacuum_tube").forEach(id -> {
                com.google.gson.JsonObject json = new com.google.gson.JsonObject();
                com.google.gson.JsonObject model = new com.google.gson.JsonObject();
                model.addProperty("type", "minecraft:model");
                model.addProperty("model", "solenoid:item/" + id);
                json.add("model", model);
                futures.add(DataProvider.saveStable(cache, json,
                        pathProvider.json(Identifier.fromNamespaceAndPath(Solenoid.MODID, id))));
            });

            List.of("crusher", "separator", "induction_furnace", "capacitor", "cerium_capacitor",
                    "chemical_reactor", "digester", "centrifuge", "thorium_rtg", "recharger",
                    "mob_magnet", "magnetic_crane").forEach(id -> {
                com.google.gson.JsonObject json = new com.google.gson.JsonObject();
                com.google.gson.JsonObject model = new com.google.gson.JsonObject();
                model.addProperty("type", "minecraft:model");
                model.addProperty("model", "solenoid:block/" + id);
                json.add("model", model);
                futures.add(DataProvider.saveStable(cache, json,
                        pathProvider.json(Identifier.fromNamespaceAndPath(Solenoid.MODID, id))));
            });

            return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
        }

        @Override
        public String getName() {
            return "Item Model Definitions";
        }
    }

    // ---- Language ----

    private static class ModLanguageProvider extends FabricLanguageProvider {
        ModLanguageProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(output, "en_us", registriesFuture);
        }

        @Override
        public void generateTranslations(HolderLookup.Provider registryLookup, TranslationBuilder add) {
            add.add(MagnetiteBlocks.MAGNETITE_ORE.get(), "Magnetite Ore");
            add.add(MagnetiteBlocks.DEEPSLATE_MAGNETITE_ORE.get(), "Deepslate Magnetite Ore");
            add.add(MagnetiteBlocks.MONAZITE_ORE.get(), "Monazite Ore");
            add.add(MagnetiteBlocks.DEEPSLATE_MONAZITE_ORE.get(), "Deepslate Monazite Ore");
            add.add(MagnetiteItems.RAW_MAGNETITE.get(), "Raw Magnetite");
            add.add(MagnetiteItems.MAGNETITE_INGOT.get(), "Magnetite Ingot");
            add.add(MagnetiteItems.MAGNET.get(), "Magnet");
            add.add(MagnetiteItems.COPPER_COIL.get(), "Copper Coil");
            add.add(MagnetiteItems.GRINDING_GEAR.get(), "Grinding Gear");
            add.add(MagnetiteItems.RAW_MONAZITE.get(), "Raw Monazite");
            add.add(MagnetiteItems.CERIUM_DUST.get(), "Cerium Dust");
            add.add(MagnetiteItems.NEODYMIUM_DUST.get(), "Neodymium Dust");
            add.add(MagnetiteItems.THORIUM_DUST.get(), "Thorium Dust");
            add.add(MagnetiteItems.COPPER_CERIUM_BATTERY.get(), "Copper-Cerium Battery");
            add.add(MagnetiteItems.CERIUM_INGOT.get(), "Cerium Ingot");
            add.add(MagnetiteItems.NEODYMIUM_INGOT.get(), "Neodymium Ingot");
            add.add(MagnetiteItems.THORIUM_INGOT.get(), "Thorium Ingot");
            add.add(MagnetiteItems.THORIUM_PELLET.get(), "Thorium Pellet");

            add.add(MagnetiteItems.MACHINE_FRAME.get(), "Machines Frame");
            add.add(MagnetiteItems.SCREW.get(), "Screw");
            add.add(MagnetiteItems.MAGNET_CHARM.get(), "Magnet Charm");
            add.add(MagnetiteItems.REPULSOR.get(), "Repulsor");
            add.add(MagnetiteItems.FORCE_FIELD_GENERATOR.get(), "Force Field Generator");

            add.add(MagnetiteItems.SAWDUST.get(), "Sawdust");
            add.add(MagnetiteItems.LYE.get(), "Lye");
            add.add(MagnetiteItems.CRUSHED_MONAZITE.get(), "Crushed Monazite");
            add.add(MagnetiteItems.MONAZITE_CONCENTRATE.get(), "Monazite Concentrate");
            add.add(MagnetiteItems.RARE_EARTH_CAKE.get(), "Rare Earth Cake");
            add.add(MagnetiteItems.THORIUM_SLUDGE.get(), "Thorium Sludge");
            add.add(MagnetiteItems.PHOSPHATE.get(), "Phosphate");

            for (ProcessedOre ore : ProcessedOre.values()) {
                String oreName = ore.getName().substring(0, 1).toUpperCase() + ore.getName().substring(1);
                for (ProcessedForm form : ProcessedForm.values()) {
                    String id = form.getPrefix() + ore.getName() + form.getSuffix();
                    String name = switch (form) {
                        case CRUSHED -> "Crushed " + oreName;
                        case CONCENTRATE -> oreName + " Concentrate";
                    };
                    add.add("item." + Solenoid.MODID + "." + id, name);
                }
            }

            add.add("itemGroup.solenoid", "Solenoid");

            add.add(EmfBlocks.HAND_CRANK_GENERATOR.get(), "Hand-Crank Generator");
            add.add(EmfBlocks.EMF_SOURCE.get(), "Creative EMF Source");
            add.add(EmfBlocks.COPPER_CABLE.get(), "Copper Cable");
            add.add(EmfBlocks.EMF_SINK.get(), "EMF Sink");
            add.add(EmfBlocks.CRUSHER.get(), "Electromagnetic Crusher");
            add.add(EmfBlocks.SEPARATOR.get(), "Electromagnetic Separator");
            add.add(EmfBlocks.INDUCTION_FURNACE.get(), "Induction Furnace");
            add.add(EmfBlocks.CAPACITOR.get(), "Electromagnetic Capacitor");
            add.add(EmfBlocks.CERIUM_CAPACITOR.get(), "Cerium-Doped Capacitor");
            add.add(EmfBlocks.CHEMICAL_REACTOR.get(), "Electromagnetic Chemical Reactor");
            add.add(EmfBlocks.DIGESTER.get(), "Electromagnetic Digester");
            add.add(EmfBlocks.CENTRIFUGE.get(), "Electromagnetic Centrifuge");
            add.add(EmfBlocks.THORIUM_RTG.get(), "Thorium RTG");
            add.add(EmfBlocks.RECHARGER.get(), "Recharger");
            add.add(EmfBlocks.MOB_MAGNET.get(), "Mob Magnet");
            add.add(EmfBlocks.MAGNETIC_CRANE.get(), "Magnetic Crane");
            add.add(EmfBlocks.VACUUM_TUBE.get(), "Magnetic Vacuum Tube");

            add.add("tooltip.solenoid.hand_crank_generator", "Generates EMF when cranked.");
            add.add("tooltip.solenoid.hand_crank_generator.capacity", "Stores up to 50,000 EMF.");
            add.add("tooltip.solenoid.emf_source", "Pushes 256 EMF/t into adjacent blocks. Infinite.");
            add.add("tooltip.solenoid.copper_cable", "Moves EMF between machines.");
            add.add("tooltip.solenoid.emf_sink", "Receives up to 256 EMF/t. Comparator-readable.");
            add.add("tooltip.solenoid.emf_sink.capacity", "Stores up to 100,000 EMF");
            add.add("tooltip.solenoid.crusher", "Crushes ores into dust");
            add.add("tooltip.solenoid.separator", "Separates ore dust into slag and product");
            add.add("tooltip.solenoid.induction_furnace", "Smelts items using EMF, no fuel needed");
            add.add("tooltip.solenoid.rtg.output", "Passively generates 8 EMF/t.");
            add.add("tooltip.solenoid.rtg.active", "Active: Decay process ongoing");
            add.add("tooltip.solenoid.rtg.depleted", "Depleted: Fuel exhausted");
            add.add("tooltip.solenoid.chemical_reactor", "Reacts materials using EMF");
            add.add("tooltip.solenoid.digester", "Digests materials using EMF");
            add.add("tooltip.solenoid.centrifuge", "Centrifuges materials using EMF");
            add.add("tooltip.solenoid.recharger", "Charges held EMF items at 200 EMF/t.");
            add.add("tooltip.solenoid.mob_magnet", "Pulls nearby entities into farms using magnetic attraction.");
            add.add("tooltip.solenoid.magnetic_crane", "Vacuums dropped items and pushes them into adjacent containers.");
            add.add("tooltip.solenoid.vacuum_tube", "Transports items between inventories using EMF acceleration.");

            add.add("item.solenoid.magnetometer", "Solenoid Magnetometer");
            add.add("item.solenoid.wrench", "Solenoid Wrench");
            add.add("item.solenoid.multimeter", "Multimeter");
            add.add("item.solenoid.screen", "Screen");
            add.add("item.solenoid.induction_surveyor", "Induction Surveyor");

            add.add("message.solenoid.wrench.facing", "Facing: %s");
            add.add("message.solenoid.wrench.cable", "Cable %s: %s");
            add.add("message.solenoid.wrench.tube_mode", "Vacuum Tube %s: %s");

            add.add("message.solenoid.multimeter.energy", "EMF: %s / %s (%d%%)");
            add.add("message.solenoid.multimeter.progress", "Progress: %d%% (%s)");
            add.add("message.solenoid.multimeter.usage", "Usage: %s EMF/t");
            add.add("message.solenoid.multimeter.no_data", "No EMF data");

            add.add("tooltip.solenoid.capacitor", "Stores EMF and powers adjacent machines");
            add.add("tooltip.solenoid.capacitor.capacity", "Capacity: 100,000 EMF");
            add.add("tooltip.solenoid.cerium_capacitor", "Tier 2 EMF storage; moves up to 2,000 EMF/t.");
            add.add("tooltip.solenoid.cerium_capacitor.capacity", "Capacity: 500,000 EMF");
            add.add("tooltip.solenoid.magnet_charm.state", "State: %s");
            add.add("tooltip.solenoid.force_field.state", "Shield: %s");
            add.add("message.solenoid.force_field.toggle", "Force field: %s");
            add.add("message.solenoid.force_field.depleted", "Force field depleted!");
            add.add("tooltip.solenoid.energy_stored", "Energy: %d / %d EMF");

            add.add("container.solenoid.crusher", "Crusher");
            add.add("container.solenoid.separator", "Separator");
            add.add("container.solenoid.induction_furnace", "Induction Furnace");
            add.add("container.solenoid.capacitor", "Capacitor");
            add.add("container.solenoid.cerium_capacitor", "Cerium-Doped Capacitor");
            add.add("container.solenoid.chemical_reactor", "Chemical Reactor");
            add.add("container.solenoid.digester", "Digester");
            add.add("container.solenoid.centrifuge", "Centrifuge");
            add.add("container.solenoid.recharger", "Recharger");
            add.add("container.solenoid.magnetic_crane", "Magnetic Crane");
            add.add("container.solenoid.thorium_rtg", "Thorium RTG");
            add.add("item.solenoid.thorium_rtg", "Thorium RTG");
            add.add("message.solenoid.on", "ON");
            add.add("message.solenoid.off", "OFF");

            add.add("gui.solenoid.category.crushing", "Crushing");
            add.add("gui.solenoid.category.separating", "Electromagnetic Separation");
            add.add("gui.solenoid.category.reacting", "Chemical Reaction");
            add.add("gui.solenoid.category.digesting", "Digestion");
            add.add("gui.solenoid.category.centrifuging", "Centrifuging");
            add.add("gui.solenoid.show_recipes", "Show Recipes");

            add.add("gui.solenoid.energy", "Energy Buffer");
            add.add("gui.solenoid.side_config", "Side I/O Configuration");
            add.add("gui.solenoid.side_config.title", "SIDE I/O CONFIG");
            add.add("gui.solenoid.side_config.auto_eject", "Auto-Eject");
            add.add("gui.solenoid.side_config.auto_eject.desc", "Push processed items to adjacent inventories");
            add.add("gui.solenoid.side_config.cycle_hint", "Click to cycle mode");
            add.add("gui.solenoid.side_mode.both", "Input & Output");
            add.add("gui.solenoid.side_mode.input", "Input Only");
            add.add("gui.solenoid.side_mode.output", "Output Only");
            add.add("gui.solenoid.side_mode.disabled", "Disabled");
            add.add("gui.solenoid.side.top", "Top");
            add.add("gui.solenoid.side.bottom", "Bottom");
            add.add("gui.solenoid.side.front", "Front");
            add.add("gui.solenoid.side.back", "Back");
            add.add("gui.solenoid.side.left", "Left");
            add.add("gui.solenoid.side.right", "Right");
            add.add("gui.solenoid.status.no_power", "No power");
            add.add("gui.solenoid.status.running", "Running");
            add.add("gui.solenoid.status.idle", "Idle");
            add.add("gui.solenoid.status.charged", "Charged");
            add.add("gui.solenoid.status.generating", "Generating");
            add.add("gui.solenoid.status.depleted", "Fuel depleted");
            add.add("gui.solenoid.digester.feed", "Feed");
            add.add("gui.solenoid.digester.reagent", "Reagent");
            add.add("gui.solenoid.capacitor.charge", "Charge");
            add.add("gui.solenoid.recharger.slot", "Insert item");
            add.add("gui.solenoid.recharger.charging", "Charging");
            add.add("gui.solenoid.recharger.idle", "Nothing to charge");
            add.add("gui.solenoid.rtg.output", "Output");
            add.add("gui.solenoid.rtg.buffer", "Buffer");
            add.add("gui.solenoid.rtg.fuel", "Fuel");
            add.add("gui.solenoid.mob_magnet.radius", "Field Range: %d Blocks");
            add.add("gui.solenoid.mob_magnet.cost", "Drain: %d EMF/t");
            add.add("gui.solenoid.recipe.energy", "%s EMF");
            add.add("gui.solenoid.recipe.rate", "%s EMF/t");
            add.add("gui.solenoid.recipe.energy_rate", "%s EMF (%s EMF/t)");
            add.add("gui.solenoid.recipe.time", "%s ticks");
            add.add("gui.solenoid.recipe.chance", "%s%%");

            add.add("solenoid.configuration.title", "Solenoid Configs");
            add.add("solenoid.configuration.section.solenoid.common.toml", "Solenoid Configs");
            add.add("solenoid.configuration.section.solenoid.common.toml.title", "Solenoid Configs");
            add.add("solenoid.configuration.items", "Item List");
            add.add("solenoid.configuration.logDirtBlock", "Log Dirt Block");
            add.add("solenoid.configuration.magicNumberIntroduction", "Magic Number Text");
            add.add("solenoid.configuration.magicNumber", "Magic Number");
        }
    }

    // ---- Loot Tables ----

    private static class ModBlockLoot extends FabricBlockLootSubProvider {
        ModBlockLoot(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
            super(dataOutput, registryLookup);
        }

        @Override
        public void generate() {
            add(MagnetiteBlocks.MAGNETITE_ORE.get(),
                    createOreDrop(MagnetiteBlocks.MAGNETITE_ORE.get(), MagnetiteItems.RAW_MAGNETITE.get()));
            add(MagnetiteBlocks.DEEPSLATE_MAGNETITE_ORE.get(),
                    createOreDrop(MagnetiteBlocks.DEEPSLATE_MAGNETITE_ORE.get(), MagnetiteItems.RAW_MAGNETITE.get()));
            add(MagnetiteBlocks.MONAZITE_ORE.get(),
                    createMonaziteOreDrops(MagnetiteBlocks.MONAZITE_ORE.get(), MagnetiteItems.RAW_MONAZITE.get()));
            add(MagnetiteBlocks.DEEPSLATE_MONAZITE_ORE.get(),
                    createMonaziteOreDrops(MagnetiteBlocks.DEEPSLATE_MONAZITE_ORE.get(), MagnetiteItems.RAW_MONAZITE.get()));
            dropSelf(EmfBlocks.HAND_CRANK_GENERATOR.get());
            dropSelf(EmfBlocks.COPPER_CABLE.get());
            dropSelf(EmfBlocks.EMF_SOURCE.get());
            dropSelf(EmfBlocks.EMF_SINK.get());
            dropSelf(EmfBlocks.CRUSHER.get());
            dropSelf(EmfBlocks.SEPARATOR.get());
            dropSelf(EmfBlocks.INDUCTION_FURNACE.get());
            dropSelf(EmfBlocks.CAPACITOR.get());
            dropSelf(EmfBlocks.CERIUM_CAPACITOR.get());
            dropSelf(EmfBlocks.CHEMICAL_REACTOR.get());
            dropSelf(EmfBlocks.DIGESTER.get());
            dropSelf(EmfBlocks.CENTRIFUGE.get());
            dropSelf(EmfBlocks.THORIUM_RTG.get());
            dropSelf(EmfBlocks.RECHARGER.get());
            dropSelf(EmfBlocks.MOB_MAGNET.get());
            dropSelf(EmfBlocks.MAGNETIC_CRANE.get());
            dropSelf(EmfBlocks.VACUUM_TUBE.get());
        }

        protected LootTable.Builder createMonaziteOreDrops(Block block, Item item) {
            HolderLookup.RegistryLookup<Enchantment> registrylookup = this.registries.lookupOrThrow(Registries.ENCHANTMENT);
            return this.createSilkTouchDispatchTable(
                    block,
                    this.applyExplosionDecay(
                            block,
                            LootItem.lootTableItem(item)
                                    .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 4.0F)))
                                    .apply(ApplyBonusCount.addOreBonusCount(registrylookup.getOrThrow(Enchantments.FORTUNE)))
                    )
            );
        }
    }

    // ---- Block Tags ----

    private static class ModBlockTagsProvider extends FabricTagsProvider.BlockTagsProvider {
        ModBlockTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(output, registriesFuture);
        }

        @Override
        protected void addTags(HolderLookup.Provider lookup) {
            var magOre = MagnetiteBlocks.MAGNETITE_ORE.get();
            var deepOre = MagnetiteBlocks.DEEPSLATE_MAGNETITE_ORE.get();
            var monOre = MagnetiteBlocks.MONAZITE_ORE.get();
            var deepMonOre = MagnetiteBlocks.DEEPSLATE_MONAZITE_ORE.get();

            valueLookupBuilder(BlockTags.MINEABLE_WITH_PICKAXE).add(
                    magOre, deepOre, monOre, deepMonOre,
                    EmfBlocks.CAPACITOR.get(), EmfBlocks.CERIUM_CAPACITOR.get(),
                    EmfBlocks.MOB_MAGNET.get(), EmfBlocks.MAGNETIC_CRANE.get(), EmfBlocks.VACUUM_TUBE.get());
            valueLookupBuilder(BlockTags.NEEDS_STONE_TOOL).add(
                    magOre, deepOre, monOre, deepMonOre,
                    EmfBlocks.MOB_MAGNET.get(), EmfBlocks.MAGNETIC_CRANE.get(), EmfBlocks.VACUUM_TUBE.get());

            valueLookupBuilder(ConventionalBlockTags.ORES).add(magOre, deepOre, monOre, deepMonOre);
            valueLookupBuilder(TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", "ores/monazite")))
                    .add(monOre, deepMonOre);

            valueLookupBuilder(SolenoidTags.Blocks.CONDUCTIVE).add(
                    monOre,
                    deepMonOre,
                    net.minecraft.world.level.block.Blocks.COPPER_ORE,
                    net.minecraft.world.level.block.Blocks.DEEPSLATE_COPPER_ORE,
                    net.minecraft.world.level.block.Blocks.GOLD_ORE,
                    net.minecraft.world.level.block.Blocks.DEEPSLATE_GOLD_ORE,
                    net.minecraft.world.level.block.Blocks.LAPIS_ORE,
                    net.minecraft.world.level.block.Blocks.DEEPSLATE_LAPIS_ORE,
                    net.minecraft.world.level.block.Blocks.REDSTONE_ORE
            );

            valueLookupBuilder(SolenoidTags.Blocks.WRENCHABLE).add(
                    EmfBlocks.CRUSHER.get(),
                    EmfBlocks.SEPARATOR.get(),
                    EmfBlocks.INDUCTION_FURNACE.get(),
                    EmfBlocks.CAPACITOR.get(),
                    EmfBlocks.CERIUM_CAPACITOR.get(),
                    EmfBlocks.HAND_CRANK_GENERATOR.get(),
                    EmfBlocks.CHEMICAL_REACTOR.get(),
                    EmfBlocks.DIGESTER.get(),
                    EmfBlocks.CENTRIFUGE.get(),
                    EmfBlocks.THORIUM_RTG.get(),
                    EmfBlocks.RECHARGER.get(),
                    EmfBlocks.MOB_MAGNET.get(),
                    EmfBlocks.MAGNETIC_CRANE.get()
            );
        }
    }

    // ---- Item Tags ----

    private static class ModItemTagsProvider extends FabricTagsProvider.ItemTagsProvider {
        ModItemTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(output, registriesFuture);
        }

        @Override
        protected void addTags(HolderLookup.Provider lookup) {
            var magOreItem = MagnetiteBlocks.MAGNETITE_ORE_ITEM.get();
            var deepOreItem = MagnetiteBlocks.DEEPSLATE_MAGNETITE_ORE_ITEM.get();
            var monOreItem = MagnetiteBlocks.MONAZITE_ORE_ITEM.get();
            var deepMonOreItem = MagnetiteBlocks.DEEPSLATE_MONAZITE_ORE_ITEM.get();
            var raw = MagnetiteItems.RAW_MAGNETITE.get();
            var ingot = MagnetiteItems.MAGNETITE_INGOT.get();
            var ceriumIngot = MagnetiteItems.CERIUM_INGOT.get();
            var neodymiumIngot = MagnetiteItems.NEODYMIUM_INGOT.get();
            var thoriumIngot = MagnetiteItems.THORIUM_INGOT.get();

            valueLookupBuilder(ConventionalItemTags.ORES).add(magOreItem, deepOreItem, monOreItem, deepMonOreItem);
            valueLookupBuilder(ctag("ores/magnetite")).add(magOreItem, deepOreItem);
            valueLookupBuilder(ctag("ores/monazite")).add(monOreItem, deepMonOreItem);

            valueLookupBuilder(ConventionalItemTags.RAW_MATERIALS).add(raw);
            valueLookupBuilder(ctag("raw_materials/magnetite")).add(raw);

            valueLookupBuilder(ConventionalItemTags.INGOTS).add(ingot, ceriumIngot, neodymiumIngot, thoriumIngot);
            valueLookupBuilder(ctag("ingots/magnetite")).add(ingot);
            valueLookupBuilder(ctag("ingots/cerium")).add(ceriumIngot);
            valueLookupBuilder(ctag("ingots/neodymium")).add(neodymiumIngot);
            valueLookupBuilder(ctag("ingots/thorium")).add(thoriumIngot);

            for (ProcessedOre ore : ProcessedOre.values()) {
                for (ProcessedForm form : ProcessedForm.values()) {
                    Item item = OreProcessingItems.getItem(ore, form).get();
                    String path = switch (form) {
                        case CRUSHED -> "crushed_ores/";
                        case CONCENTRATE -> "ore_concentrates/";
                    } + ore.getName();
                    valueLookupBuilder(ctag(path)).add(item);
                }
            }

            valueLookupBuilder(SolenoidTags.Items.MAGNETS).add(
                    MagnetiteItems.MAGNET.get(),
                    MagnetiteItems.MAGNET_CHARM.get(),
                    MagnetiteItems.REPULSOR.get());
        }

        private static TagKey<Item> ctag(String path) {
            return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", path));
        }
    }

    private static final TagKey<Block> STONE_ORE_REPLACEABLES =
            TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", "ore_bearing_ground/stone"));
    private static final TagKey<Block> DEEPSLATE_ORE_REPLACEABLES =
            TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", "ore_bearing_ground/deepslate"));

    // ---- Worldgen ----

    private static class ModWorldgenProvider extends FabricDynamicRegistryProvider {
        ModWorldgenProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(output, registriesFuture);
        }

        @Override
        protected void configure(HolderLookup.Provider registries, Entries entries) {
            entries.addAll(registries.lookupOrThrow(Registries.CONFIGURED_FEATURE));
            entries.addAll(registries.lookupOrThrow(Registries.PLACED_FEATURE));
        }

        @Override
        public String getName() {
            return "Solenoid Worldgen";
        }
    }
}
