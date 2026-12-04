package com.tailormade.tailor.compat;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class CosmeticArmorCompat {
    public interface Provider {
        ItemStack getCosmeticStack(Player player, EquipmentSlot slot);
    }
    private static Provider provider = (p, s) -> ItemStack.EMPTY;
    public static void setProvider(Provider p) { provider = p; }
    public static ItemStack getCosmeticStack(Player player, EquipmentSlot slot) {
        return provider.getCosmeticStack(player, slot);
    }
}
