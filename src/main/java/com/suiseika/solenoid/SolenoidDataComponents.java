package com.suiseika.solenoid;

import com.mojang.serialization.Codec;
import com.suiseika.solenoid.SolenoidRegistry.RegHolder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;

/**
 * Data components attached to item stacks. The EMF energy buffer of powered handheld items lives here
 * as an {@link Integer} component so it is both persisted and automatically network-synchronised to
 * the client.
 */
public final class SolenoidDataComponents {
    private SolenoidDataComponents() {}

    /** Stored EMF on a powered item stack. */
    public static final RegHolder<DataComponentType<Integer>> EMF_ENERGY =
            SolenoidRegistry.registerDataComponent("emf_energy", builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.INT));

    /** Toggle state for the magnet charm / force field generator. */
    public static final RegHolder<DataComponentType<Boolean>> ACTIVE =
            SolenoidRegistry.registerDataComponent("active", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** Remaining fuel units for the Thorium RTG. */
    public static final RegHolder<DataComponentType<Integer>> THORIUM_FUEL =
            SolenoidRegistry.registerDataComponent("thorium_fuel", builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.INT));

    public static void register() {}
}
