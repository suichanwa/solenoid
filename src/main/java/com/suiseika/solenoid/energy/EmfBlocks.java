package com.suiseika.solenoid.energy;

import com.suiseika.solenoid.SolenoidRegistry;
import com.suiseika.solenoid.SolenoidRegistry.BlockHolder;
import com.suiseika.solenoid.SolenoidRegistry.ItemHolder;
import com.suiseika.solenoid.SolenoidRegistry.RegHolder;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import team.reborn.energy.api.EnergyStorage;

/**
 * Registration hub for the EMF energy blocks, their block items, block entity types, and
 * Fabric {@link EnergyStorage#SIDED} / {@link ItemStorage#SIDED} lookups.
 */
public final class EmfBlocks {
    private EmfBlocks() {}

    // ---- Blocks ----

    public static final BlockHolder<EmfSourceBlock> EMF_SOURCE = SolenoidRegistry.registerBlock(
            "emf_source",
            EmfSourceBlock::new,
            p -> p.strength(2.0f).sound(SoundType.METAL).requiresCorrectToolForDrops());

    public static final BlockHolder<CopperCableBlock> COPPER_CABLE = SolenoidRegistry.registerBlock(
            "copper_cable",
            CopperCableBlock::new,
            p -> p.strength(1.0f).sound(SoundType.METAL).noOcclusion());

