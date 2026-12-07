package com.tailormade.tailor.mixins;

import com.tailormade.tailor.utils.MannequinStylePreviewHelper;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.tailormade.tailor.utils.GeneralService.hasTailored;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {
    @Inject(method = "setModelProperties", at = @At("TAIL"))
    private void tailormade$hideOverlay(AbstractClientPlayer player, CallbackInfo ci) {
        PlayerModel<AbstractClientPlayer> m = ((PlayerRenderer)(Object)this).getModel();

        // プレビュー画面
        if (MannequinStylePreviewHelper.isHideOverlays()) {
            m.jacket.visible = false;
            m.leftSleeve.visible = false;
            m.rightSleeve.visible = false;
            m.leftPants.visible = false;
            m.rightPants.visible = false;

            m.leftArm.visible = true;
            m.rightArm.visible = true;
            m.leftLeg.visible = true;
            m.rightLeg.visible = true;
        }

        // if (hasTailored(player, EquipmentSlot.HEAD))  m.hat.visible = false; // 一旦頭部分はオーバーレイも表示にしておく…髪の表現とかあるし！
        if (hasTailored(player, EquipmentSlot.CHEST)) {
            m.jacket.visible = false;
            m.leftSleeve.visible = false;
            m.rightSleeve.visible = false;
            m.leftArm.visible = true;
            m.rightArm.visible = true;
        }
        if (hasTailored(player, EquipmentSlot.LEGS))  {
            m.leftPants.visible = false;
            m.rightPants.visible = false;
            m.leftLeg.visible = true;
            m.rightLeg.visible = true;
        }
    }
}
