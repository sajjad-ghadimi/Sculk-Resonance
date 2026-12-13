package com.knightlypixels.sculkresonance.network;

import com.knightlypixels.sculkresonance.SculkResonance;
import com.knightlypixels.sculkresonance.entities.ModEntities;
import com.knightlypixels.sculkresonance.entities.custom.SonicBoomEntity;
import com.knightlypixels.sculkresonance.events.ModArmorEvents;
import com.knightlypixels.sculkresonance.soulbar.ModAttachmentTypes;
import com.knightlypixels.sculkresonance.soulbar.PlayerSoulData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SonicBoomPacket() implements CustomPacketPayload {
    public static final Type<SonicBoomPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SculkResonance.MODID, "sonic_attack_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SonicBoomPacket> STREAM_CODEC =
            StreamCodec.unit(new SonicBoomPacket());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SonicBoomPacket data, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                if (ModArmorEvents.hasFullSculkArmor(serverPlayer)) {

                    boolean isOnCooldown = false;
                    for (ItemStack armorStack : serverPlayer.getArmorSlots()) {
                        if (!armorStack.isEmpty() && serverPlayer.getCooldowns().isOnCooldown(armorStack.getItem())) {
                            isOnCooldown = true;
                            break;
                        }
                    }

                    if (isOnCooldown) {
                        return;
                    }

                    PlayerSoulData soulData = serverPlayer.getData(ModAttachmentTypes.PLAYER_SOUL);
                    if (soulData.getSoul() >= 25) {

                        soulData.addSoul(-35);

                        PacketDistributor.sendToPlayer(
                                serverPlayer,
                                new SyncPlayerSoulPacket(soulData.getSoul())
                        );

                        SonicBoomEntity sonicAttack = new SonicBoomEntity(ModEntities.SONIC_ATTACK.get(), serverPlayer.level());
                        sonicAttack.setShooter(serverPlayer);

                        Vec3 eyePos = serverPlayer.getEyePosition();
                        sonicAttack.setPos(eyePos.x, eyePos.y - 0.2D, eyePos.z);

                        serverPlayer.level().addFreshEntity(sonicAttack);

                        for (ItemStack armorStack : serverPlayer.getArmorSlots()) {
                            if (!armorStack.isEmpty()) {
                                serverPlayer.getCooldowns().addCooldown(armorStack.getItem(), 500);
                            }
                        }
                    }
                }
            }
        });
    }
}