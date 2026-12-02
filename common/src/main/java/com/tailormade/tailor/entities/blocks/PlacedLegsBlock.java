package com.tailormade.tailor.entities.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.BaseEntityBlock;

public class PlacedLegsBlock extends PlacedStackBlock {
    public static final MapCodec<PlacedLegsBlock> CODEC = simpleCodec(PlacedLegsBlock::new);
    public PlacedLegsBlock(Properties p) { super(p); }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }
}
