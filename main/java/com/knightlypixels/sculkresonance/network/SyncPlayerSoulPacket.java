package com.knightlypixels.sculkresonance.network;

import com.knightlypixels.sculkresonance.SculkResonance;
import com.knightlypixels.sculkresonance.soulbar.ModAttachmentTypes;
import com.knightlypixels.sculkresonance.soulbar.PlayerSoulData;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs; // اصلاح ایمپورت به ByteBufCodecs
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncPlayerSoulPacket(int soul) implements CustomPacketPayload {
    public static final Type<SyncPlayerSoulPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SculkResonance.MODID, "sync_player_soul_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncPlayerSoulPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT,
            SyncPlayerSoulPacket::soul,
            SyncPlayerSoulPacket::new
    );

    @Override
    public Type<SyncPlayerSoulPacket> type() {
        return TYPE;
    }

    public static void handle(SyncPlayerSoulPacket data, IPayloadContext context) {
        context.enqueueWork(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {

                PlayerSoulData soulData = mc.player.getData(ModAttachmentTypes.PLAYER_SOUL);
                soulData.setSoul(data.soul());
            }
        });
    }
}