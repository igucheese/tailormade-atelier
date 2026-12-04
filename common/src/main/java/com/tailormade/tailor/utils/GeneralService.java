package com.tailormade.tailor.utils;

import com.tailormade.tailor.compat.CosmeticArmorCompat;
import com.tailormade.tailor.data.constants.PatternType;
import com.tailormade.tailor.data.records.GlobalPlayer;
import com.tailormade.tailor.data.records.PixelData;
import com.tailormade.tailor.registries.ModDataComponents;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.tailormade.tailor.utils.DesignAccessor.getPixelDataFromId;
import static java.lang.Integer.max;
import static java.lang.Integer.min;

public class GeneralService {
    public static List<ServerPlayer> getPlayers(ServerLevel level) {
        PlayerList playerList = level.getServer().getPlayerList();
        return playerList.getPlayers();
    }

    public static GlobalPlayer composeNewPlayer(UUID uuid, String name) {
        return new GlobalPlayer(uuid, name);
    }

    private static ItemStack getVisibleStack(AbstractClientPlayer player, EquipmentSlot slot) {
        ItemStack cosmetic = CosmeticArmorCompat.getCosmeticStack(player, slot);
        return cosmetic.isEmpty() ? player.getItemBySlot(slot) : cosmetic;
    }

    public static boolean hasTailored(AbstractClientPlayer player, EquipmentSlot slot) {
        ItemStack stack = getVisibleStack(player, slot);
        if (stack.isEmpty()) return false;
        String patternId = stack.get(ModDataComponents.PATTERN_ID.get());
        if (patternId == null || patternId.isBlank()) return false;
        boolean showOverlay = Boolean.TRUE.equals(stack.get(ModDataComponents.SHOW_OVERLAY.get()));
        if (showOverlay) return false;
        PixelData pd = getPixelDataFromId(patternId);
        if (pd == null) return false;
        return true;
    }
}
