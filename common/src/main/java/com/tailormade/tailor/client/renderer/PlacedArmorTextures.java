package com.tailormade.tailor.client.renderer;

import com.tailormade.tailor.data.constants.PatternType;
import com.tailormade.tailor.data.records.PixelData;
import com.tailormade.tailor.registries.ModDataComponents;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static com.tailormade.tailor.utils.DesignAccessor.getPixelDataFromId;

@Environment(EnvType.CLIENT)
public final class PlacedArmorTextures {
    private PlacedArmorTextures() {}

    private record Key(PatternType type, UUID patternId) {}
    private record Entry(TailorTextureCompositor compositor, ResourceLocation location) {}

    private static final Map<Key, Entry> CACHE = new HashMap<>();

    @Nullable
    public static ResourceLocation get(ItemStack stack) {
        if (!(stack.getItem() instanceof ArmorItem armor)) return null;
        PatternType type = TailorTextureCompositor.equipmentSlotToPatternType(armor.getEquipmentSlot());
        String idStr = stack.get(ModDataComponents.PATTERN_ID.get());
        if (idStr == null) return null;
        UUID id = UUID.fromString(idStr);
        if (type == null) return null;

        Key key = new Key(type, id);
        Entry cached = CACHE.get(key);
        if (cached != null) return cached.location();

        PixelData pd = getPixelDataFromId(id.toString());
        if (pd == null) return null;

        TailorTextureCompositor c = TailorTextureCompositor.createForPreview(UUID.randomUUID());
        ResourceLocation loc = c.composeForPreview(Map.of(type, pd.pixels()));
        if (loc == null) { c.close(); return null; }

        CACHE.put(key, new Entry(c, loc));
        return loc;
    }

    public static void invalidate(Object patternId) {
        var it = CACHE.entrySet().iterator();
        while (it.hasNext()) {
            var e = it.next();
            if (e.getKey().patternId().equals(patternId)) { dispose(e.getValue()); it.remove(); }
        }
    }

    public static void clear() {
        CACHE.values().forEach(PlacedArmorTextures::dispose);
        CACHE.clear();
    }

    private static void dispose(Entry e) {
        Minecraft.getInstance().getTextureManager().release(e.location());
        e.compositor().close();
    }
}
