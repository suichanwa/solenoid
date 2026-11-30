package com.suiseika.solenoid.energy;

import com.suiseika.solenoid.energy.SimpleEnergyHandler;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

/**
 * Charging station. Receives EMF from adjacent cables into a {@link EmfConstants#RECHARGER_CAPACITY}
 * buffer (receive-only: cables cannot pull it back out), and each tick pumps up to
 * {@link EmfConstants#RECHARGER_TRANSFER} EMF into a single energy-buffer item placed in its slot via
 * Team Reborn's {@link EnergyStorage#ITEM}.
 */
public class RechargerBlockEntity extends AbstractEmfBlockEntity implements ExtendedMenuProvider<BlockPos> {

    private final SolenoidItemHandler itemHandler = new SolenoidItemHandler(1) {
        @Override
        protected void onContentsChanged() {
            RechargerBlockEntity.this.setChanged();
        }
    };

    /** Receive-only buffer: maxInsert lets cables feed it, maxExtract = 0 stops cables draining it. */
    private final SimpleEnergyHandler energyHandler = new SimpleEnergyHandler(
            EmfConstants.RECHARGER_CAPACITY, EmfConstants.RECHARGER_INPUT, 0) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            setChanged();
        }
    };

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            int energy = energyHandler.getAmountAsInt();
            int capacity = energyHandler.getCapacityAsInt();
            return switch (index) {
                case 0 -> energy & 0xFFFF;
                case 1 -> (energy >>> 16) & 0xFFFF;
                case 2 -> capacity & 0xFFFF;
                case 3 -> (capacity >>> 16) & 0xFFFF;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            // Server reads from the block entity; the synced copy lives client-side in the menu.
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    public RechargerBlockEntity(BlockPos pos, BlockState state) {
        super(EmfBlocks.RECHARGER_BE.get(), pos, state);
    }

    @Override
    public @Nullable EnergyStorage getEnergyHandler(@Nullable Direction side) {
        return energyHandler;
    }

    @Override
    public SolenoidItemHandler getItemHandler() {
        return itemHandler;
    }

    public ContainerData getDataAccess() {
        return dataAccess;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.solenoid.recharger");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new RechargerMenu(containerId, playerInventory, this, dataAccess);
    }

    private int lastTransfer = 0;

    @Override
    public int getEnergyUsage() {
        return lastTransfer;
    }

    @Override
    protected void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
        lastTransfer = 0;
        int stored = energyHandler.getAmountAsInt();
        if (stored <= 0) {
            return;
        }

        ItemStack stack = itemHandler.getStack(0);
        if (stack.isEmpty()) {
            return;
        }

        ContainerItemContext access = ContainerItemContext.ofSingleSlot(itemHandler.getStorage().getSlot(0));
        EnergyStorage itemEnergy = EnergyStorage.ITEM.find(stack, access);
        if (itemEnergy == null) {
            return;
        }

        int toMove = Math.min(EmfConstants.RECHARGER_TRANSFER, stored);
        try (Transaction transaction = Transaction.openOuter()) {
            int inserted = (int) itemEnergy.insert(toMove, transaction);
            if (inserted > 0) {
                transaction.commit();
                energyHandler.set(stored - inserted);
                lastTransfer = inserted;
                setChanged();
            }
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        itemHandler.serialize(output.child("inventory"));
        energyHandler.serialize(output.child("energy"));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        itemHandler.deserialize(input.childOrEmpty("inventory"));
        energyHandler.deserialize(input.childOrEmpty("energy"));
    }
}
