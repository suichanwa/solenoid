package com.suiseika.solenoid.energy;

import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;
import team.reborn.energy.api.EnergyStorageUtil;

/**
 * Shared utilities over Team Reborn {@link EnergyStorage} for Solenoid's EMF blocks and cables.
 */
public final class EnergyHandlerUtil {
    private EnergyHandlerUtil() {}

    public static final EnergyStorage INFINITE_SOURCE = new EnergyStorage() {
        @Override
        public boolean supportsInsertion() {
            return false;
        }

        @Override
        public long insert(long maxAmount, TransactionContext transaction) {
            return 0;
        }

        @Override
        public boolean supportsExtraction() {
            return true;
        }

        @Override
        public long extract(long maxAmount, TransactionContext transaction) {
            return Math.max(0L, maxAmount);
        }

        @Override
        public long getAmount() {
            return Long.MAX_VALUE;
        }

        @Override
        public long getCapacity() {
            return Long.MAX_VALUE;
        }
    };

    public static Transaction openTransaction(@Nullable TransactionContext parent) {
        return parent == null ? Transaction.openOuter() : Transaction.openNested(parent);
    }

    public static int move(@Nullable EnergyStorage from, @Nullable EnergyStorage to, int maxAmount, @Nullable TransactionContext tx) {
        if (from == null || to == null || maxAmount <= 0) {
            return 0;
        }
        return (int) Math.min(Integer.MAX_VALUE, EnergyStorageUtil.move(from, to, maxAmount, tx));
    }

    public static boolean canExtract(@Nullable EnergyStorage storage) {
        if (storage == null || !storage.supportsExtraction()) {
            return false;
        }
        try (Transaction tx = Transaction.openOuter()) {
            return storage.extract(1, tx) > 0;
        }
    }

    public static int getRedstoneSignalFromEnergyHandler(EnergyStorage storage) {
        long amount = storage.getAmount();
        long capacity = storage.getCapacity();
        if (amount <= 0 || capacity <= 0) {
            return 0;
        }
        return Math.min(15, (int) Math.floor((double) amount / (double) capacity * 14.0) + 1);
    }
}
