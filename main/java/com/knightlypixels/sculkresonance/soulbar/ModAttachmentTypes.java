package com.knightlypixels.sculkresonance.soulbar;

import com.knightlypixels.sculkresonance.SculkResonance;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class ModAttachmentTypes {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SculkResonance.MODID);

    public static final Supplier<AttachmentType<PlayerSoulData>> PLAYER_SOUL = ATTACHMENT_TYPES.register(
            "player_soul",
            () -> AttachmentType.builder(PlayerSoulData::new)
                    .serialize(net.minecraft.nbt.CompoundTag.CODEC.xmap(
                            tag -> {
                                PlayerSoulData data = new PlayerSoulData();
                                data.deserializeNBT(null, tag);
                                return data;
                            },
                            data -> data.serializeNBT(null)
                    ))
                    .build()
    );

    public static void register(IEventBus eventBus) {
        ATTACHMENT_TYPES.register(eventBus);
    }
}