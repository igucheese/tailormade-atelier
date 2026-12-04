package com.tailormade.tailor.neoforge.compat;

import lain.mods.cos.api.CosArmorAPI;
import lain.mods.cos.api.inventory.CAStacksBase;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class CosmeticArmorProvider {
    public static ItemStack get(Player player, EquipmentSlot slot) {
        try {
            CAStacksBase stacks = CosArmorAPI.getCAStacksClient(player.getUUID());
            return stacks.getStackInSlot(slot.getIndex());
        } catch (Throwable t) {
            return ItemStack.EMPTY;
        }
    }
}
