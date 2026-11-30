package com.suiseika.solenoid.gametest;

import com.suiseika.solenoid.Config;
import com.suiseika.solenoid.MagnetiteItems;
import com.suiseika.solenoid.OreProcessingItems;
import com.suiseika.solenoid.ProcessedForm;
import com.suiseika.solenoid.ProcessedOre;
import com.suiseika.solenoid.Solenoid;
import com.suiseika.solenoid.SolenoidDataComponents;
import com.suiseika.solenoid.SolenoidMenus;
import com.suiseika.solenoid.energy.CapacitorBlockEntity;
import com.suiseika.solenoid.energy.CrusherBlock;
import com.suiseika.solenoid.energy.CrusherBlockEntity;
import com.suiseika.solenoid.energy.EmfBlocks;
import com.suiseika.solenoid.energy.InductionFurnaceBlockEntity;
import com.suiseika.solenoid.energy.RechargerBlockEntity;
import com.suiseika.solenoid.energy.TubeMode;
import com.suiseika.solenoid.energy.VacuumTubeBlockEntity;
import com.suiseika.solenoid.recipe.SolenoidRecipes;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import team.reborn.energy.api.EnergyStorage;

public class SolenoidGameTests {

    @GameTest(maxTicks = 20)
    public void configAndRegistriesLoaded(GameTestHelper helper) {
        helper.assertTrue(Config.TUBE_EXTRACT_AMOUNT.getAsInt() > 0, "Config tube extract amount should be positive");
        helper.assertTrue(BuiltInRegistries.BLOCK.containsKey(Identifier.fromNamespaceAndPath(Solenoid.MODID, "crusher")),
                "Crusher block must be registered");
        helper.assertTrue(BuiltInRegistries.ITEM.containsKey(Identifier.fromNamespaceAndPath(Solenoid.MODID, "wrench")),
                "Wrench item must be registered");
        helper.assertTrue(BuiltInRegistries.RECIPE_TYPE.containsKey(Identifier.fromNamespaceAndPath(Solenoid.MODID, "crushing")),
                "Crushing recipe type must be registered");
        helper.assertTrue(SolenoidRecipes.CRUSHING_TYPE.get() != null, "Crushing recipe holder must be bound");
        helper.assertTrue(SolenoidMenus.CRUSHER_MENU.get() != null, "Crusher menu holder must be bound");
        helper.succeed();
    }

    @GameTest(maxTicks = 40)
    public void emfSourceCableCapacitorTransfer(GameTestHelper helper) {
        BlockPos sourcePos = new BlockPos(1, 2, 1);
        BlockPos cablePos = new BlockPos(2, 2, 1);
        BlockPos capPos = new BlockPos(3, 2, 1);

        helper.setBlock(sourcePos, EmfBlocks.EMF_SOURCE.get());
        helper.setBlock(cablePos, EmfBlocks.COPPER_CABLE.get());
        helper.setBlock(capPos, EmfBlocks.CAPACITOR.get());

        helper.succeedWhen(() -> {
            CapacitorBlockEntity capBe = helper.getBlockEntity(capPos, CapacitorBlockEntity.class);
            EnergyStorage storage = capBe.getEnergyHandler(null);
            helper.assertTrue(storage.getAmount() > 0,
                    "Capacitor should receive EMF through CopperCable; amount=" + storage.getAmount());
        });
    }

    @GameTest(maxTicks = 160)
    public void crusherProcessesRawMagnetite(GameTestHelper helper) {
        BlockPos sourcePos = new BlockPos(1, 2, 1);
        BlockPos crusherPos = new BlockPos(2, 2, 1);

        helper.setBlock(sourcePos, EmfBlocks.EMF_SOURCE.get());
        helper.setBlock(crusherPos, EmfBlocks.CRUSHER.get());

        CrusherBlockEntity crusherBe = helper.getBlockEntity(crusherPos, CrusherBlockEntity.class);
        crusherBe.getItemHandler().setStack(0, new ItemStack(MagnetiteItems.RAW_MAGNETITE.get(), 1));

        ItemStack expected = new ItemStack(
                OreProcessingItems.getItem(ProcessedOre.MAGNETITE, ProcessedForm.CRUSHED).get(), 2);

        helper.succeedWhen(() -> {
            ItemStack out = crusherBe.getItemHandler().getStack(1);
            helper.assertTrue(out.is(expected.getItem()) && out.getCount() == expected.getCount(),
                    "Crusher output expected 2x crushed_magnetite, got: " + out);
        });
    }

