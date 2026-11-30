package com.suiseika.solenoid.energy;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

import java.util.Collections;
import java.util.Iterator;
import java.util.function.Supplier;

/**
 * Wraps a {@link SolenoidItemHandler}'s {@link SlottedStorage} and restricts slot insertion and
 * extraction based on the face's configured {@link MachineSideMode}.
 */
public class SidedMachineItemHandler implements Storage<ItemVariant> {
    private final SlottedStorage<ItemVariant> backing;
    private final Supplier<MachineSideMode> modeSupplier;
    private final int[] inputSlots;
    private final int[] outputSlots;

    public SidedMachineItemHandler(SolenoidItemHandler handler, Supplier<MachineSideMode> modeSupplier, int[] inputSlots, int[] outputSlots) {
        this.backing = handler.getStorage();
        this.modeSupplier = modeSupplier;
        this.inputSlots = inputSlots;
        this.outputSlots = outputSlots;
    }

    @Override
    public boolean supportsInsertion() {
        MachineSideMode mode = modeSupplier.get();
        return (mode == MachineSideMode.INPUT || mode == MachineSideMode.BOTH) && inputSlots.length > 0;
    }

    @Override
    public boolean supportsExtraction() {
        MachineSideMode mode = modeSupplier.get();
        return (mode == MachineSideMode.OUTPUT || mode == MachineSideMode.BOTH) && outputSlots.length > 0;
    }

    @Override
    public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
        if (!supportsInsertion() || resource.isBlank() || maxAmount <= 0) {
            return 0;
        }
        long remaining = maxAmount;
        for (int slotIndex : inputSlots) {
            if (remaining <= 0) break;
            if (slotIndex < 0 || slotIndex >= backing.getSlotCount()) continue;
            SingleSlotStorage<ItemVariant> slot = backing.getSlot(slotIndex);
            remaining -= slot.insert(resource, remaining, transaction);
        }
        return maxAmount - remaining;
    }

    @Override
    public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
        if (!supportsExtraction() || resource.isBlank() || maxAmount <= 0) {
            return 0;
        }
        long remaining = maxAmount;
        for (int slotIndex : outputSlots) {
            if (remaining <= 0) break;
            if (slotIndex < 0 || slotIndex >= backing.getSlotCount()) continue;
            SingleSlotStorage<ItemVariant> slot = backing.getSlot(slotIndex);
            remaining -= slot.extract(resource, remaining, transaction);
        }
        return maxAmount - remaining;
    }

    @Override
    public Iterator<StorageView<ItemVariant>> iterator() {
        if (modeSupplier.get() == MachineSideMode.DISABLED) {
            return Collections.emptyIterator();
        }
        return backing.iterator();
    }
}
