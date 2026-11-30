package com.suiseika.solenoid.energy;

import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import team.reborn.energy.api.EnergyStorage;

import java.util.function.Supplier;

/**
 * Wraps an {@link EnergyStorage} and filters insert/extract based on the configured {@link MachineSideMode}.
 */
public class SidedEnergyHandler implements EnergyStorage {
    private final EnergyStorage backing;
    private final Supplier<MachineSideMode> modeSupplier;

    public SidedEnergyHandler(EnergyStorage backing, Supplier<MachineSideMode> modeSupplier) {
        this.backing = backing;
        this.modeSupplier = modeSupplier;
    }

    @Override
    public boolean supportsInsertion() {
        MachineSideMode mode = modeSupplier.get();
        return (mode == MachineSideMode.INPUT || mode == MachineSideMode.BOTH) && backing.supportsInsertion();
    }

    @Override
    public long insert(long amount, TransactionContext transaction) {
        if (!supportsInsertion()) {
            return 0;
        }
        return backing.insert(amount, transaction);
    }

    @Override
    public boolean supportsExtraction() {
        MachineSideMode mode = modeSupplier.get();
        return (mode == MachineSideMode.OUTPUT || mode == MachineSideMode.BOTH) && backing.supportsExtraction();
    }

    @Override
    public long extract(long amount, TransactionContext transaction) {
        if (!supportsExtraction()) {
            return 0;
        }
        return backing.extract(amount, transaction);
    }

    @Override
    public long getAmount() {
        if (modeSupplier.get() == MachineSideMode.DISABLED) {
            return 0;
        }
        return backing.getAmount();
    }

    @Override
    public long getCapacity() {
        if (modeSupplier.get() == MachineSideMode.DISABLED) {
            return 0;
        }
        return backing.getCapacity();
    }
}
