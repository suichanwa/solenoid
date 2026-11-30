package com.suiseika.solenoid.energy;

import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Shared {@link SimpleContainer}-backed inventory for Solenoid machines, exposing both a vanilla
 * {@link net.minecraft.world.Container} (for menu slots) and Fabric's transaction-safe
 * {@link ContainerStorage}.
 */
public class SolenoidItemHandler extends SimpleContainer {
    private final SlottedStorage<ItemVariant> storage;

    public SolenoidItemHandler(int size) {
        super(size);
        this.storage = ContainerStorage.of(this, null);
    }

    public int size() {
        return getContainerSize();
    }

    public ItemStack getStack(int slot) {
        return getItem(slot);
    }

    public void setStack(int slot, ItemStack stack) {
        setItem(slot, stack);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        onContentsChanged();
    }

    protected void onContentsChanged() {
    }

    public SlottedStorage<ItemVariant> getStorage() {
        return storage;
    }

    public void serialize(ValueOutput output) {
        ContainerHelper.saveAllItems(output, getItems());
    }

    public void deserialize(ValueInput input) {
        getItems().clear();
        ContainerHelper.loadAllItems(input, getItems());
    }
}
