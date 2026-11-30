package com.suiseika.solenoid;

import com.suiseika.solenoid.client.renderer.VacuumTubeRenderer;
import com.suiseika.solenoid.energy.CapacitorScreen;
import com.suiseika.solenoid.energy.CentrifugeScreen;
import com.suiseika.solenoid.energy.ChemicalReactorScreen;
import com.suiseika.solenoid.energy.CrusherScreen;
import com.suiseika.solenoid.energy.DigesterScreen;
import com.suiseika.solenoid.energy.EmfBlocks;
import com.suiseika.solenoid.energy.InductionFurnaceScreen;
import com.suiseika.solenoid.energy.MagneticCraneScreen;
import com.suiseika.solenoid.energy.MobMagnetScreen;
import com.suiseika.solenoid.energy.RechargerScreen;
import com.suiseika.solenoid.energy.SeparatorScreen;
import com.suiseika.solenoid.energy.ThoriumRtgScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.minecraft.client.gui.screens.MenuScreens;

public class SolenoidClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        MenuScreens.register(SolenoidMenus.CRUSHER_MENU.get(), CrusherScreen::new);
        MenuScreens.register(SolenoidMenus.SEPARATOR_MENU.get(), SeparatorScreen::new);
        MenuScreens.register(SolenoidMenus.INDUCTION_FURNACE_MENU.get(), InductionFurnaceScreen::new);
        MenuScreens.register(SolenoidMenus.CAPACITOR_MENU.get(), CapacitorScreen::new);
        MenuScreens.register(SolenoidMenus.CHEMICAL_REACTOR_MENU.get(), ChemicalReactorScreen::new);
        MenuScreens.register(SolenoidMenus.DIGESTER_MENU.get(), DigesterScreen::new);
        MenuScreens.register(SolenoidMenus.CENTRIFUGE_MENU.get(), CentrifugeScreen::new);
        MenuScreens.register(SolenoidMenus.THORIUM_RTG_MENU.get(), ThoriumRtgScreen::new);
        MenuScreens.register(SolenoidMenus.RECHARGER_MENU.get(), RechargerScreen::new);
        MenuScreens.register(SolenoidMenus.MOB_MAGNET_MENU.get(), MobMagnetScreen::new);
        MenuScreens.register(SolenoidMenus.MAGNETIC_CRANE_MENU.get(), MagneticCraneScreen::new);

        BlockEntityRendererRegistry.register(EmfBlocks.VACUUM_TUBE_BE.get(), VacuumTubeRenderer::new);

        Solenoid.LOGGER.info("Solenoid Fabric client initialized.");
    }
}
