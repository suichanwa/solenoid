package com.suiseika.solenoid;

import com.suiseika.solenoid.SolenoidRegistry.RegHolder;
import com.suiseika.solenoid.energy.CapacitorMenu;
import com.suiseika.solenoid.energy.CentrifugeMenu;
import com.suiseika.solenoid.energy.ChemicalReactorMenu;
import com.suiseika.solenoid.energy.CrusherMenu;
import com.suiseika.solenoid.energy.DigesterMenu;
import com.suiseika.solenoid.energy.InductionFurnaceMenu;
import com.suiseika.solenoid.energy.MagneticCraneMenu;
import com.suiseika.solenoid.energy.MobMagnetMenu;
import com.suiseika.solenoid.energy.RechargerMenu;
import com.suiseika.solenoid.energy.SeparatorMenu;
import com.suiseika.solenoid.energy.ThoriumRtgMenu;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.BlockPos;

public class SolenoidMenus {
    public static final RegHolder<ExtendedMenuType<CrusherMenu, BlockPos>> CRUSHER_MENU =
            SolenoidRegistry.registerMenu("crusher", CrusherMenu::new);

    public static final RegHolder<ExtendedMenuType<SeparatorMenu, BlockPos>> SEPARATOR_MENU =
            SolenoidRegistry.registerMenu("separator", SeparatorMenu::new);

    public static final RegHolder<ExtendedMenuType<InductionFurnaceMenu, BlockPos>> INDUCTION_FURNACE_MENU =
            SolenoidRegistry.registerMenu("induction_furnace", InductionFurnaceMenu::new);

    public static final RegHolder<ExtendedMenuType<CapacitorMenu, BlockPos>> CAPACITOR_MENU =
            SolenoidRegistry.registerMenu("capacitor", CapacitorMenu::new);

    public static final RegHolder<ExtendedMenuType<ChemicalReactorMenu, BlockPos>> CHEMICAL_REACTOR_MENU =
            SolenoidRegistry.registerMenu("chemical_reactor", ChemicalReactorMenu::new);

    public static final RegHolder<ExtendedMenuType<DigesterMenu, BlockPos>> DIGESTER_MENU =
            SolenoidRegistry.registerMenu("digester", DigesterMenu::new);

    public static final RegHolder<ExtendedMenuType<CentrifugeMenu, BlockPos>> CENTRIFUGE_MENU =
            SolenoidRegistry.registerMenu("centrifuge", CentrifugeMenu::new);

    public static final RegHolder<ExtendedMenuType<ThoriumRtgMenu, BlockPos>> THORIUM_RTG_MENU =
            SolenoidRegistry.registerMenu("thorium_rtg", ThoriumRtgMenu::new);

    public static final RegHolder<ExtendedMenuType<RechargerMenu, BlockPos>> RECHARGER_MENU =
            SolenoidRegistry.registerMenu("recharger", RechargerMenu::new);

    public static final RegHolder<ExtendedMenuType<MobMagnetMenu, BlockPos>> MOB_MAGNET_MENU =
            SolenoidRegistry.registerMenu("mob_magnet", MobMagnetMenu::new);

    public static final RegHolder<ExtendedMenuType<MagneticCraneMenu, BlockPos>> MAGNETIC_CRANE_MENU =
            SolenoidRegistry.registerMenu("magnetic_crane", MagneticCraneMenu::new);

    public static void register() {}
}
