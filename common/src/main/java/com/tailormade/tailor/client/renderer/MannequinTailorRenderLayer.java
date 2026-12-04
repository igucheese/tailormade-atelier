package com.tailormade.tailor.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tailormade.tailor.client.model.MannequinModel;
import com.tailormade.tailor.data.constants.PatternType;
import com.tailormade.tailor.data.records.DesignDataRecord;
import com.tailormade.tailor.entities.blockentities.MannequinEntity;
import com.tailormade.tailor.registries.ModDataComponents;
import com.tailormade.tailor.utils.DesignAccessor;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;

import java.util.EnumMap;
import java.util.Map;

import static com.tailormade.tailor.Tailormade.MODID;
import static com.tailormade.tailor.utils.DesignAccessor.getPixelDataFromId;

public class MannequinTailorRenderLayer extends RenderLayer<MannequinEntity, MannequinModel> {
    public MannequinTailorRenderLayer(RenderLayerParent<MannequinEntity, MannequinModel> parent, EntityRendererProvider.Context ctx) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, MannequinEntity entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        int fullLight = LightTexture.pack(15, 15);

        poseStack.pushPose();
        poseStack.scale(1.001F, 1.001F, 1.001F);

        getParentModel().renderBase(
                poseStack,
                bufferSource.getBuffer(RenderType.armorCutoutNoCull(
                        ResourceLocation.fromNamespaceAndPath(MODID, "textures/block/mannequin.png")
                )),
                fullLight,
                OverlayTexture.NO_OVERLAY,
                -1
        );

        Map<PatternType, int[]> pixelMap = collectPixelData(entity);
        if (!pixelMap.isEmpty()) {
            TailorTextureCompositor compositor = TailorTextureCompositor.getOrCreate(entity.getUUID());
            var parent = getParentModel();
            MannequinModel mannequin = mannequinModel(entity);
            parent.copyPropertiesTo(mannequin);
            mannequin.setAllVisible(true);

            ResourceLocation texture = compositor.composeForPreview(pixelMap);
            if (texture == null) return;
            poseStack.pushPose();
            getParentModel().renderToBuffer(
                    poseStack,
                    bufferSource.getBuffer(RenderType.armorCutoutNoCull(texture)),
                    fullLight,
                    OverlayTexture.NO_OVERLAY
            );
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private Map<PatternType, int[]> collectPixelData(MannequinEntity entity) {
        Map<PatternType, int[]> map = new EnumMap<>(PatternType.class);
        for (EquipmentSlot slot : new EquipmentSlot[]{ EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET }) {
            var stack = entity.getItemBySlot(slot);
            if (stack.isEmpty()) continue;

            var pd = getPixelDataFromId(stack.get(ModDataComponents.PATTERN_ID.get()));
            if (pd == null) continue;

            PatternType type = switch (slot) {
                case HEAD  -> PatternType.HEAD;
                case CHEST -> PatternType.CHEST;
                case LEGS  -> PatternType.LEGS;
                case FEET  -> PatternType.FEET;
                default    -> null;
            };
            if (type != null) map.put(type, pd.pixels());
        }
        return map;
    }

    private final MannequinModel[] models = new MannequinModel[2];
    private MannequinModel mannequinModel(MannequinEntity e) {
        var stack = e.getItemBySlot(EquipmentSlot.CHEST);
        boolean isSlim = false;
        if (!stack.isEmpty() && stack.has(ModDataComponents.PATTERN_ID.get())) {
            DesignDataRecord design = DesignAccessor.getDesignDataFromId(stack.get(ModDataComponents.PATTERN_ID.get()));
            if (design != null && design.isSlim()) isSlim = true;
        }
        int i = isSlim ? 1 : 0;
        if (models[i] == null) models[i] = createMannequinModel(isSlim);
        return models[i];
    }

    private static MannequinModel createMannequinModel(boolean isSlim) {
        MeshDefinition mesh = MannequinModel.createMesh(isSlim);
        return new MannequinModel(LayerDefinition.create(mesh, 64, 64).bakeRoot());
    }
}
