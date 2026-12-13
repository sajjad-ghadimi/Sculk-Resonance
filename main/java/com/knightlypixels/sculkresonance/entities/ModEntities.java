package com.knightlypixels.sculkresonance.entities;

import com.knightlypixels.sculkresonance.SculkResonance;
import com.knightlypixels.sculkresonance.entities.custom.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, SculkResonance.MODID);

    public static final Supplier<EntityType<SonicBoomEntity>> SONIC_ATTACK =
            ENTITY_TYPES.register("sonic_attack", () -> EntityType.Builder.<SonicBoomEntity>of(SonicBoomEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build("sonic_attack"));

    public static final Supplier<EntityType<SonicDashEntity>> SONIC_DASH =
            ENTITY_TYPES.register("sonic_dash", () -> EntityType.Builder.<SonicDashEntity>of(SonicDashEntity::new, MobCategory.MISC)
                    .sized(0.6f, 1.8f)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build("sonic_dash"));

    public static final Supplier<EntityType<SonicSlamEntity>> SONIC_SLAM =
            ENTITY_TYPES.register("sonic_slam", () -> EntityType.Builder.<SonicSlamEntity>of(SonicSlamEntity::new, MobCategory.MISC)
                    .sized(0.6f, 1.8f)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build("sonic_slam"));

    public static final Supplier<EntityType<ThrownSculkSoulBottle>> THROWN_SCULK_SOUL_BOTTLE =
            ENTITY_TYPES.register("thrown_sculk_soul_bottle", () -> EntityType.Builder.<ThrownSculkSoulBottle>of(ThrownSculkSoulBottle::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("thrown_sculk_soul_bottle"));

    public static final Supplier<EntityType<SoulOrb>> SCULK_SOUL_ORB =
            ENTITY_TYPES.register("sculk_soul_orb", () -> EntityType.Builder.<SoulOrb>of(SoulOrb::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f) // ابعاد گوی
                    .clientTrackingRange(6)
                    .updateInterval(20)
                    .build("sculk_soul_orb"));

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}