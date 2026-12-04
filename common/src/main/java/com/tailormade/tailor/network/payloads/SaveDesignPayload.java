package com.tailormade.tailor.network.payloads;

import com.tailormade.tailor.data.constants.PatternType;
import com.tailormade.tailor.data.records.LayerData;
import com.tailormade.tailor.data.records.PixelData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

import static com.tailormade.tailor.Tailormade.MODID;

public record SaveDesignPayload (
        int slotIndex, PatternType patternType, PixelData pixelData, String name, List<LayerData> layers, boolean isSlim, boolean isLocked, boolean showOverlay
) implements CustomPacketPayload {
    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(MODID, "save_design_pattern");

    public static final CustomPacketPayload.Type<SaveDesignPayload> TYPE =
            new CustomPacketPayload.Type<>(ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, SaveDesignPayload> STREAM_CODEC =
            StreamCodec.of(
                    SaveDesignPayload::encode,
                    SaveDesignPayload::decode
            );

    private static void encode(RegistryFriendlyByteBuf buf, SaveDesignPayload packet) {
        buf.writeVarInt(packet.slotIndex());
        buf.writeUtf(packet.patternType.getType());
        PixelData.STREAM_CODEC.encode(buf, packet.pixelData());
        buf.writeUtf(packet.name());
        LayerData.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, packet.layers());
        buf.writeBoolean(packet.isSlim());
        buf.writeBoolean(packet.isLocked());
        buf.writeBoolean(packet.showOverlay());
    }

    private static SaveDesignPayload decode(RegistryFriendlyByteBuf buf) {
        int slotIndex = buf.readVarInt();
        String patternTypeStr = buf.readUtf();
        PatternType patternType = PatternType.CHEST;
        switch (patternTypeStr) {
            case "head" -> patternType = PatternType.HEAD;
            case "chest" -> patternType = PatternType.CHEST;
            case "legs" -> patternType = PatternType.LEGS;
            case "feet" -> patternType = PatternType.FEET;
        }
        PixelData pixels = PixelData.STREAM_CODEC.decode(buf);
        String name = buf.readUtf();
        List<LayerData> layers = LayerData.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf);
        boolean isSlim = buf.readBoolean();
        boolean isLocked = buf.readBoolean();
        boolean showOverlay = buf.readBoolean();
        return new SaveDesignPayload(slotIndex, patternType, pixels, name, layers, isSlim, isLocked, showOverlay);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}