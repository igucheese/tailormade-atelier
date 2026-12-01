package com.tailormade.tailor.entities.blocks;

import com.mojang.serialization.MapCodec;
import com.tailormade.tailor.entities.blockentities.HangerEntity;
import com.tailormade.tailor.registries.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class HangerBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape SHAPE_NS = Block.box(0.0, 10.0, 3.0, 16.0, 16.0, 13.0);
    private static final VoxelShape SHAPE_WE = Block.box(3.0, 10.0, 0.0, 13.0, 16.0, 16.0);

    public HangerBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public static final MapCodec<HangerBlock> CODEC = simpleCodec(HangerBlock::new);

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        Direction facing = face.getAxis().isHorizontal() ? face.getClockWise() : context.getHorizontalDirection();
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return s.getValue(FACING).getAxis() == Direction.Axis.Z ? SHAPE_NS : SHAPE_WE;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }

    @Override
    protected boolean canSurvive(BlockState s, LevelReader level, BlockPos pos) {
        return true;
    }

    @Override
    protected BlockState updateShape(BlockState s, Direction dir, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return super.updateShape(s, dir, neighbor, level, pos, neighborPos);
    }

    private static Direction.Axis longAxis(BlockState s) {
        return s.getValue(FACING).getAxis();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HangerEntity(pos, state);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof HangerEntity be) {
            if (!level.isClientSide) for (ItemStack s : be.getStacks()) Block.popResource(level, pos, s.copy());
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide()) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof HangerEntity sbe) {
                Direction d = state.getValue(FACING);
                Direction right = placer.getDirection().getClockWise();
                sbe.setDirection(d.getClockWise().toString());
            }
        }
    }

    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide()) {
            if (stack.getItem() instanceof ArmorItem && stack.has(ModDataComponents.PATTERN_ID.get()) && level.getBlockEntity(pos) instanceof HangerEntity be) {
                int slot = slotAt(pos, hit, be, true);
                if (slot < 0 || be.isSlotEmpty(slot) != true) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
                if (be.isSlotEmpty(slot)) {
                    be.set(slot, stack);
                    if (!player.getAbilities().instabuild) stack.shrink(1);
                    level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
                    return ItemInteractionResult.sidedSuccess(level.isClientSide);
                }
            }
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            if (level.getBlockEntity(pos) instanceof HangerEntity be) {
                int slot = slotAt(pos, hit, be, false);
                if (slot < 0 || be.isSlotEmpty(slot) != false) return InteractionResult.PASS;
                if (!be.isSlotEmpty(slot)) {
                    player.getInventory().placeItemBackInInventory(be.take(slot));
                    return InteractionResult.sidedSuccess(level.isClientSide);
                }
            }
        }
        return InteractionResult.PASS;
    }

    private static int slotAt(BlockPos pos, BlockHitResult hit, HangerEntity be, boolean isAdding) {
        // 設置したハンガーの根本の面が be.direction に保存されている。西向きの面に設置したなら direction は東。
        // 根本を奥として、手前からスロット 0, 1, 2 とする。
        // プレイヤーが北を向いているときにハンガーにアクセスしたなら、左は0、右が2。南向きならば、左が2、右が0。
        // つまり、プレイヤーの向きの .getClockwise が be.direction と一致するなら左が0、 .getCounterClockwise が一致するなら右が0
        // どちらも一致しないなら横からみているので「手前」から。プレイヤーの向きと be.direction が同一なら 0 から。そうじゃないなら 2 から。
        Direction stick = Direction.byName(be.getDirection());
        if (stick == null) return -1;
        Direction.Axis axis = stick.getAxis();
        Direction face = hit.getDirection();

        if (face.getAxis() == axis) {
            boolean fromLow = face.getAxisDirection() == Direction.AxisDirection.NEGATIVE;
            for (int n = 0; n < HangerEntity.SLOT_COUNT; n++) {
                int i = fromLow ? n : HangerEntity.SLOT_COUNT - 1 - n;
                if (be.isSlotEmpty(i) == isAdding) return i;
            }
            return -1;
        }

        Vec3 local = hit.getLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
        double t = axis.choose(local.x, local.y, local.z);
        return Mth.clamp((int) (t * HangerEntity.SLOT_COUNT), 0, HangerEntity.SLOT_COUNT - 1);
    }
}