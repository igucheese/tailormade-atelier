package com.tailormade.tailor.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tailormade.tailor.utils.MannequinStylePreviewHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

import java.util.Objects;

public class TailorArmorRenderLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static ResourceLocation previewOverride = null;

    public static void setPreviewOverride(ResourceLocation tex) { previewOverride = tex; }
    public static ResourceLocation getPreviewOverride() { return previewOverride; }
    public static void clearPreviewOverride() { previewOverride = null; }
    private String lastPatternHash = null;

    public TailorArmorRenderLayer(
        RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, AbstractClientPlayer player, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        ResourceLocation texture = resolveTexture(player);
        if (texture == null) return;
        if (MannequinStylePreviewHelper.isHideArmor()) { return; }

        var parent = getParentModel();
        var tailor = createTailorModel(player);

        parent.copyPropertiesTo(tailor);
        tailor.jacket.copyFrom(tailor.body);
        tailor.leftSleeve.copyFrom(tailor.leftArm);
        tailor.rightSleeve.copyFrom(tailor.rightArm);
        tailor.leftPants.copyFrom(tailor.leftLeg);
        tailor.rightPants.copyFrom(tailor.rightLeg);
        tailor.setAllVisible(true);

        poseStack.pushPose();

        tailor.renderToBuffer(
                poseStack,
                bufferSource.getBuffer(RenderType.entityTranslucentCull(texture)),
                packedLight,
                OverlayTexture.NO_OVERLAY
        );
        poseStack.popPose();
    }
    private ResourceLocation resolveTexture(AbstractClientPlayer player) {
        if (previewOverride != null) return previewOverride;
        TailorTextureCompositor compositor = TailorTextureCompositor.getOrCreate(player.getUUID());
        return compositor.getOrUpdate(player);
    }

    private static PlayerModel<AbstractClientPlayer> createTailorModel(AbstractClientPlayer p) {
        boolean isSlim = p.getSkin().model() == PlayerSkin.Model.SLIM;
        MeshDefinition mesh = PlayerModel.createMesh(new CubeDeformation(0.1f), isSlim);
        return new PlayerModel<>(LayerDefinition.create(mesh, 64, 64).bakeRoot(), isSlim);
    }
}
