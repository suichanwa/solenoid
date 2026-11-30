package com.suiseika.solenoid;

import com.suiseika.solenoid.SolenoidRegistry.BlockHolder;
import com.suiseika.solenoid.SolenoidRegistry.ItemHolder;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;

public class MagnetiteBlocks {

    // ---- Ore blocks ----

    public static final BlockHolder<Block> MAGNETITE_ORE = SolenoidRegistry.registerSimpleBlock(
            "magnetite_ore",
            p -> p.strength(3.0f, 3.0f).requiresCorrectToolForDrops().sound(SoundType.STONE)
    );

    public static final ItemHolder<BlockItem> MAGNETITE_ORE_ITEM = SolenoidRegistry.registerSimpleBlockItem(
            MAGNETITE_ORE
    );

    public static final BlockHolder<Block> DEEPSLATE_MAGNETITE_ORE = SolenoidRegistry.registerSimpleBlock(
            "deepslate_magnetite_ore",
            p -> p.strength(4.5f, 3.0f).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE)
    );

    public static final ItemHolder<BlockItem> DEEPSLATE_MAGNETITE_ORE_ITEM = SolenoidRegistry.registerSimpleBlockItem(
            DEEPSLATE_MAGNETITE_ORE
    );

    public static final BlockHolder<Block> MONAZITE_ORE = SolenoidRegistry.registerSimpleBlock(
            "monazite_ore",
            p -> p.strength(3.0f, 3.0f).requiresCorrectToolForDrops().sound(SoundType.STONE)
    );

    public static final ItemHolder<BlockItem> MONAZITE_ORE_ITEM = SolenoidRegistry.registerSimpleBlockItem(
            MONAZITE_ORE
    );

    public static final BlockHolder<Block> DEEPSLATE_MONAZITE_ORE = SolenoidRegistry.registerSimpleBlock(
            "deepslate_monazite_ore",
            p -> p.strength(4.5f, 3.0f).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE)
    );

    public static final ItemHolder<BlockItem> DEEPSLATE_MONAZITE_ORE_ITEM = SolenoidRegistry.registerSimpleBlockItem(
            DEEPSLATE_MONAZITE_ORE
    );

    public static void register() {}
}
