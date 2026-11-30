package com.suiseika.solenoid;

import com.suiseika.solenoid.SolenoidRegistry.ItemHolder;

/**
 * Registration for the Magnetometer and future powered handheld detectors.
 */
public final class MagnetometerItems {
    private MagnetometerItems() {}

    public static final ItemHolder<MagnetometerItem> MAGNETOMETER =
            SolenoidRegistry.registerItem("magnetometer", MagnetometerItem::new, p -> p.stacksTo(1));

    public static void register() {}
}
