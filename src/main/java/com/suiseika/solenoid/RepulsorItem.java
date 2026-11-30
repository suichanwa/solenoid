package com.suiseika.solenoid;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Rechargeable neodymium repulsor. Right-click emits a single magnetic repulsion pulse pushing back
 * mobs and deflecting projectiles. Passively deflects projectiles while held in inventory and
 * absorbs 75% of creeper blast damage.
 */
public class RepulsorItem extends EmfPoweredItem {
    public static final int CAPACITY = 30_000;
    public static final int MAX_TRANSFER = 1_000;
    public static final double RADIUS = 6.0;
    public static final double STRENGTH = 1.8;
    public static final double DEFLECT_SPEED = 1.5;
    public static final int PULSE_COST = 500;
    public static final int PASSIVE_CREEPER_COST = 100;
    public static final int PASSIVE_DEFLECT_COST = 50;
    public static final int COOLDOWN = 40;

    private static final ThreadLocal<Boolean> APPLYING_REDUCED_DAMAGE = ThreadLocal.withInitial(() -> false);

    public RepulsorItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getCapacity() {
        return CAPACITY;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level instanceof ServerLevel serverLevel) {
            int energy = getEnergy(stack);
            if (energy < PULSE_COST) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.6f, 1.2f);
                return InteractionResult.FAIL;
            }

            pulse(serverLevel, player);
            setEnergy(stack, energy - PULSE_COST);
            player.getCooldowns().addCooldown(stack, COOLDOWN);
        }

        player.swing(hand);
        return InteractionResult.SUCCESS;
    }

    private void pulse(ServerLevel level, Player player) {
        Vec3 center = player.position();
        AABB area = player.getBoundingBox().inflate(RADIUS);

        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != player && e.isAlive())) {
            Vec3 diff = target.position().subtract(center);
            double dist = diff.length();
            if (dist > RADIUS) continue;
            Vec3 horizontal = new Vec3(diff.x, 0.0, diff.z);
            Vec3 dir = horizontal.lengthSqr() < 1.0e-4 ? Vec3.ZERO : horizontal.normalize();
            double scale = STRENGTH * (1.0 - dist / RADIUS);
            Vec3 push = new Vec3(dir.x * scale, 0.35 * scale + 0.2, dir.z * scale);
            target.setDeltaMovement(target.getDeltaMovement().add(push));
            target.hurtMarked = true;
        }

        for (Projectile projectile : level.getEntitiesOfClass(Projectile.class, area, e -> e.isAlive())) {
            Vec3 diff = projectile.position().subtract(center);
            if (diff.lengthSqr() < 1.0e-4) continue;
            projectile.setDeltaMovement(diff.normalize().scale(DEFLECT_SPEED));
            projectile.setOwner(player);
            projectile.hurtMarked = true;
        }

        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                center.x, center.y + 1.0, center.z,
                60, RADIUS * 0.4, 0.4, RADIUS * 0.4, 0.6);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.0f, 0.6f);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        if (!(owner instanceof Player player)) {
            return;
        }

        int energy = getEnergy(stack);
        if (energy < PASSIVE_DEFLECT_COST) {
            return;
        }
        boolean activated = false;

        Vec3 center = player.position();
        AABB area = player.getBoundingBox().inflate(RADIUS);

        for (Projectile projectile : level.getEntitiesOfClass(Projectile.class, area,
                e -> e.isAlive() && e.getOwner() != player)) {
            if (energy >= PASSIVE_DEFLECT_COST && (projectile.getUUID().hashCode() & 0xFF) < 192) {
                Vec3 diff = projectile.position().subtract(center);
                if (diff.lengthSqr() >= 1.0e-4) {
                    projectile.setDeltaMovement(diff.normalize().scale(DEFLECT_SPEED));
                }
                projectile.setOwner(player);
                projectile.hurtMarked = true;

                energy -= PASSIVE_DEFLECT_COST;
                activated = true;
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        projectile.getX(), projectile.getY(), projectile.getZ(), 10, 0.2, 0.2, 0.2, 0.1);
            }
        }

        if (activated) {
            setEnergy(stack, energy);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.4f, 1.2f);
        }
    }

    public static boolean onAllowDamage(LivingEntity entity, DamageSource source, float amount) {
        if (APPLYING_REDUCED_DAMAGE.get() || !(entity instanceof Player player)) {
            return true;
        }
        if (!(source.getEntity() instanceof Creeper) || !(player.level() instanceof ServerLevel sl)) {
            return true;
        }

        ItemStack repulsorStack = findRepulsor(player);
        if (repulsorStack.isEmpty() || !(repulsorStack.getItem() instanceof RepulsorItem repulsor)) {
            return true;
        }

        int energy = repulsor.getEnergy(repulsorStack);
        if (energy < PASSIVE_CREEPER_COST) {
            return true;
        }

        repulsor.setEnergy(repulsorStack, energy - PASSIVE_CREEPER_COST);
        sl.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                player.getX(), player.getY() + 1.0, player.getZ(), 20, 0.3, 0.3, 0.3, 0.1);
        sl.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.0f, 0.8f);

        APPLYING_REDUCED_DAMAGE.set(true);
        try {
            player.hurtServer(sl, source, amount * 0.25f);
        } finally {
            APPLYING_REDUCED_DAMAGE.set(false);
        }
        return false;
    }

    private static ItemStack findRepulsor(Player player) {
        if (player.getMainHandItem().is(MagnetiteItems.REPULSOR.get())) return player.getMainHandItem();
        if (player.getOffhandItem().is(MagnetiteItems.REPULSOR.get())) return player.getOffhandItem();
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(MagnetiteItems.REPULSOR.get())) return s;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.solenoid.energy_stored", getEnergy(stack), getCapacity())
                .withStyle(ChatFormatting.AQUA));
    }

    public static void registerCapabilities() {
        EmfItemEnergyStorage.register(MagnetiteItems.REPULSOR.get(), CAPACITY, MAX_TRANSFER);
    }
}
