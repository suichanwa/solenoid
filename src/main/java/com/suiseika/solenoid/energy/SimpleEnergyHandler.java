package com.suiseika.solenoid.energy;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import team.reborn.energy.api.base.SimpleEnergyStorage;

/**
 * Fabric {@link team.reborn.energy.api.EnergyStorage} implementation matching Solenoid's EMF
 * buffer semantics (int accessors, clamp-safe {@link #set(int)}, dirty callback on transaction
 * commit, and {@link ValueOutput}/{@link ValueInput} persistence).
 */
public class SimpleEnergyHandler extends SimpleEnergyStorage {
    private long committedAmountSnapshot;

    public SimpleEnergyHandler(int capacity, int transfer) {
        this(capacity, transfer, transfer);
    }

    public SimpleEnergyHandler(int capacity, int maxInsert, int maxExtract) {
        super(capacity, maxInsert, maxExtract);
        this.committedAmountSnapshot = 0;
    }

    public int getAmountAsInt() {
        return (int) Math.min(Integer.MAX_VALUE, this.amount);
    }

    public int getCapacityAsInt() {
        return (int) Math.min(Integer.MAX_VALUE, this.capacity);
    }

    public void set(int amount) {
        int previous = getAmountAsInt();
        long clamped = Math.max(0L, Math.min(this.capacity, amount));
        this.amount = clamped;
        this.committedAmountSnapshot = clamped;
        if (previous != (int) clamped) {
            onEnergyChanged(previous);
        }
    }

    @Override
    protected void onFinalCommit() {
        long prev = this.committedAmountSnapshot;
        this.committedAmountSnapshot = this.amount;
        if (prev != this.amount) {
            onEnergyChanged((int) Math.min(Integer.MAX_VALUE, prev));
        }
    }

    protected void onEnergyChanged(int previousAmount) {
    }

    public void serialize(ValueOutput output) {
        output.putLong("energy", this.amount);
    }

    public void deserialize(ValueInput input) {
        long loaded = input.getLongOr("energy", input.getIntOr("Amount", 0));
        this.amount = Math.max(0L, Math.min(this.capacity, loaded));
        this.committedAmountSnapshot = this.amount;
    }
}
