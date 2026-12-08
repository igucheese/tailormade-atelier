package com.tailormade.tailor.mixins;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tailormade.tailor.registries.ModDataComponents;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public abstract class IaCompatHumanoidArmorLayerMixin {
    @Inject(
            method = "immersiveArmors$renderPieces",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private void tailormade$skipIaPieces(
            PoseStack matrices,
            MultiBufferSource buffers,
            int light,
            LivingEntity entity,
            float tickDelta,
            EquipmentSlot slot,
            CallbackInfo ci
    ) {
        ItemStack stack = entity.getItemBySlot(slot);
        if (!stack.isEmpty() && stack.has(ModDataComponents.PATTERN_ID.get())) {
            ci.cancel();
        }
    }
}