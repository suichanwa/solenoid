package com.suiseika.solenoid;

import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import team.reborn.energy.api.EnergyStorage;

/**
 * Exposes {@link EmfPoweredItem} stacks (stored via {@link SolenoidDataComponents#EMF_ENERGY})
 * through Team Reborn's {@link EnergyStorage#ITEM} lookup so Recharger and external Fabric
 * chargers can charge Solenoid handheld tools/charms cleanly.
 */
public class EmfItemEnergyStorage implements EnergyStorage {
    private final ContainerItemContext context;
    private final int capacity;
    private final int maxTransfer;

    public EmfItemEnergyStorage(ContainerItemContext context, int capacity, int maxTransfer) {
        this.context = context;
        this.capacity = capacity;
        this.maxTransfer = maxTransfer;
    }

    public static void register(Item item, int capacity, int maxTransfer) {
        EnergyStorage.ITEM.registerForItems(
                (stack, ctx) -> new EmfItemEnergyStorage(ctx, capacity, maxTransfer),
                item);
    }

    /** Pulls EMF out of an in-world {@link EnergyStorage} block into a handheld {@link EmfPoweredItem}. */
    public static boolean tryRechargeFromBlock(Level level, BlockPos pos, Direction face, EmfPoweredItem item, ItemStack stack) {
        EnergyStorage source = EnergyStorage.SIDED.find(level, pos, face);
        if (source == null) {
            return false;
        }
        if (!level.isClientSide()) {
            int current = item.getEnergy(stack);
            int space = item.getCapacity() - current;
            if (space > 0 && source.supportsExtraction()) {
                try (Transaction tx = Transaction.openOuter()) {
                    long extracted = source.extract(space, tx);
                    if (extracted > 0) {
                        item.setEnergy(stack, current + (int) extracted);
                        tx.commit();
                    }
                }
            }
        }
        return true;
    }

    private int getStored() {
        return Math.max(0, Math.min(capacity,
                context.getItemVariant().toStack().getOrDefault(SolenoidDataComponents.EMF_ENERGY.get(), 0)));
    }

    @Override
    public boolean supportsInsertion() {
        return maxTransfer > 0;
    }

    @Override
    public long insert(long maxAmount, TransactionContext transaction) {
        if (maxAmount <= 0 || context.getAmount() <= 0) {
            return 0;
        }
        int current = getStored();
        int room = capacity - current;
        int toInsert = (int) Math.min(Math.min(maxAmount, maxTransfer), room);
        if (toInsert <= 0) {
            return 0;
        }
        ItemStack updated = context.getItemVariant().toStack();
        updated.set(SolenoidDataComponents.EMF_ENERGY.get(), current + toInsert);
        if (context.exchange(ItemVariant.of(updated), 1, transaction) == 1) {
            return toInsert;
        }
        return 0;
    }

    @Override
    public boolean supportsExtraction() {
        return maxTransfer > 0;
    }

    @Override
    public long extract(long maxAmount, TransactionContext transaction) {
        if (maxAmount <= 0 || context.getAmount() <= 0) {
            return 0;
        }
        int current = getStored();
        int toExtract = (int) Math.min(Math.min(maxAmount, maxTransfer), current);
        if (toExtract <= 0) {
            return 0;
        }
        ItemStack updated = context.getItemVariant().toStack();
        updated.set(SolenoidDataComponents.EMF_ENERGY.get(), current - toExtract);
        if (context.exchange(ItemVariant.of(updated), 1, transaction) == 1) {
            return toExtract;
        }
        return 0;
    }

    @Override
    public long getAmount() {
        return getStored();
    }

    @Override
    public long getCapacity() {
        return capacity;
    }
}