    @GameTest(maxTicks = 120)
    public void inductionFurnaceSmeltsOre(GameTestHelper helper) {
        BlockPos sourcePos = new BlockPos(1, 2, 1);
        BlockPos furnacePos = new BlockPos(2, 2, 1);

        helper.setBlock(sourcePos, EmfBlocks.EMF_SOURCE.get());
        helper.setBlock(furnacePos, EmfBlocks.INDUCTION_FURNACE.get());

        InductionFurnaceBlockEntity furnaceBe = helper.getBlockEntity(furnacePos, InductionFurnaceBlockEntity.class);
        furnaceBe.getItemHandler().setStack(0, new ItemStack(MagnetiteItems.RAW_MAGNETITE.get(), 1));

        helper.succeedWhen(() -> {
            ItemStack out = furnaceBe.getItemHandler().getStack(1);
            helper.assertTrue(out.is(MagnetiteItems.MAGNETITE_INGOT.get()) && out.getCount() >= 1,
                    "Induction furnace expected >=1 magnetite_ingot, got: " + out);
        });
    }

    @GameTest(maxTicks = 60)
    public void rechargerChargesEmfItem(GameTestHelper helper) {
        BlockPos sourcePos = new BlockPos(1, 2, 1);
        BlockPos rechargerPos = new BlockPos(2, 2, 1);

        helper.setBlock(sourcePos, EmfBlocks.EMF_SOURCE.get());
        helper.setBlock(rechargerPos, EmfBlocks.RECHARGER.get());

        RechargerBlockEntity rechargerBe = helper.getBlockEntity(rechargerPos, RechargerBlockEntity.class);
        ItemStack generator = new ItemStack(MagnetiteItems.FORCE_FIELD_GENERATOR.get());
        rechargerBe.getItemHandler().setStack(0, generator);

        helper.succeedWhen(() -> {
            ItemStack inSlot = rechargerBe.getItemHandler().getStack(0);
            int stored = inSlot.getOrDefault(SolenoidDataComponents.EMF_ENERGY.get(), 0);
            EnergyStorage itemEnergy = EnergyStorage.ITEM.find(inSlot, ContainerItemContext.withConstant(inSlot));
            helper.assertTrue(stored > 0 && itemEnergy != null && itemEnergy.getAmount() > 0,
                    "Recharger should charge EMF item via Team Reborn Energy API; stored=" + stored);
        });
    }

    @GameTest(maxTicks = 140)
    public void vacuumTubeExtractsAndRoutesItems(GameTestHelper helper) {
        BlockPos srcChestPos = new BlockPos(1, 2, 1);
        BlockPos tube1Pos = new BlockPos(2, 2, 1);
        BlockPos tube2Pos = new BlockPos(3, 2, 1);
        BlockPos dstChestPos = new BlockPos(4, 2, 1);
        BlockPos sourcePos = new BlockPos(2, 3, 1);

        helper.setBlock(srcChestPos, Blocks.CHEST);
        helper.setBlock(tube1Pos, EmfBlocks.VACUUM_TUBE.get());
        helper.setBlock(tube2Pos, EmfBlocks.VACUUM_TUBE.get());
        helper.setBlock(dstChestPos, Blocks.CHEST);
        helper.setBlock(sourcePos, EmfBlocks.EMF_SOURCE.get());

        ChestBlockEntity srcChest = helper.getBlockEntity(srcChestPos, ChestBlockEntity.class);
        srcChest.setItem(0, new ItemStack(MagnetiteItems.RAW_MAGNETITE.get(), 1));

        VacuumTubeBlockEntity tube1 = helper.getBlockEntity(tube1Pos, VacuumTubeBlockEntity.class);
        while (tube1.getSideMode(Direction.WEST) != TubeMode.EXTRACT) {
            tube1.cycleSideMode(Direction.WEST);
        }

        helper.succeedWhen(() -> {
            ChestBlockEntity dstChest = helper.getBlockEntity(dstChestPos, ChestBlockEntity.class);
            ItemStack moved = dstChest.getItem(0);
            helper.assertTrue(moved.is(MagnetiteItems.RAW_MAGNETITE.get()) && moved.getCount() == 1,
                    "Vacuum tube should move raw_magnetite to destination chest, found: " + moved);
        });
    }

