package com.suiseika.solenoid.energy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

/**
 * Creative EMF Source. Pushes a constant {@link EmfConstants#SOURCE_OUTPUT} EMF/tick into every
 * adjacent block that accepts EMF. Infinite — never depletes, stores nothing, no NBT, no GUI.
 */
public class EmfSourceBlockEntity extends AbstractEmfBlockEntity {
    /** Infinite energy supply: extract() always yields the full request, insert() rejects. */
    private final EnergyStorage handler = EnergyHandlerUtil.INFINITE_SOURCE;

    public EmfSourceBlockEntity(BlockPos pos, BlockState state) {
        super(EmfBlocks.EMF_SOURCE_BE.get(), pos, state);
    }

    @Override
    public @Nullable EnergyStorage getEnergyHandler(@Nullable Direction side) {
        return handler;
    }

    @Override
    protected void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
        for (Direction dir : Direction.values()) {
            EnergyStorage neighbour = neighbourHandler(level, pos, dir);
            if (neighbour != null) {
                EnergyHandlerUtil.move(handler, neighbour, EmfConstants.SOURCE_OUTPUT, null);
            }
        }
    }
}
