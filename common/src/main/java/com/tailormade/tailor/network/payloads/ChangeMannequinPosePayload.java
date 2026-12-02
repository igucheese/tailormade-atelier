package com.tailormade.tailor.network.payloads;

import com.tailormade.tailor.data.CatalogSavedData;
import com.tailormade.tailor.data.constants.MannequinPose;
import com.tailormade.tailor.data.records.CatalogData;
import com.tailormade.tailor.entities.blockentities.MannequinEntity;
import com.tailormade.tailor.utils.CatalogService;
import com.tailormade.tailor.utils.MannequinService;
import com.tailormade.tailor.utils.SoundService;
import dev.architectury.networking.NetworkManager;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;

import java.util.List;
import java.util.UUID;

import static com.tailormade.tailor.Tailormade.MODID;

public record ChangeMannequinPosePayload(UUID id, int poseId) implements CustomPacketPayload {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(MODID, "change_mannequin_pose");

    public static final Type<ChangeMannequinPosePayload> TYPE = new Type<>(ID);

    public static final StreamCodec<FriendlyByteBuf, ChangeMannequinPosePayload> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, ChangeMannequinPosePayload::id,
            ByteBufCodecs.INT, ChangeMannequinPosePayload::poseId,
            ChangeMannequinPosePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ChangeMannequinPosePayload packet, NetworkManager.PacketContext ctx) {
        ctx.queue(() -> {
            if (!(ctx.getPlayer() instanceof ServerPlayer player)) return;
            ServerLevel level = player.serverLevel();

            Entity e = level.getEntity(packet.id());
            if (!(e instanceof MannequinEntity mannequin)) return;

            MannequinPose pose = MannequinService.getPoseById(packet.poseId());
            mannequin.setPose(pose);
        });
    }
}