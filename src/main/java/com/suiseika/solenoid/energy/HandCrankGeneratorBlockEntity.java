package com.suiseika.solenoid.energy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

public class HandCrankGeneratorBlockEntity extends AbstractEmfBlockEntity {
    public static final int CAPACITY = 50000;
    public static final int GENERATION_RATE = 40;
    public static final int TRANSFER_RATE = 200;
    public static final int MAX_SPIN = 60;
    public static final int SPIN_ADDED = 40;

    private int spin = 0;

    private final SimpleEnergyHandler energyStorage = new SimpleEnergyHandler(CAPACITY, CAPACITY, TRANSFER_RATE) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            setChanged();
        }
    };

    public HandCrankGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(EmfBlocks.HAND_CRANK_GENERATOR_BE.get(), pos, state);
    }

    public void crank() {
        spin = Math.min(MAX_SPIN, spin + SPIN_ADDED);
        setChanged();
    }

    @Override
    public @Nullable EnergyStorage getEnergyHandler(@Nullable Direction side) {
        return energyStorage;
    }

    @Override
    protected void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
        boolean changed = false;

        if (spin > 0) {
            spin--;
            if (energyStorage.getAmountAsInt() < CAPACITY) {
                EnergyHandlerUtil.move(EnergyHandlerUtil.INFINITE_SOURCE, energyStorage, GENERATION_RATE, null);
            }
            changed = true;
        }

        if (energyStorage.getAmountAsInt() > 0) {
            for (Direction dir : Direction.values()) {
                if (energyStorage.getAmountAsInt() == 0) break;

                EnergyStorage neighbour = neighbourHandler(level, pos, dir);
                if (neighbour != null && neighbour != energyStorage) {
                    long moved = EnergyHandlerUtil.move(energyStorage, neighbour, TRANSFER_RATE, null);
                    if (moved > 0) {
                        changed = true;
                    }
                }
            }
        }

        if (changed) {
            setChanged();
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energyStorage.serialize(output.child("emf"));
        output.putInt("spin", spin);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energyStorage.deserialize(input.childOrEmpty("emf"));
        spin = input.getIntOr("spin", 0);
    }
}
