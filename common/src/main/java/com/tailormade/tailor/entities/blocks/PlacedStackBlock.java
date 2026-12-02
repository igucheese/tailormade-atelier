package com.tailormade.tailor.entities.blocks;

import com.tailormade.tailor.entities.blockentities.PlacedArmorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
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

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            BlockEntity be = level.getBlockEntity(pos);
            BlockState clicked = level.getBlockState(pos);
            if (be instanceof PlacedArmorBlockEntity sbe) {
                if (sbe.size() <= 1) return InteractionResult.SUCCESS;
                ItemStack latest = sbe.pop();
                level.setBlock(pos, clicked.setValue(PlacedStackBlock.LAYERS, sbe.size()), Block.UPDATE_ALL);

                if (!player.addItem(latest.copy())) {
                    player.drop(latest.copy(), false);
                }
                level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
