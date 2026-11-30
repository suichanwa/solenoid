package com.suiseika.solenoid.energy;

import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

/**
 * Shared base for every EMF block entity on Fabric. Holds {@link EnergyStorage} / {@link Storage}
 * lookups, server-tick plumbing, side-aware item IO routing, and auto-ejection.
 */
public abstract class AbstractEmfBlockEntity extends BlockEntity {
    protected final MachineSideMode[] sideModes = new MachineSideMode[6];
    protected boolean autoEject = true;

    protected AbstractEmfBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        for (int i = 0; i < 6; i++) {
            sideModes[i] = MachineSideMode.BOTH;
        }
    }

    public BlockPos getScreenOpeningData(ServerPlayer player) {
        return getBlockPos();
    }

    public MachineSideMode getSideMode(RelativeSide side) {
        return sideModes[side.ordinal()];
    }

    public void setSideMode(RelativeSide side, MachineSideMode mode) {
        sideModes[side.ordinal()] = mode;
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
        }
    }

    public MachineSideMode cycleSideMode(RelativeSide side) {
        sideModes[side.ordinal()] = sideModes[side.ordinal()].next();
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
        }
        return sideModes[side.ordinal()];
    }

    public boolean isAutoEject() {
        return autoEject;
    }

    public boolean toggleAutoEject() {
        autoEject = !autoEject;
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
        }
        return autoEject;
    }

    public int[] getInputSlots() {
        return new int[0];
    }

    public int[] getOutputSlots() {
        return new int[0];
    }

    public Direction getFacing() {
        if (getBlockState().hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            return getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
        }
        return Direction.NORTH;
    }

    public @Nullable SolenoidItemHandler getItemHandler() {
        return null;
    }

    public @Nullable Storage<ItemVariant> getItemHandler(@Nullable Direction side) {
        SolenoidItemHandler raw = getItemHandler();
        if (raw == null) return null;
        if (side == null) return raw.getStorage();

        RelativeSide relSide = RelativeSide.fromDirection(side, getFacing());
        return new SidedMachineItemHandler(raw, () -> sideModes[relSide.ordinal()], getInputSlots(), getOutputSlots());
    }

    public void autoEjectOutputs(ServerLevel level, BlockPos pos) {
        if (!autoEject) return;
        SolenoidItemHandler handler = getItemHandler();
        if (handler == null) return;
        int[] outSlots = getOutputSlots();
        if (outSlots.length == 0) return;

        Direction facing = getFacing();
        for (RelativeSide relSide : RelativeSide.values()) {
            MachineSideMode mode = sideModes[relSide.ordinal()];
            if (mode != MachineSideMode.OUTPUT && mode != MachineSideMode.BOTH) {
                continue;
            }

            Direction worldDir = relSide.toDirection(facing);
            BlockPos targetPos = pos.relative(worldDir);
            Direction targetSide = worldDir.getOpposite();

            Storage<ItemVariant> targetHandler = ItemStorage.SIDED.find(level, targetPos, targetSide);
            if (targetHandler == null) continue;

            for (int slot : outSlots) {
                if (slot < 0 || slot >= handler.size()) continue;
                ItemStack stack = handler.getStack(slot);
                if (stack.isEmpty()) continue;

                ItemVariant variant = ItemVariant.of(stack);
                try (Transaction tx = Transaction.openOuter()) {
                    long inserted = targetHandler.insert(variant, stack.getCount(), tx);
                    if (inserted > 0) {
                        long extracted = handler.getStorage().getSlot(slot).extract(variant, inserted, tx);
                        if (extracted > 0) {
                            tx.commit();
                            setChanged();
                        }
                    }
                }
            }
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        saveSideConfig(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        loadSideConfig(input);
    }

    protected void saveSideConfig(ValueOutput output) {
        for (int i = 0; i < 6; i++) {
            output.putInt("side_mode_" + i, sideModes[i].ordinal());
        }
        output.putBoolean("auto_eject", autoEject);
    }

    protected void loadSideConfig(ValueInput input) {
        for (int i = 0; i < 6; i++) {
            int m = input.getIntOr("side_mode_" + i, 0);
            sideModes[i] = MachineSideMode.values()[Math.min(Math.max(0, m), MachineSideMode.values().length - 1)];
        }
        autoEject = input.getBooleanOr("auto_eject", true);
    }

    public abstract @Nullable EnergyStorage getEnergyHandler(@Nullable Direction side);

    public int getEnergyUsage() {
        return 0;
    }

    public int getProgress() {
        return -1;
    }

    public int getMaxProgress() {
        return -1;
    }

    protected abstract void serverTick(ServerLevel level, BlockPos pos, BlockState state);

    public static void serverTick(Level level, BlockPos pos, BlockState state, AbstractEmfBlockEntity be) {
        if (level instanceof ServerLevel serverLevel) {
            be.serverTick(serverLevel, pos, state);
        }
    }

    protected static @Nullable EnergyStorage neighbourHandler(ServerLevel level, BlockPos pos, Direction dir) {
        return EnergyStorage.SIDED.find(level, pos.relative(dir), dir.getOpposite());
    }
}
