package com.tailormade.tailor.utils;

import com.tailormade.tailor.Tailormade;
import com.tailormade.tailor.data.*;
import com.tailormade.tailor.data.constants.PatternType;
import com.tailormade.tailor.data.records.DesignDataRecord;
import com.tailormade.tailor.data.records.LayerData;
import com.tailormade.tailor.data.records.PixelData;
import com.tailormade.tailor.entities.items.PatternItem;
import com.tailormade.tailor.registries.ModDataComponents;
import com.tailormade.tailor.registries.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.UUID;

import static com.tailormade.tailor.data.constants.PatternType.*;

public class PatternDataSaver {
    public static boolean isValidSize(ItemStack stack, PixelData pixelData, PatternItem patternItem) {
        int[] incomingPixels = pixelData.pixels();
        int[] expectedSize = patternItem.getPatternType(stack).getTextureSize();
        int expectedLen = expectedSize[0] * expectedSize[1];
        if (incomingPixels.length != expectedLen) {
            Tailormade.LOGGER.warn(
                    "SavePattern: ピクセルデータのサイズが不正です (期待値={}, 実際の値={})",
                    expectedLen, incomingPixels.length
            );
            return false;
        }
        return true;
    }

    public static DesignDataRecord saveDeign(ServerLevel level, ItemStack stack, PixelData pixelData, List<LayerData> layers, PatternItem patternItem, UUID designer, String patternName, boolean isSlim, boolean isLocked, boolean showOverlay) {
        return saveDeign(level, stack, pixelData, layers, patternItem, designer, patternName, designer, isSlim, isLocked, showOverlay);
    }

    public static DesignDataRecord saveDeign(ServerLevel level, ItemStack stack, PixelData pixelData, List<LayerData> layers, PatternItem patternItem, UUID designer, String patternName, UUID originalDesigner, boolean isSlim, boolean isLocked, boolean showOverlay) {
        return saveDeign(level, stack, pixelData, layers, patternItem, designer, patternName, originalDesigner, false, false, false, isSlim, isLocked, showOverlay);
    }

    public static DesignDataRecord saveDeign(ServerLevel level, ItemStack stack, PixelData pixelData, List<LayerData> layers, PatternItem patternItem, UUID designer, String patternName, UUID originalDesigner, boolean isCopied, boolean isExtracted, boolean isImported, boolean isSlim, boolean isLocked, boolean showOverlay) {
        try {
            int[] incomingPixels = pixelData.pixels();

            String existingUuid = stack.get(ModDataComponents.PATTERN_ID.get());
            UUID uuid;
            if (existingUuid == null || existingUuid.isBlank()) {
                uuid = UUID.randomUUID();
            } else {
                uuid = UUID.fromString(existingUuid);
            }
            PatternType type = patternItem.getPatternType(stack);
            DesignDataRecord newDesign = new DesignDataRecord(
                    uuid,
                    new PixelData(incomingPixels),
                    layers,
                    designer,
                    patternName,
                    type.getType(),
                    isLocked,
                    originalDesigner,
                    isSlim,
                    showOverlay
            );
            DesignData.get(level).addDesign(newDesign);

            stack.set(ModDataComponents.PATTERN_ID.get(), newDesign.uuid().toString());
            stack.set(ModDataComponents.OWNER_ID.get(), designer.toString());
            if (!patternName.isBlank()) {
                stack.set(ModDataComponents.PATTERN_NAME.get(), patternName);
                stack.set(DataComponents.CUSTOM_NAME, Component.literal(patternName));
            }
            if (isCopied) {
                stack.set(ModDataComponents.IS_COPIED.get(), true);
            }
            if (isExtracted) {
                stack.set(ModDataComponents.IS_EXTRACTED.get(), true);
            }
            if (isImported) {
                stack.set(ModDataComponents.IS_IMPORTED.get(), true);
            }
            if (isLocked) {
                stack.set(ModDataComponents.IS_LOCKED.get(), true);
            }
            stack.set(ModDataComponents.SHOW_OVERLAY.get(), showOverlay);

            return newDesign;
        } catch (Exception e) {
            Tailormade.LOGGER.error("[PatternDataSaver.saveDesign] エラーが発生しました: {}", e.getMessage());
            return null;
        }
    }

    public static PatternType typeFromString(String patternStr) {
        PatternType type = null;
        switch (patternStr) {
            case "head" -> type = HEAD;
            case "chest" -> type = CHEST;
            case "legs" -> type = LEGS;
            case "feet" -> type = FEET;
        }
        return type;
    }

    public static PatternItem convertToSpecificPatternItem(PatternType patternType) {
        // 元のスタックを対応する部位専用の型紙に変換する
        PatternItem newPatternItem = null;
        switch (patternType) {
            case HEAD -> newPatternItem = ModItems.PATTERN_HELMET.get();
            case CHEST -> newPatternItem = ModItems.PATTERN_CHESTPLATE.get();
            case LEGS -> newPatternItem = ModItems.PATTERN_LEGGINGS.get();
            case FEET -> newPatternItem = ModItems.PATTERN_BOOTS.get();
        }
        if (newPatternItem == null) return null;
        return newPatternItem;
    }
}
