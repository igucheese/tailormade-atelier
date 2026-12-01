package com.tailormade.tailor.entities.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PlacedBootsBlock extends PlacedArmorBlock {
    public static final MapCodec<PlacedBootsBlock> CODEC = simpleCodec(PlacedBootsBlock::new);
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 6, 15);

    public PlacedBootsBlock(Properties p) { super(p); }

    @Override
    protected VoxelShape shapeFor(BlockState s) { return SHAPE; }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }
}
