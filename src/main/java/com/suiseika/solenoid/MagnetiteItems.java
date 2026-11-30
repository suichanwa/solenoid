package com.suiseika.solenoid;

import com.suiseika.solenoid.SolenoidRegistry.ItemHolder;
import net.minecraft.world.item.Item;

public class MagnetiteItems {
    public static final ItemHolder<Item> RAW_MAGNETITE = SolenoidRegistry.registerItem("raw_magnetite", Item::new);
    public static final ItemHolder<Item> MAGNETITE_INGOT = SolenoidRegistry.registerItem("magnetite_ingot", Item::new);
    public static final ItemHolder<Item> MAGNET = SolenoidRegistry.registerItem("magnet", Item::new);
    public static final ItemHolder<Item> COPPER_COIL = SolenoidRegistry.registerItem("copper_coil", Item::new);
    public static final ItemHolder<Item> GRINDING_GEAR = SolenoidRegistry.registerItem("grinding_gear", Item::new);

    public static final ItemHolder<WrenchItem> WRENCH = SolenoidRegistry.registerItem("wrench", WrenchItem::new, p -> p.stacksTo(1));
    public static final ItemHolder<MultimeterItem> MULTIMETER = SolenoidRegistry.registerItem("multimeter", MultimeterItem::new, p -> p.stacksTo(1));
    public static final ItemHolder<Item> SCREEN = SolenoidRegistry.registerItem("screen", Item::new);

    public static final ItemHolder<InductionSurveyorItem> INDUCTION_SURVEYOR =
            SolenoidRegistry.registerItem("induction_surveyor", InductionSurveyorItem::new, p -> p.stacksTo(1));

    public static final ItemHolder<Item> RAW_MONAZITE = SolenoidRegistry.registerItem("raw_monazite", Item::new);

    // Monazite processing line intermediates.
    public static final ItemHolder<Item> SAWDUST = SolenoidRegistry.registerItem("sawdust", Item::new);
    public static final ItemHolder<Item> LYE = SolenoidRegistry.registerItem("lye", Item::new);
    public static final ItemHolder<Item> CRUSHED_MONAZITE = SolenoidRegistry.registerItem("crushed_monazite", Item::new);
    public static final ItemHolder<Item> MONAZITE_CONCENTRATE = SolenoidRegistry.registerItem("monazite_concentrate", Item::new);
    public static final ItemHolder<Item> RARE_EARTH_CAKE = SolenoidRegistry.registerItem("rare_earth_cake", Item::new);
    public static final ItemHolder<Item> THORIUM_SLUDGE = SolenoidRegistry.registerItem("thorium_sludge", Item::new);
    public static final ItemHolder<Item> PHOSPHATE = SolenoidRegistry.registerItem("phosphate", Item::new);

    public static final ItemHolder<Item> CERIUM_DUST = SolenoidRegistry.registerItem("cerium_dust", Item::new);
    public static final ItemHolder<Item> NEODYMIUM_DUST = SolenoidRegistry.registerItem("neodymium_dust", Item::new);
    public static final ItemHolder<Item> THORIUM_DUST = SolenoidRegistry.registerItem("thorium_dust", Item::new);

    public static final ItemHolder<Item> COPPER_CERIUM_BATTERY = SolenoidRegistry.registerItem("copper_cerium_battery", Item::new);

    public static final ItemHolder<Item> CERIUM_INGOT = SolenoidRegistry.registerItem("cerium_ingot", Item::new);
    public static final ItemHolder<Item> NEODYMIUM_INGOT = SolenoidRegistry.registerItem("neodymium_ingot", Item::new);
    public static final ItemHolder<Item> THORIUM_INGOT = SolenoidRegistry.registerItem("thorium_ingot", Item::new);

    public static final ItemHolder<Item> THORIUM_PELLET = SolenoidRegistry.registerItem("thorium_pellet", Item::new);

    public static final ItemHolder<Item> MACHINE_FRAME = SolenoidRegistry.registerItem("machine_frame", Item::new);
    public static final ItemHolder<Item> SCREW = SolenoidRegistry.registerItem("screw", Item::new);

    public static final ItemHolder<MagnetCharmItem> MAGNET_CHARM =
            SolenoidRegistry.registerItem("magnet_charm", MagnetCharmItem::new, p -> p.stacksTo(1));

    public static final ItemHolder<RepulsorItem> REPULSOR =
            SolenoidRegistry.registerItem("repulsor", RepulsorItem::new, p -> p.stacksTo(1));

    public static final ItemHolder<ForceFieldGeneratorItem> FORCE_FIELD_GENERATOR =
            SolenoidRegistry.registerItem("force_field_generator", ForceFieldGeneratorItem::new, p -> p.stacksTo(1));

    public static void register() {}
}
