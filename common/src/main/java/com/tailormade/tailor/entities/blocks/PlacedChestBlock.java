package com.tailormade.tailor.entities.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.BaseEntityBlock;

public class PlacedChestBlock extends PlacedStackBlock {
    public static final MapCodec<PlacedChestBlock> CODEC = simpleCodec(PlacedChestBlock::new);
    public PlacedChestBlock(Properties p) { super(p); }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }
}
