package com.tailormade.tailor.client.renderer;

import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

@Environment(EnvType.CLIENT)
public class RenderingHelper {
    private static final Map<ResourceLocation, Boolean> HAT_CACHE = new HashMap<>();

    static boolean skinHasHatOverlay(AbstractClientPlayer p) {
        ResourceLocation tex = p.getSkin().texture();
        return HAT_CACHE.computeIfAbsent(tex, t -> {
            Minecraft.getInstance().getTextureManager().getTexture(t).bind();
            try (NativeImage img = new NativeImage(64, 64, false)) {
                img.downloadTexture(0, false);
                for (int y = 0; y < 16; y++)
                    for (int x = 32; x < 64; x++)
                        if (((img.getPixelRGBA(x, y) >>> 24) & 0xFF) != 0) return true;
            }
            return false;
        });
    }
}
