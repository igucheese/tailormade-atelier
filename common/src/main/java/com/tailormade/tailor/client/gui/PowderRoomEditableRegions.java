package com.tailormade.tailor.client.gui;

import com.tailormade.tailor.client.screen.PowderRoomScreen;
import com.tailormade.tailor.utils.editor.PixelCanvas;

import java.util.List;

public class PowderRoomEditableRegions {
    public record UVRect(int x, int y, int w, int h) {
        public boolean contains(int px, int py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }

    public static final List<UVRect> EDITABLE = List.of(
            new UVRect(16, 16, 24, 16), // 胴体
            new UVRect(40, 16, 16, 16), // 右腕
            new UVRect(32, 48, 16, 16), // 左腕
            new UVRect(0,  16, 16, 16), // 右足
            new UVRect(16, 48, 16, 16)  // 左足
    );

    public static boolean isEditable(int px, int py) {
        for (UVRect rect : EDITABLE) {
            if (rect.contains(px, py)) return true;
        }
        return false;
    }

    public static boolean isDrawable(int px, int py) {
        for (int i = 0; i < EDITABLE.size(); i++) {
            if (i <= 4 && EDITABLE.get(i).contains(px, py)) {
                return true;
            }
        }
        return false;
    }

    public static void lockNonEditablePixels(PixelCanvas canvas) {
        for (int y = 0; y < 64; y++) {
            for (int x = 0; x < 64; x++) {
                if (!isEditable(x, y)) {
                    canvas.setPixel(x, y, PixelCanvas.TRANSPARENT, 1);
                }
            }
        }
    }

    public record FaceRegion(int cx, int cy, int cw, int ch, String label) {}
    public static List<FaceRegion> getFaceRegions() {
        return List.of(
                // 胴体スキン
                new FaceRegion(20,  16,  8,  4, "Body Top"),
                new FaceRegion(28,  16,  8,  4, "Body Bot"),
                new FaceRegion(16,  20,  4, 12, "Body R"),
                new FaceRegion(20,  20,  8, 12, "Body Front"),
                new FaceRegion(28,  20,  4, 12, "Body L"),
                new FaceRegion(32,  20,  8, 12, "Body Back"),
                // 右腕スキン
                new FaceRegion(44,  16,  4,  4, "R Arm Top"),
                new FaceRegion(48,  16,  4,  4, "R Arm Bot"),
                new FaceRegion(40,  20,  4, 12, "R Arm R"),
                new FaceRegion(44,  20,  4, 12, "R Arm Front"),
                new FaceRegion(48,  20,  4, 12, "R Arm L"),
                new FaceRegion(52,  20,  4, 12, "R Arm Back"),
                // 左腕スキン
                new FaceRegion(36,  48,  4,  4, "L Arm Top"),
                new FaceRegion(40,  48,  4,  4, "L Arm Bot"),
                new FaceRegion(32,  52,  4, 12, "L Arm R"),
                new FaceRegion(36,  52,  4, 12, "L Arm Front"),
                new FaceRegion(40,  52,  4, 12, "L Arm L"),
                new FaceRegion(44,  52,  4, 12, "L Arm Back"),
                // 右足スキン
                new FaceRegion( 4,  16,  4,  4, "R Leg Top"),
                new FaceRegion( 8,  16,  4,  4, "R Leg Bot"),
                new FaceRegion( 0,  20,  4, 12, "R Leg R"),
                new FaceRegion( 4,  20,  4, 12, "R Leg Front"),
                new FaceRegion( 8,  20,  4, 12, "R Leg L"),
                new FaceRegion(12,  20,  4, 12, "R Leg Back"),
                // 左足スキン
                new FaceRegion(20,  48,  4,  4, "L Leg Top"),
                new FaceRegion(24,  48,  4,  4, "L Leg Bot"),
                new FaceRegion(16,  52,  4, 12, "L Leg R"),
                new FaceRegion(20,  52,  4, 12, "L Leg Front"),
                new FaceRegion(24,  52,  4, 12, "L Leg L"),
                new FaceRegion(28,  52,  4, 12, "L Leg Back")
        );
    }
    public static List<FaceRegion> getSlimRegions() {
        return List.of(
                // 胴体スキン
                new FaceRegion(20,  16,  8,  4, "Body Top"),
                new FaceRegion(28,  16,  8,  4, "Body Bot"),
                new FaceRegion(16,  20,  4, 12, "Body R"),
                new FaceRegion(20,  20,  8, 12, "Body Front"),
                new FaceRegion(28,  20,  4, 12, "Body L"),
                new FaceRegion(32,  20,  8, 12, "Body Back"),
                // 右腕スキン
                new FaceRegion(44,  16,  3,  4, "R Arm Top"),
                new FaceRegion(47,  16,  3,  4, "R Arm Bot"),
                new FaceRegion(40,  20,  4, 12, "R Arm R"),
                new FaceRegion(44,  20,  3, 12, "R Arm Front"),
                new FaceRegion(47,  20,  4, 12, "R Arm L"),
                new FaceRegion(51,  20,  3, 12, "R Arm Back"),
                // 左腕スキン
                new FaceRegion(36,  48,  3,  4, "L Arm Top"),
                new FaceRegion(39,  48,  3,  4, "L Arm Bot"),
                new FaceRegion(32,  52,  4, 12, "L Arm R"),
                new FaceRegion(36,  52,  3, 12, "L Arm Front"),
                new FaceRegion(39,  52,  4, 12, "L Arm L"),
                new FaceRegion(43,  52,  3, 12, "L Arm Back"),
                // 右足スキン
                new FaceRegion( 4,  16,  4,  4, "R Leg Top"),
                new FaceRegion( 8,  16,  4,  4, "R Leg Bot"),
                new FaceRegion( 0,  20,  4, 12, "R Leg R"),
                new FaceRegion( 4,  20,  4, 12, "R Leg Front"),
                new FaceRegion( 8,  20,  4, 12, "R Leg L"),
                new FaceRegion(12,  20,  4, 12, "R Leg Back"),
                // 左足スキン
                new FaceRegion(20,  48,  4,  4, "L Leg Top"),
                new FaceRegion(24,  48,  4,  4, "L Leg Bot"),
                new FaceRegion(16,  52,  4, 12, "L Leg R"),
                new FaceRegion(20,  52,  4, 12, "L Leg Front"),
                new FaceRegion(24,  52,  4, 12, "L Leg L"),
                new FaceRegion(28,  52,  4, 12, "L Leg Back")
        );
    }
}
