package com.suiseika.solenoid;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * Powered handheld ore scanner. Stores EMF in {@link SolenoidDataComponents#EMF_ENERGY} and
 * exposes it via Team Reborn's {@link team.reborn.energy.api.EnergyStorage#ITEM}.
 */
public class MagnetometerItem extends EmfPoweredItem {
    public static final int CAPACITY = 5_000;
    public static final int SCAN_COST = 50;
    public static final int MAX_TRANSFER = CAPACITY;

    public MagnetometerItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getCapacity() {
        return CAPACITY;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();

        if (EmfItemEnergyStorage.tryRechargeFromBlock(
                level, context.getClickedPos(), context.getClickedFace(), this, stack)) {
            return InteractionResult.SUCCESS;
        }
        return scan(level, stack);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return scan(level, player.getItemInHand(hand));
    }

    private InteractionResult scan(Level level, ItemStack stack) {
        int energy = getEnergy(stack);
        if (energy < SCAN_COST) {
            return InteractionResult.FAIL;
        }
        if (level.isClientSide()) {
            com.suiseika.solenoid.client.MagnetometerScreen.open();
        } else {
            setEnergy(stack, energy - SCAN_COST);
        }
        return InteractionResult.SUCCESS;
    }

    public static void registerCapabilities() {
        EmfItemEnergyStorage.register(MagnetometerItems.MAGNETOMETER.get(), CAPACITY, MAX_TRANSFER);
    }
}
