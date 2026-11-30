package com.suiseika.solenoid;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

/**
 * Rechargeable neodymium magnet charm. While active anywhere in the player's inventory,
 * {@link #inventoryTick} vacuums nearby ground {@link ItemEntity} drops straight into the
 * inventory, draining EMF. Right-click toggles it; at 0 EMF it auto-switches off.
 */
public class MagnetCharmItem extends EmfPoweredItem {
    public static final int CAPACITY = 20_000;
    public static final int MAX_TRANSFER = 1_000;
    public static final int RADIUS = 6;
    public static final int IDLE_COST = 1;
    public static final int COST_PER_ITEM = 5;

    public MagnetCharmItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getCapacity() {
        return CAPACITY;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            boolean active = !isActive(stack);
            stack.set(SolenoidDataComponents.ACTIVE.get(), active);
            serverPlayer.sendSystemMessage(Component.translatable("message.solenoid.magnet_charm.toggle",
                    active ? Component.translatable("message.solenoid.on").withStyle(ChatFormatting.GREEN)
                           : Component.translatable("message.solenoid.off").withStyle(ChatFormatting.RED)), true);
        }
        player.swing(hand);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        if (owner instanceof Player player) {
            runVacuum(stack, player);
        }
    }

    private void runVacuum(ItemStack stack, Player player) {
        if (!isActive(stack)) {
            return;
        }

        int energy = getEnergy(stack);
        if (energy < IDLE_COST) {
            stack.set(SolenoidDataComponents.ACTIVE.get(), false);
            return;
        }

        energy -= IDLE_COST;

        AABB area = player.getBoundingBox().inflate(RADIUS);
        List<ItemEntity> items = player.level().getEntitiesOfClass(ItemEntity.class, area,
                e -> e.isAlive() && !e.hasPickUpDelay());

        for (ItemEntity itemEntity : items) {
            if (energy < COST_PER_ITEM) {
                break;
            }
            ItemStack drop = itemEntity.getItem();
            int before = drop.getCount();
            player.getInventory().add(drop);
            if (drop.getCount() < before) {
                energy -= COST_PER_ITEM;
            }
            if (drop.isEmpty()) {
                itemEntity.discard();
            }
        }

        if (energy <= 0) {
            energy = 0;
            stack.set(SolenoidDataComponents.ACTIVE.get(), false);
        }
        setEnergy(stack, energy);
    }

    private boolean isActive(ItemStack stack) {
        return stack.getOrDefault(SolenoidDataComponents.ACTIVE.get(), false);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.solenoid.magnet_charm.state",
                isActive(stack) ? Component.translatable("message.solenoid.on").withStyle(ChatFormatting.GREEN)
                                : Component.translatable("message.solenoid.off").withStyle(ChatFormatting.RED))
                .withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("tooltip.solenoid.energy_stored", getEnergy(stack), getCapacity())
                .withStyle(ChatFormatting.AQUA));
    }

    public static void registerCapabilities() {
        EmfItemEnergyStorage.register(MagnetiteItems.MAGNET_CHARM.get(), CAPACITY, MAX_TRANSFER);
    }
}
