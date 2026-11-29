package com.suiseika.solenoid.energy;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Tier 2 energy storage block entity with 5x capacity (500,000 EMF) and 4x transfer rate (2,000 EMF/t)
 * compared to the base {@link CapacitorBlockEntity}.
 */
public class CeriumCapacitorBlockEntity extends CapacitorBlockEntity {
    public CeriumCapacitorBlockEntity(BlockPos pos, BlockState state) {
        super(EmfBlocks.CERIUM_CAPACITOR_BE.get(), pos, state,
                EmfConstants.CERIUM_CAPACITOR_CAPACITY, EmfConstants.CERIUM_CAPACITOR_TRANSFER,
                Component.translatable("container.solenoid.cerium_capacitor"));
    }
}
