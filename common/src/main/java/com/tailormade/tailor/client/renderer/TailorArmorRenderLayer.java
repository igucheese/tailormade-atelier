package com.tailormade.tailor.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tailormade.tailor.utils.MannequinStylePreviewHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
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

public class TailorArmorRenderLayer<T extends LivingEntity, M extends HumanoidModel<T>>
        extends RenderLayer<T, M> {

    private static ResourceLocation previewOverride = null;

    public static void setPreviewOverride(ResourceLocation tex) { previewOverride = tex; }
    public static ResourceLocation getPreviewOverride() { return previewOverride; }
    public static void clearPreviewOverride() { previewOverride = null; }

    public TailorArmorRenderLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                       T entity, float limbSwing, float limbSwingAmount, float partialTick,
                       float ageInTicks, float netHeadYaw, float headPitch) {
        ResourceLocation texture = resolveTexture(entity);
        if (texture == null) return;
        if (MannequinStylePreviewHelper.isHideArmor()) return;

        var parent = getParentModel();
        var tailor = tailorModel(player, RenderingHelper.skinHasHatOverlay(player));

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
    private ResourceLocation resolveTexture(T entity) {
        if (previewOverride != null) return previewOverride;
        if (!TailorTextureCompositor.hasAnyTailorGear(entity) && !TailorTextureCompositor.isCached(entity.getUUID())) return null;
        return TailorTextureCompositor.getOrCreate(entity.getUUID()).getOrUpdate(entity);
    }

    private final PlayerModel<AbstractClientPlayer>[] models = new PlayerModel[4];
    private PlayerModel<AbstractClientPlayer> tailorModel(AbstractClientPlayer p, boolean hatThick) {
        boolean isSlim = p.getSkin().model() == PlayerSkin.Model.SLIM;
        int i = (isSlim ? 1 : 0) + (hatThick ? 2 : 0);
        if (models[i] == null) models[i] = createTailorModel(isSlim, hatThick);
        return models[i];
    }
    private static PlayerModel<AbstractClientPlayer> createTailorModel(boolean isSlim, boolean hasHat) {
        float base = 0.1f;
        float hat  = hasHat ? 0.8f : 0.1f;
        MeshDefinition mesh = PlayerModel.createMesh(new CubeDeformation(base), isSlim);
        mesh.getRoot().addOrReplaceChild(
                "hat",
                CubeListBuilder.create().texOffs(32, 0).addBox(-4f, -8f, -4f, 8f, 8f, 8f, new CubeDeformation(hat)),
                PartPose.ZERO
        );
        return new PlayerModel<>(LayerDefinition.create(mesh, 64, 64).bakeRoot(), isSlim);
    }    
}
