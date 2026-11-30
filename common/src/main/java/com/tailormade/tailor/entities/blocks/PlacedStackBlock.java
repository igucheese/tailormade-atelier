package com.tailormade.tailor.entities.blocks;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class PlacedStackBlock extends PlacedArmorBlock {
    public static final int MAX_LAYERS = 4;
    public static final IntegerProperty LAYERS = IntegerProperty.create("layers", 1, MAX_LAYERS);

    protected PlacedStackBlock(Properties props) {
        super(props);
        registerDefaultState(defaultBlockState().setValue(LAYERS, 1));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        super.createBlockStateDefinition(b);
        b.add(LAYERS);
    }

    @Override protected VoxelShape shapeFor(BlockState s) {
        int h = s.getValue(LAYERS) * 4;
        return s.getValue(FACING).getAxis() == Direction.Axis.Z
                ? Block.box(4, 0, 2, 12, h, 14)
                : Block.box(2, 0, 4, 14, h, 12);
    }
}
