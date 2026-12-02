package com.tailormade.tailor.utils;

public class MannequinStylePreviewHelper {
    private static boolean hideArmor = false;
    public static void setHideArmor(boolean hide) { hideArmor = hide; }
    public static boolean isHideArmor() { return hideArmor; }

    private static boolean hideVanillaArmor = false;
    public static void setHideVanillaArmor(boolean hide) { hideVanillaArmor = hide; }
    public static boolean isHideVanillaArmor() { return hideVanillaArmor; }

    private static boolean hideOverlays = false;
    public static void setHideOverlays(boolean hide) { hideOverlays = hide; }
    public static boolean isHideOverlays() { return hideOverlays; }
}
