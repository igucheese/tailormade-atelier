package com.tailormade.tailor.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tailormade.tailor.data.constants.PatternType;
import com.tailormade.tailor.entities.blockentities.PlacedArmorBlockEntity;
import com.tailormade.tailor.entities.blocks.PlacedArmorBlock;
import com.tailormade.tailor.entities.blocks.PlacedStackBlock;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class PlacedArmorRenderer implements BlockEntityRenderer<PlacedArmorBlockEntity> {
    private final PlayerModel<LivingEntity> model;

    public PlacedArmorRenderer(BlockEntityRendererProvider.Context ctx) {
        model = new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER), false);
        model.young = false;
        model.rightLeg.setPos(-3.5F, 12.0F, 0.0F);
        model.rightPants.copyFrom(model.rightLeg);
        model.leftLeg.setPos(3.5F, 12.0F, 0.0F);
        model.leftPants.copyFrom(model.leftLeg);
    }

    private void selectParts(PatternType type) {
        model.setAllVisible(false);
        switch (type) {
            case HEAD  -> { model.head.visible = true; model.hat.visible = true; }
            case CHEST -> { model.body.visible = true; model.jacket.visible = true; }
            case LEGS  -> showLegs(2.0F);
            case FEET  -> showLegs(3.5F);
        }
    }

    private void showLegs(float spacing) {
        model.rightLeg.setPos(-spacing, 12.0F, 0.0F);   model.leftLeg.setPos(spacing, 12.0F, 0.0F);
        model.rightPants.copyFrom(model.rightLeg);      model.leftPants.copyFrom(model.leftLeg);
        model.rightLeg.visible = model.leftLeg.visible = true;
        model.rightPants.visible = model.leftPants.visible = true;
    }

    @Override
    public void render(PlacedArmorBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        boolean lying = be.getBlockState().getBlock() instanceof PlacedStackBlock;
        Direction facing = be.getBlockState().getValue(PlacedArmorBlock.FACING);
        List<ItemStack> stacks = be.getStacks();

        for (int i = 0; i < stacks.size(); i++) {
            ItemStack stack = stacks.get(i);
            if (!(stack.getItem() instanceof ArmorItem armor)) continue;
            PatternType type = TailorTextureCompositor.equipmentSlotToPatternType(armor.getEquipmentSlot());
            ResourceLocation tex = PlacedArmorTextures.get(stack);
            if (type == null || tex == null) continue;

            selectParts(type);
            pose.pushPose();
            pose.translate(0.5, 0.0, 0.5);
            if (lying) {
                pose.translate(0.0, (i * 4 + 2) / 16.0, 0.0);
                pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
                pose.mulPose(Axis.XP.rotationDegrees(90.0F));
                pose.translate(0.0, type == PatternType.CHEST ? -1.126 : -0.376, 0.0);
            } else {
                if (type == PatternType.HEAD) pose.translate(0.0, -1.5, 0.0);
                pose.mulPose(Axis.YP.rotationDegrees(180.0F - facing.toYRot()));
            }
            pose.scale(-1.0F, -1.0F, 1.0F);
            pose.translate(0.0, -1.501, 0.0);
            model.renderToBuffer(pose, buffer.getBuffer(RenderType.entityTranslucent(tex)), light, OverlayTexture.NO_OVERLAY, -1);
            pose.popPose();
        }
    }
}