    public static final BlockHolder<EmfSinkBlock> EMF_SINK = SolenoidRegistry.registerBlock(
            "emf_sink",
            EmfSinkBlock::new,
            p -> p.strength(2.0f).sound(SoundType.METAL).requiresCorrectToolForDrops()
                    .lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 7 : 0));

    public static final BlockHolder<HandCrankGeneratorBlock> HAND_CRANK_GENERATOR = SolenoidRegistry.registerBlock(
            "hand_crank_generator",
            HandCrankGeneratorBlock::new,
            p -> p.strength(2.0f).sound(SoundType.METAL).requiresCorrectToolForDrops());

    public static final BlockHolder<CrusherBlock> CRUSHER = SolenoidRegistry.registerBlock(
            "crusher",
            CrusherBlock::new,
            p -> p.strength(3.5f).sound(SoundType.METAL).requiresCorrectToolForDrops());

    public static final BlockHolder<SeparatorBlock> SEPARATOR = SolenoidRegistry.registerBlock(
            "separator",
            SeparatorBlock::new,
            p -> p.strength(3.5f).sound(SoundType.METAL).requiresCorrectToolForDrops());

    public static final BlockHolder<InductionFurnaceBlock> INDUCTION_FURNACE = SolenoidRegistry.registerBlock(
            "induction_furnace",
            InductionFurnaceBlock::new,
            p -> p.strength(3.5f).sound(SoundType.METAL).requiresCorrectToolForDrops());

    public static final BlockHolder<CapacitorBlock> CAPACITOR = SolenoidRegistry.registerBlock(
            "capacitor",
            CapacitorBlock::new,
            p -> p.strength(3.0f).sound(SoundType.METAL).requiresCorrectToolForDrops());

    public static final BlockHolder<CeriumCapacitorBlock> CERIUM_CAPACITOR = SolenoidRegistry.registerBlock(
            "cerium_capacitor",
            CeriumCapacitorBlock::new,
            p -> p.strength(3.5f).sound(SoundType.METAL).requiresCorrectToolForDrops());

    public static final BlockHolder<ChemicalReactorBlock> CHEMICAL_REACTOR = SolenoidRegistry.registerBlock(
            "chemical_reactor",
            ChemicalReactorBlock::new,
            p -> p.strength(3.5f).sound(SoundType.METAL).requiresCorrectToolForDrops());

    public static final BlockHolder<DigesterBlock> DIGESTER = SolenoidRegistry.registerBlock(
            "digester",
            DigesterBlock::new,
            p -> p.strength(3.5f).sound(SoundType.METAL).requiresCorrectToolForDrops());

    public static final BlockHolder<CentrifugeBlock> CENTRIFUGE = SolenoidRegistry.registerBlock(
            "centrifuge",
            CentrifugeBlock::new,
            p -> p.strength(3.5f).sound(SoundType.METAL).requiresCorrectToolForDrops());

    public static final BlockHolder<ThoriumRtgBlock> THORIUM_RTG = SolenoidRegistry.registerBlock(
            "thorium_rtg",
            ThoriumRtgBlock::new,
            p -> p.strength(3.0f).sound(SoundType.METAL).requiresCorrectToolForDrops());

    public static final BlockHolder<RechargerBlock> RECHARGER = SolenoidRegistry.registerBlock(
            "recharger",
            RechargerBlock::new,
            p -> p.strength(3.0f).sound(SoundType.METAL).requiresCorrectToolForDrops());

    public static final BlockHolder<MobMagnetBlock> MOB_MAGNET = SolenoidRegistry.registerBlock(
            "mob_magnet",
            MobMagnetBlock::new,
            p -> p.strength(3.5f).sound(SoundType.METAL).requiresCorrectToolForDrops());

    public static final BlockHolder<MagneticCraneBlock> MAGNETIC_CRANE = SolenoidRegistry.registerBlock(
            "magnetic_crane",
            MagneticCraneBlock::new,
            p -> p.strength(3.5f).sound(SoundType.METAL).requiresCorrectToolForDrops());

    public static final BlockHolder<VacuumTubeBlock> VACUUM_TUBE = SolenoidRegistry.registerBlock(
            "vacuum_tube",
            VacuumTubeBlock::new,
            p -> p.strength(1.5f).sound(SoundType.GLASS).noOcclusion());

    // ---- Block items (with EMF role tooltips) ----

    public static final ItemHolder<BlockItem> EMF_SOURCE_ITEM = SolenoidRegistry.registerItem(
            "emf_source",
            props -> new EmfBlockItem(EMF_SOURCE.get(), props, "tooltip.solenoid.emf_source"),
            p -> p.useBlockDescriptionPrefix());

    public static final ItemHolder<BlockItem> COPPER_CABLE_ITEM = SolenoidRegistry.registerItem(
            "copper_cable",
            props -> new EmfBlockItem(COPPER_CABLE.get(), props, "tooltip.solenoid.copper_cable"),
            p -> p.useBlockDescriptionPrefix());

    public static final ItemHolder<BlockItem> EMF_SINK_ITEM = SolenoidRegistry.registerItem(
            "emf_sink",
            props -> new EmfBlockItem(EMF_SINK.get(), props,
                    "tooltip.solenoid.emf_sink", "tooltip.solenoid.emf_sink.capacity"),
            p -> p.useBlockDescriptionPrefix());

    public static final ItemHolder<BlockItem> HAND_CRANK_GENERATOR_ITEM = SolenoidRegistry.registerItem(
            "hand_crank_generator",
            props -> new EmfBlockItem(HAND_CRANK_GENERATOR.get(), props,
                    "tooltip.solenoid.hand_crank_generator", "tooltip.solenoid.hand_crank_generator.capacity"),
            p -> p.useBlockDescriptionPrefix());

    public static final ItemHolder<BlockItem> CRUSHER_ITEM = SolenoidRegistry.registerItem(
            "crusher",
            props -> new EmfBlockItem(CRUSHER.get(), props, "tooltip.solenoid.crusher"),
            p -> p.useBlockDescriptionPrefix());

    public static final ItemHolder<BlockItem> SEPARATOR_ITEM = SolenoidRegistry.registerItem(
            "separator",
            props -> new EmfBlockItem(SEPARATOR.get(), props, "tooltip.solenoid.separator"),
            p -> p.useBlockDescriptionPrefix());

    public static final ItemHolder<BlockItem> INDUCTION_FURNACE_ITEM = SolenoidRegistry.registerItem(
            "induction_furnace",
            props -> new EmfBlockItem(INDUCTION_FURNACE.get(), props, "tooltip.solenoid.induction_furnace"),
            p -> p.useBlockDescriptionPrefix());

    public static final ItemHolder<BlockItem> CAPACITOR_ITEM = SolenoidRegistry.registerItem(
            "capacitor",
            props -> new EmfBlockItem(CAPACITOR.get(), props,
                    "tooltip.solenoid.capacitor", "tooltip.solenoid.capacitor.capacity"),
            p -> p.useBlockDescriptionPrefix());

    public static final ItemHolder<BlockItem> CERIUM_CAPACITOR_ITEM = SolenoidRegistry.registerItem(
            "cerium_capacitor",
            props -> new EmfBlockItem(CERIUM_CAPACITOR.get(), props,
                    "tooltip.solenoid.cerium_capacitor", "tooltip.solenoid.cerium_capacitor.capacity"),
            p -> p.useBlockDescriptionPrefix());

    public static final ItemHolder<BlockItem> CHEMICAL_REACTOR_ITEM = SolenoidRegistry.registerItem(
            "chemical_reactor",
            props -> new EmfBlockItem(CHEMICAL_REACTOR.get(), props, "tooltip.solenoid.chemical_reactor"),
            p -> p.useBlockDescriptionPrefix());

    public static final ItemHolder<BlockItem> DIGESTER_ITEM = SolenoidRegistry.registerItem(
            "digester",
            props -> new EmfBlockItem(DIGESTER.get(), props, "tooltip.solenoid.digester"),
            p -> p.useBlockDescriptionPrefix());

    public static final ItemHolder<BlockItem> CENTRIFUGE_ITEM = SolenoidRegistry.registerItem(
            "centrifuge",
            props -> new EmfBlockItem(CENTRIFUGE.get(), props, "tooltip.solenoid.centrifuge"),
            p -> p.useBlockDescriptionPrefix());

    public static final ItemHolder<BlockItem> THORIUM_RTG_ITEM = SolenoidRegistry.registerItem(
            "thorium_rtg",
            props -> new EmfBlockItem(THORIUM_RTG.get(), props, "tooltip.solenoid.rtg.output"),
            p -> p.useBlockDescriptionPrefix());

    public static final ItemHolder<BlockItem> RECHARGER_ITEM = SolenoidRegistry.registerItem(
            "recharger",
            props -> new EmfBlockItem(RECHARGER.get(), props, "tooltip.solenoid.recharger"),
            p -> p.useBlockDescriptionPrefix());

    public static final ItemHolder<BlockItem> MOB_MAGNET_ITEM = SolenoidRegistry.registerItem(
            "mob_magnet",
            props -> new EmfBlockItem(MOB_MAGNET.get(), props, "tooltip.solenoid.mob_magnet"),
            p -> p.useBlockDescriptionPrefix());

    public static final ItemHolder<BlockItem> MAGNETIC_CRANE_ITEM = SolenoidRegistry.registerItem(
            "magnetic_crane",
            props -> new EmfBlockItem(MAGNETIC_CRANE.get(), props, "tooltip.solenoid.magnetic_crane"),
            p -> p.useBlockDescriptionPrefix());

    public static final ItemHolder<BlockItem> VACUUM_TUBE_ITEM = SolenoidRegistry.registerItem(
            "vacuum_tube",
            props -> new EmfBlockItem(VACUUM_TUBE.get(), props, "tooltip.solenoid.vacuum_tube"),
            p -> p.useBlockDescriptionPrefix());

    // ---- Block entity types ----

    public static final RegHolder<BlockEntityType<EmfSourceBlockEntity>> EMF_SOURCE_BE =
            SolenoidRegistry.registerBlockEntity("emf_source", EmfSourceBlockEntity::new, EMF_SOURCE);

    public static final RegHolder<BlockEntityType<CopperCableBlockEntity>> COPPER_CABLE_BE =
            SolenoidRegistry.registerBlockEntity("copper_cable", CopperCableBlockEntity::new, COPPER_CABLE);

    public static final RegHolder<BlockEntityType<EmfSinkBlockEntity>> EMF_SINK_BE =
            SolenoidRegistry.registerBlockEntity("emf_sink", EmfSinkBlockEntity::new, EMF_SINK);

    public static final RegHolder<BlockEntityType<HandCrankGeneratorBlockEntity>> HAND_CRANK_GENERATOR_BE =
            SolenoidRegistry.registerBlockEntity("hand_crank_generator", HandCrankGeneratorBlockEntity::new, HAND_CRANK_GENERATOR);

    public static final RegHolder<BlockEntityType<CrusherBlockEntity>> CRUSHER_BE =
            SolenoidRegistry.registerBlockEntity("crusher", CrusherBlockEntity::new, CRUSHER);

    public static final RegHolder<BlockEntityType<SeparatorBlockEntity>> SEPARATOR_BE =
            SolenoidRegistry.registerBlockEntity("separator", SeparatorBlockEntity::new, SEPARATOR);

    public static final RegHolder<BlockEntityType<InductionFurnaceBlockEntity>> INDUCTION_FURNACE_BE =
            SolenoidRegistry.registerBlockEntity("induction_furnace", InductionFurnaceBlockEntity::new, INDUCTION_FURNACE);

    public static final RegHolder<BlockEntityType<CapacitorBlockEntity>> CAPACITOR_BE =
            SolenoidRegistry.registerBlockEntity("capacitor", CapacitorBlockEntity::new, CAPACITOR);

    public static final RegHolder<BlockEntityType<CeriumCapacitorBlockEntity>> CERIUM_CAPACITOR_BE =
            SolenoidRegistry.registerBlockEntity("cerium_capacitor", CeriumCapacitorBlockEntity::new, CERIUM_CAPACITOR);

    public static final RegHolder<BlockEntityType<ChemicalReactorBlockEntity>> CHEMICAL_REACTOR_BE =
            SolenoidRegistry.registerBlockEntity("chemical_reactor", ChemicalReactorBlockEntity::new, CHEMICAL_REACTOR);

    public static final RegHolder<BlockEntityType<DigesterBlockEntity>> DIGESTER_BE =
            SolenoidRegistry.registerBlockEntity("digester", DigesterBlockEntity::new, DIGESTER);

    public static final RegHolder<BlockEntityType<CentrifugeBlockEntity>> CENTRIFUGE_BE =
            SolenoidRegistry.registerBlockEntity("centrifuge", CentrifugeBlockEntity::new, CENTRIFUGE);

    public static final RegHolder<BlockEntityType<ThoriumRtgBlockEntity>> THORIUM_RTG_BE =
            SolenoidRegistry.registerBlockEntity("thorium_rtg", ThoriumRtgBlockEntity::new, THORIUM_RTG);

    public static final RegHolder<BlockEntityType<RechargerBlockEntity>> RECHARGER_BE =
            SolenoidRegistry.registerBlockEntity("recharger", RechargerBlockEntity::new, RECHARGER);

    public static final RegHolder<BlockEntityType<MobMagnetBlockEntity>> MOB_MAGNET_BE =
            SolenoidRegistry.registerBlockEntity("mob_magnet", MobMagnetBlockEntity::new, MOB_MAGNET);

    public static final RegHolder<BlockEntityType<MagneticCraneBlockEntity>> MAGNETIC_CRANE_BE =
            SolenoidRegistry.registerBlockEntity("magnetic_crane", MagneticCraneBlockEntity::new, MAGNETIC_CRANE);

    public static final RegHolder<BlockEntityType<VacuumTubeBlockEntity>> VACUUM_TUBE_BE =
            SolenoidRegistry.registerBlockEntity("vacuum_tube", VacuumTubeBlockEntity::new, VACUUM_TUBE);

    public static void register() {}

    public static void registerCapabilities() {
        EnergyStorage.SIDED.registerForBlockEntity((be, side) -> be.getEnergyHandler(side), EMF_SOURCE_BE.get());
        EnergyStorage.SIDED.registerForBlockEntity((be, side) -> be.getEnergyHandler(side), COPPER_CABLE_BE.get());
        EnergyStorage.SIDED.registerForBlockEntity((be, side) -> be.getEnergyHandler(side), EMF_SINK_BE.get());
        EnergyStorage.SIDED.registerForBlockEntity((be, side) -> be.getEnergyHandler(side), HAND_CRANK_GENERATOR_BE.get());
        EnergyStorage.SIDED.registerForBlockEntity((be, side) -> be.getEnergyHandler(side), CRUSHER_BE.get());
        EnergyStorage.SIDED.registerForBlockEntity((be, side) -> be.getEnergyHandler(side), SEPARATOR_BE.get());
        EnergyStorage.SIDED.registerForBlockEntity((be, side) -> be.getEnergyHandler(side), INDUCTION_FURNACE_BE.get());
        EnergyStorage.SIDED.registerForBlockEntity((be, side) -> be.getEnergyHandler(side), CAPACITOR_BE.get());
        EnergyStorage.SIDED.registerForBlockEntity((be, side) -> be.getEnergyHandler(side), CERIUM_CAPACITOR_BE.get());
        EnergyStorage.SIDED.registerForBlockEntity((be, side) -> be.getEnergyHandler(side), CHEMICAL_REACTOR_BE.get());
        EnergyStorage.SIDED.registerForBlockEntity((be, side) -> be.getEnergyHandler(side), DIGESTER_BE.get());
        EnergyStorage.SIDED.registerForBlockEntity((be, side) -> be.getEnergyHandler(side), CENTRIFUGE_BE.get());
        EnergyStorage.SIDED.registerForBlockEntity((be, side) -> be.getEnergyHandler(side), THORIUM_RTG_BE.get());
        EnergyStorage.SIDED.registerForBlockEntity((be, side) -> be.getEnergyHandler(side), RECHARGER_BE.get());
        EnergyStorage.SIDED.registerForBlockEntity((be, side) -> be.getEnergyHandler(side), MOB_MAGNET_BE.get());
        EnergyStorage.SIDED.registerForBlockEntity((be, side) -> be.getEnergyHandler(side), MAGNETIC_CRANE_BE.get());
        EnergyStorage.SIDED.registerForBlockEntity((be, side) -> be.getEnergyHandler(side), VACUUM_TUBE_BE.get());

        ItemStorage.SIDED.registerForBlockEntity((be, side) -> be.getItemHandler(side), CRUSHER_BE.get());
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> be.getItemHandler(side), SEPARATOR_BE.get());
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> be.getItemHandler(side), INDUCTION_FURNACE_BE.get());
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> be.getItemHandler(side), CHEMICAL_REACTOR_BE.get());
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> be.getItemHandler(side), DIGESTER_BE.get());
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> be.getItemHandler(side), CENTRIFUGE_BE.get());
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> be.getItemHandler(side), RECHARGER_BE.get());
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> be.getItemHandler(side), MAGNETIC_CRANE_BE.get());
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> be.getItemHandler(side), VACUUM_TUBE_BE.get());
    }
}