    @GameTest(maxTicks = 20)
    public void forceFieldGeneratorAbsorbsDamage(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos standPos = helper.absolutePos(new BlockPos(2, 2, 2));
        player.setPos(standPos.getX() + 0.5, standPos.getY(), standPos.getZ() + 0.5);

        ItemStack ff = new ItemStack(MagnetiteItems.FORCE_FIELD_GENERATOR.get());
        ff.set(SolenoidDataComponents.ACTIVE.get(), true);
        ff.set(SolenoidDataComponents.EMF_ENERGY.get(), 5000);
        player.getInventory().setItem(0, ff);

        float healthBefore = player.getHealth();
        boolean hurt = player.hurtServer(helper.getLevel(), helper.getLevel().damageSources().magic(), 4.0f);
        int remainingEnergy = player.getInventory().getItem(0).getOrDefault(SolenoidDataComponents.EMF_ENERGY.get(), 0);

        helper.assertFalse(hurt, "Force field generator should cancel incoming damage via ServerLivingEntityEvents.ALLOW_DAMAGE");
        helper.assertTrue(player.getHealth() == healthBefore, "Player health should stay unchanged");
        helper.assertTrue(remainingEnergy < 5000, "Force field generator should consume EMF energy; remaining=" + remainingEnergy);
        helper.succeed();
    }

    @GameTest(maxTicks = 20)
    public void wrenchCyclesTubeAndRotatesMachine(GameTestHelper helper) {
        BlockPos tubePos = new BlockPos(1, 2, 1);
        BlockPos crusherPos = new BlockPos(3, 2, 1);

        helper.setBlock(tubePos, EmfBlocks.VACUUM_TUBE.get());
        helper.setBlock(crusherPos, EmfBlocks.CRUSHER.get().defaultBlockState().setValue(CrusherBlock.FACING, Direction.NORTH));

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MagnetiteItems.WRENCH.get()));

        BlockPos absTube = helper.absolutePos(tubePos);
        UseOnContext tubeCtx = new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absTube), Direction.NORTH, absTube, false));
        MagnetiteItems.WRENCH.get().useOn(tubeCtx);

        VacuumTubeBlockEntity tubeBe = helper.getBlockEntity(tubePos, VacuumTubeBlockEntity.class);
        helper.assertTrue(tubeBe.getSideMode(Direction.NORTH) == TubeMode.EXTRACT,
                "Wrench on tube NORTH center should cycle INSERT -> EXTRACT, got: " + tubeBe.getSideMode(Direction.NORTH));

        BlockPos absCrusher = helper.absolutePos(crusherPos);
        UseOnContext crusherCtx = new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absCrusher), Direction.UP, absCrusher, false));
        MagnetiteItems.WRENCH.get().useOn(crusherCtx);

        Direction newFacing = helper.getBlockState(crusherPos).getValue(CrusherBlock.FACING);
        helper.assertTrue(newFacing == Direction.EAST,
                "Wrench on Crusher facing NORTH should rotate clockwise to EAST, got: " + newFacing);
        helper.succeed();
    }
}
