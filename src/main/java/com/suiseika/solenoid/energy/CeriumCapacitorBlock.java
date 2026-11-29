package com.suiseika.solenoid.energy;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Tier 2 Cerium-Doped Capacitor block. Shares facing, comparator output, and GUI plumbing with
 * {@link CapacitorBlock}, backed by {@link CeriumCapacitorBlockEntity}.
 */
public class CeriumCapacitorBlock extends CapacitorBlock {
    public static final MapCodec<CeriumCapacitorBlock> CODEC = simpleCodec(CeriumCapacitorBlock::new);

    public CeriumCapacitorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockEntityType<? extends CapacitorBlockEntity> getBlockEntityType() {
        return EmfBlocks.CERIUM_CAPACITOR_BE.get();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CeriumCapacitorBlockEntity(pos, state);
    }
}
