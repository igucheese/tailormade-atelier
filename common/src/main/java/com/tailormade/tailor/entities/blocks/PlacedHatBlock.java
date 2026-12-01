package com.tailormade.tailor.entities.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PlacedHatBlock extends PlacedArmorBlock {
    public static final MapCodec<PlacedHatBlock> CODEC = simpleCodec(PlacedHatBlock::new);
    public static final float STAND_HEIGHT = 0.5F;
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(6, 0, 6, 10, 8, 10),
            Block.box(4, 0, 4, 12, 8, 12));
    public PlacedHatBlock(Properties p) { super(p); }

    @Override
    protected VoxelShape shapeFor(BlockState s) { return SHAPE; }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }

    @Override protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
}
