package com.tailormade.tailor.utils.placing;

import com.tailormade.tailor.entities.blockentities.PlacedArmorBlockEntity;
import com.tailormade.tailor.entities.blocks.PlacedArmorBlock;
import com.tailormade.tailor.entities.blocks.PlacedBootsBlock;
import com.tailormade.tailor.entities.blocks.PlacedStackBlock;
import com.tailormade.tailor.registries.ModBlocks;
import com.tailormade.tailor.registries.ModDataComponents;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.InteractionEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class ArmorPlacementHandler {
    private ArmorPlacementHandler() {}

    public static void init() {
        InteractionEvent.RIGHT_CLICK_BLOCK.register(ArmorPlacementHandler::onRightClickBlock);
    }

    private static Block blockFor(ArmorItem.Type type) {
        return switch (type) {
            case HELMET -> ModBlocks.PLACED_HAT.get();
            case CHESTPLATE -> ModBlocks.PLACED_CHEST.get();
            case LEGGINGS -> ModBlocks.PLACED_LEGS.get();
            case BOOTS -> ModBlocks.PLACED_BOOTS.get();
            default -> null;
        };
    }

    private static EventResult onRightClickBlock(Player player, InteractionHand hand, BlockPos pos, Direction face) {
        if (hand != InteractionHand.MAIN_HAND || !player.isShiftKeyDown() || face != Direction.UP) return EventResult.pass();

        ItemStack held = player.getItemInHand(hand);
        if (!(held.getItem() instanceof ArmorItem armor)) return EventResult.pass();
        Block block = blockFor(armor.getType());
        if (block == null) return EventResult.pass();
        if (!held.has(ModDataComponents.PATTERN_ID.get())) return EventResult.pass();

        Level level = player.level();
        BlockState clicked = level.getBlockState(pos);

        // 重ね置きの場合
        // 同じ種類なら重ね置きOK
        if (block instanceof PlacedStackBlock && clicked.is(block)) {
            if (!(level.getBlockEntity(pos) instanceof PlacedArmorBlockEntity be)) return EventResult.pass();
            if (be.size() >= PlacedStackBlock.MAX_LAYERS) return EventResult.interruptFalse();
            if (!level.isClientSide) {
                be.push(held);
                level.setBlock(pos, clicked.setValue(PlacedStackBlock.LAYERS, be.size()), Block.UPDATE_ALL);
                finishPlacement(player, hand, held, level, pos);
            }
            return EventResult.interruptTrue();
        }

        if (face != Direction.UP) return EventResult.pass();
        BlockPos placePos = pos.above();
        if (!level.getBlockState(placePos).canBeReplaced()) return EventResult.pass();
        Direction direction = player.getDirection();
        if (armor.getType().equals(ArmorItem.Type.HELMET) || armor.getType().equals(ArmorItem.Type.BOOTS)) {
            direction = direction.getOpposite();
        }
        BlockState state = block.defaultBlockState().setValue(PlacedArmorBlock.FACING, direction);
        if (!state.canSurvive(level, placePos)) return EventResult.pass();

        if (!level.isClientSide) {
            level.setBlock(placePos, state, Block.UPDATE_ALL);
            if (level.getBlockEntity(placePos) instanceof PlacedArmorBlockEntity be) be.push(held);
            finishPlacement(player, hand, held, level, placePos);
        }
        return EventResult.interruptTrue();
    }

    private static void finishPlacement(Player player, InteractionHand hand, ItemStack held, Level level, BlockPos pos) {
        if (!player.getAbilities().instabuild) held.shrink(1);
        level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
        player.swing(hand, true);
    }
}
