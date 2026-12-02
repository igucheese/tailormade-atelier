package com.tailormade.tailor.network.payloads;

import com.tailormade.tailor.client.ClientHooks;
import dev.architectury.networking.NetworkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

import static com.tailormade.tailor.Tailormade.MODID;

public record OpenMannequinGuiPayload(UUID id, int pose) implements CustomPacketPayload {
    public static final Type<OpenMannequinGuiPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MODID, "open_mannequin_gui"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenMannequinGuiPayload> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, OpenMannequinGuiPayload::id,
            ByteBufCodecs.INT, OpenMannequinGuiPayload::pose,
            OpenMannequinGuiPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(OpenMannequinGuiPayload payload, NetworkManager.PacketContext ctx) {
        ctx.queue(() -> {
             ClientHooks.openMannequinGui(payload.id(), payload.pose());
        });
    }
}