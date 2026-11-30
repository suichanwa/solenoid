package com.suiseika.solenoid.energy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

/**
 * Copper Cable. Thin version of the EMF relay.
 * Transfers up to {@link EmfConstants#COPPER_CABLE_TRANSFER} EMF/tick.
 */
public class CopperCableBlockEntity extends AbstractEmfBlockEntity {
    private final boolean[] forcedDisconnected = new boolean[6];
    private final SimpleEnergyHandler handler = new SimpleEnergyHandler(
            EmfConstants.COPPER_CABLE_BUFFER, EmfConstants.COPPER_CABLE_TRANSFER) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            setChanged();
        }
    };

    public CopperCableBlockEntity(BlockPos pos, BlockState state) {
        super(EmfBlocks.COPPER_CABLE_BE.get(), pos, state);
    }

    public boolean toggleSide(Direction dir) {
        forcedDisconnected[dir.ordinal()] = !forcedDisconnected[dir.ordinal()];
        setChanged();
        return forcedDisconnected[dir.ordinal()];
    }

    public boolean isForcedDisconnected(Direction dir) {
        return forcedDisconnected[dir.ordinal()];
    }

    @Override
    public @Nullable EnergyStorage getEnergyHandler(@Nullable Direction side) {
        if (side != null && isForcedDisconnected(side)) {
            return null;
        }
        return handler;
    }

    @Override
    protected void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
        int transfer = EmfConstants.COPPER_CABLE_TRANSFER;

        java.util.List<EnergyStorage> producers = new java.util.ArrayList<>();
        java.util.List<EnergyStorage> consumers = new java.util.ArrayList<>();
        java.util.List<EnergyStorage> otherCables = new java.util.ArrayList<>();

        for (Direction dir : Direction.values()) {
            if (isForcedDisconnected(dir)) continue;
            EnergyStorage neighbour = neighbourHandler(level, pos, dir);
            if (neighbour == null || neighbour == handler) continue;

            if (level.getBlockEntity(pos.relative(dir)) instanceof CopperCableBlockEntity) {
                otherCables.add(neighbour);
            } else if (EnergyHandlerUtil.canExtract(neighbour)) {
                producers.add(neighbour);
            } else {
                consumers.add(neighbour);
            }
        }

        for (EnergyStorage p : producers) {
            for (EnergyStorage c : consumers) {
                EnergyHandlerUtil.move(p, c, transfer, null);
            }
        }

        for (EnergyStorage p : producers) {
            EnergyHandlerUtil.move(p, handler, transfer, null);
        }

        for (EnergyStorage c : consumers) {
            EnergyHandlerUtil.move(handler, c, transfer, null);
        }

        for (EnergyStorage cable : otherCables) {
            int mine = handler.getAmountAsInt();
            int theirs = (int) Math.min(Integer.MAX_VALUE, cable.getAmount());
            if (mine > theirs) {
                int amount = Math.min(transfer, (mine - theirs + 1) / 2);
                EnergyHandlerUtil.move(handler, cable, amount, null);
            }
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        handler.serialize(output.child("emf"));
        for (int i = 0; i < 6; i++) {
            output.putBoolean("disconnected_" + i, forcedDisconnected[i]);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        handler.deserialize(input.childOrEmpty("emf"));
        for (int i = 0; i < 6; i++) {
            forcedDisconnected[i] = input.getBooleanOr("disconnected_" + i, false);
        }
    }
}
