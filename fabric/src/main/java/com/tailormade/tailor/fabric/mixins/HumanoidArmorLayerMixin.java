package com.tailormade.tailor.fabric.mixins;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tailormade.tailor.client.renderer.TailorHumanoidArmorLayer;
import com.tailormade.tailor.registries.ModDataComponents;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = HumanoidArmorLayer.class, priority = 500)
public abstract class HumanoidArmorLayerMixin {
    @WrapWithCondition(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;)V"
            )
    )
    private boolean tailormade$shouldRenderPiece(
            HumanoidArmorLayer<?, ?, ?> self,
            PoseStack poseStack,
            MultiBufferSource buffer,
            LivingEntity entity,
            EquipmentSlot slot, int light,
            HumanoidModel<?> model
    ) {
        if (!(self instanceof TailorHumanoidArmorLayer<?, ?, ?>)) return true;
        ItemStack stack = entity.getItemBySlot(slot);
        return stack.isEmpty() || !stack.has(ModDataComponents.PATTERN_ID.get());
    }
}