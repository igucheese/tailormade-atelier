package com.tailormade.tailor.client.renderer;

import com.mojang.blaze3d.platform.NativeImage;
import com.tailormade.tailor.data.constants.PatternType;
import com.tailormade.tailor.data.records.PixelData;
import com.tailormade.tailor.registries.ModDataComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import static com.tailormade.tailor.utils.DesignAccessor.getPixelDataFromId;

public class TailorTextureCompositor {
    private static final int SKIN_W = 64;
    private static final int SKIN_H = 64;

    private static final Map<UUID, TailorTextureCompositor> CACHE = new HashMap<>();

    private DynamicTexture dynamicTexture;
    private ResourceLocation textureLocation;
    private int lastHash = -1;
    private static final AtomicInteger COUNTER = new AtomicInteger(0);
    private boolean hasData = false;

    public static TailorTextureCompositor getOrCreate(UUID playerId) {
        return CACHE.computeIfAbsent(playerId, k -> new TailorTextureCompositor(playerId));
    }

    public static void invalidate(UUID uuid) {
        TailorTextureCompositor c = CACHE.remove(uuid);
        if (c != null) c.close();
    }

    public static void clearAll() {
        CACHE.values().forEach(TailorTextureCompositor::close);
        CACHE.clear();
    }

    public static boolean hasAnyTailorGear(LivingEntity entity) {
        for (EquipmentSlot slot : new EquipmentSlot[]{ EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET }) {
            ItemStack item = entity.getItemBySlot(slot);
            if (item.has(ModDataComponents.PATTERN_ID.get())) {
                return true;
            }
        }
        return false;
    }

    public static boolean isCached(UUID id) {
        return CACHE.containsKey(id);
    }

    public static TailorTextureCompositor createForPreview(UUID playerId) {
        return new TailorTextureCompositor(playerId);
    }

    private TailorTextureCompositor(UUID playerId) {
        dynamicTexture = new DynamicTexture(SKIN_W, SKIN_H, true);
        String textureName = "tailor_composite_" + playerId.toString() + COUNTER.getAndIncrement();
        textureLocation = Minecraft.getInstance()
                .getTextureManager()
                .register(textureName, dynamicTexture);
    }

    public ResourceLocation getOrUpdate(LivingEntity entity) {
        int hash = equipmentHash(entity);

        if (hash == lastHash) {
            return hasData ? textureLocation : null;
        }

        Map<PatternType, int[]> pixelMap = collectPixelData(entity);
        lastHash = hash;

        if (pixelMap.isEmpty()) {
            hasData = false;
            return null;
        }

        compose(pixelMap);
        hasData = true;
        return textureLocation;
    }

    public ResourceLocation composeForPreview(Map<PatternType, int[]> pixelMap) {
        if (pixelMap.isEmpty()) return null;
        compose(pixelMap);
        return textureLocation;
    }

    private Map<PatternType, int[]> collectPixelData(LivingEntity entity) {
        Map<PatternType, int[]> map = new EnumMap<>(PatternType.class);
        for (EquipmentSlot slot : new EquipmentSlot[]{ EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET }) {
            ItemStack stack = entity.getItemBySlot(slot);
            if (stack.isEmpty()) continue;
            PixelData pd = getPixelDataFromId(stack.get(ModDataComponents.PATTERN_ID.get()));
            if (pd == null) continue;
            PatternType type = equipmentSlotToPatternType(slot);
            if (type != null) map.put(type, pd.pixels());
        }
        return map;
    }

    private void compose(Map<PatternType, int[]> pixelMap) {
        NativeImage img = dynamicTexture.getPixels();
        if (img == null) return;

        for (int y = 0; y < SKIN_H; y++)
            for (int x = 0; x < SKIN_W; x++)
                img.setPixelRGBA(x, y, 0);

        for (var entry : pixelMap.entrySet()) {
            PatternType type = entry.getKey();
            int[] pixels = entry.getValue();
            int canvasW = type.getCanvasW();

            for (PatternType.CanvasSegment seg : type.getSegments()) {
                for (int y = 0; y < seg.h(); y++) {
                    for (int x = 0; x < seg.w(); x++) {
                        int idx = (seg.canvasY() + y) * canvasW + (seg.canvasX() + x);
                        if (idx < 0 || idx >= pixels.length) continue;

                        int src = pixels[idx];
                        if (((src >>> 24) & 0xFF) == 0) continue;

                        int px = seg.uvX() + x;
                        int py = seg.uvY() + y;
                        img.setPixelRGBA(px, py, blend(argbToAbgr(src), img.getPixelRGBA(px, py)));
                    }
                }
            }
        }

        dynamicTexture.upload();
    }

    private static int blend(int src, int dst) {
        int sa = (src >>> 24) & 0xFF;
        if (sa == 255) return src;
        int da = (dst >>> 24) & 0xFF;
        if (da == 0) return src;

        int outA = sa + da * (255 - sa) / 255;
        if (outA == 0) return 0;

        int r = ((src & 0xFF) * sa + (dst & 0xFF) * da * (255 - sa) / 255) / outA;
        int g = (((src >> 8) & 0xFF) * sa + ((dst >> 8) & 0xFF) * da * (255 - sa) / 255) / outA;
        int b = (((src >> 16) & 0xFF) * sa + ((dst >> 16) & 0xFF) * da * (255 - sa) / 255) / outA;
        return (outA << 24) | (b << 16) | (g << 8) | r;
    }

    private static int argbToAbgr(int argb) {
        int a = (argb >> 24) & 0xFF;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >>  8) & 0xFF;
        int b =  argb & 0xFF;
        return (a << 24) | (b << 16) | (g << 8) | r;
    }

    private static int equipmentHash(LivingEntity entity) {
        int hash = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{ EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET }) {
            hash = hash * 31 + entity.getItemBySlot(slot).hashCode();
        }
        return hash;
    }

    public static PatternType equipmentSlotToPatternType(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD  -> PatternType.HEAD;
            case CHEST -> PatternType.CHEST;
            case LEGS  -> PatternType.LEGS;
            case FEET  -> PatternType.FEET;
            default -> null;
        };
    }

    public void close() {
        if (dynamicTexture != null) {
            Minecraft.getInstance().getTextureManager().release(textureLocation);
            dynamicTexture = null;
        }
    }

    public void dumpDebug(String name) {
        try {
            dynamicTexture.getPixels().writeToFile(
                    Minecraft.getInstance().gameDirectory.toPath().resolve(name + ".png"));
        } catch (IOException e) { e.printStackTrace(); }
    }
}