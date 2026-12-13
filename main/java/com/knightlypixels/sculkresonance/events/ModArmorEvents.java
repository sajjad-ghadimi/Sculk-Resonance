package com.knightlypixels.sculkresonance.events;

import com.knightlypixels.sculkresonance.SculkResonance;
import com.knightlypixels.sculkresonance.items.ModItems;
import com.knightlypixels.sculkresonance.soulbar.ModAttachmentTypes;
import com.knightlypixels.sculkresonance.soulbar.PlayerSoulData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Map;

@EventBusSubscriber(modid = SculkResonance.MODID, bus = EventBusSubscriber.Bus.GAME)
public class ModArmorEvents {

    private static final ResourceLocation SCULK_SPEED_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(SculkResonance.MODID, "sculk_boots_speed");

    private static final AttributeModifier SCULK_SPEED_MODIFIER = new AttributeModifier(
            SCULK_SPEED_MODIFIER_ID,
            0.4D,
            AttributeModifier.Operation.ADD_MULTIPLIED_BASE
    );

    private static final Map<EntityType<?>, Integer> MOB_SOUL_VALUES = Map.ofEntries(
            Map.entry(EntityType.ZOMBIE, 2),
            Map.entry(EntityType.SKELETON, 3),
            Map.entry(EntityType.CREEPER, 3),
            Map.entry(EntityType.SPIDER, 2),
            Map.entry(EntityType.CAVE_SPIDER, 4),
            Map.entry(EntityType.ENDERMAN, 6),
            Map.entry(EntityType.SILVERFISH, 1),
            Map.entry(EntityType.SLIME, 1),
            Map.entry(EntityType.PILLAGER, 4),
            Map.entry(EntityType.VINDICATOR, 6),
            Map.entry(EntityType.PHANTOM, 5),
            Map.entry(EntityType.WARDEN, 50),
            Map.entry(EntityType.WITHER, 50),
            Map.entry(EntityType.ENDER_DRAGON, 100),
            Map.entry(EntityType.ENDERMITE, 1),
            Map.entry(EntityType.RAVAGER, 10),
            Map.entry(EntityType.ZOMBIE_VILLAGER, 2),
            Map.entry(EntityType.PIGLIN, 4),
            Map.entry(EntityType.WITHER_SKELETON, 5),
            Map.entry(EntityType.ZOGLIN, 5),
            Map.entry(EntityType.PIGLIN_BRUTE, 8),
            Map.entry(EntityType.ZOMBIFIED_PIGLIN, 3),
            Map.entry(EntityType.GHAST, 7),
            Map.entry(EntityType.SHULKER, 5),
            Map.entry(EntityType.BOGGED, 4),
            Map.entry(EntityType.GUARDIAN, 5),
            Map.entry(EntityType.ELDER_GUARDIAN, 20),
            Map.entry(EntityType.BREEZE, 5),
            Map.entry(EntityType.HUSK, 3),
            Map.entry(EntityType.STRAY, 4),
            Map.entry(EntityType.HOGLIN, 5),
            Map.entry(EntityType.MAGMA_CUBE, 3),
            Map.entry(EntityType.VEX, 5),
            Map.entry(EntityType.EVOKER, 10),
            Map.entry(EntityType.WITCH, 5)
    );

    @SubscribeEvent
    public static void onEffectApply(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().getEffect() == MobEffects.DARKNESS) {
            LivingEntity entity = event.getEntity();
            if (entity != null && entity.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.SCULK_HELMET.get())) {
                event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            }
        }
    }

    @SubscribeEvent
    public static void onMobKillForChestplate(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof Player player) {
            if (player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.SCULK_CHESTPLATE.get())) {
                LivingEntity victim = event.getEntity();
                Integer soulAmountObj = MOB_SOUL_VALUES.get(victim.getType());
                int soulAmount;

                if (soulAmountObj != null) {
                    soulAmount = soulAmountObj;
                } else if (victim instanceof Monster) {
                    soulAmount = Math.max(1, (int) (victim.getMaxHealth() / 10.0f));
                } else {
                    return;
                }

                PlayerSoulData soulData = player.getData(ModAttachmentTypes.PLAYER_SOUL);
                int oldSoul = soulData.getSoul();
                soulData.addSoul(soulAmount);
                int newSoul = soulData.getSoul();

                if (player instanceof ServerPlayer serverPlayer) {
                    var advancementHolder = serverPlayer.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath(SculkResonance.MODID, "thats_a_lot_of_souls"));

                    if (advancementHolder != null) {
                        var playerAdvancements = serverPlayer.getAdvancements();
                        var progress = playerAdvancements.getOrStartProgress(advancementHolder);

                        if (!progress.isDone() && soulData.getSoul() >= 100) {
                            playerAdvancements.award(advancementHolder, "thats_a_lot_of_souls");
                        }
                    }
                }

                if (player instanceof ServerPlayer serverPlayer) {
                    PacketDistributor.sendToPlayer(
                            serverPlayer,
                            new com.knightlypixels.sculkresonance.network.SyncPlayerSoulPacket(soulData.getSoul())
                    );
                }

                if (player.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(
                            ParticleTypes.SCULK_SOUL,
                            victim.getX(),
                            victim.getY() + 0.5D,
                            victim.getZ(),
                            Math.max(3, soulAmount / 2),
                            0.2D, 0.5D, 0.2D,
                            0.02D
                    );
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player == null || player.level().isClientSide()) {
            return;
        }

        // بررسی سریع چکمه در همان ابتدا: اگر چکمه پایش نیست، بدون هیچ پردازشی خارج شو
        ItemStack bootsSlot = player.getItemBySlot(EquipmentSlot.FEET);
        AttributeInstance attributeInstance = player.getAttribute(Attributes.MOVEMENT_SPEED);

        if (!bootsSlot.is(ModItems.SCULK_BOOTS.get())) {
            if (attributeInstance != null && attributeInstance.hasModifier(SCULK_SPEED_MODIFIER_ID)) {
                attributeInstance.removeModifier(SCULK_SPEED_MODIFIER_ID);
            }
            return;
        }

        if (attributeInstance == null) {
            return;
        }

        // بازه زمانی بررسی تیک روی هر ۳ تیک برای سرعت و روانی بیشتر
        if (player.level().getGameTime() % 3 != 0) {
            return;
        }

        // بررسی اینکه آیا بازیکن روی زمین است و روی بلوک اسکالک قرار دارد
        if (player.onGround()) {
            BlockState blockBelow = player.level().getBlockState(player.blockPosition().below());
            boolean isSculkBlock = blockBelow.is(Blocks.SCULK) ||
                    blockBelow.is(Blocks.SCULK_CATALYST) ||
                    blockBelow.is(Blocks.SCULK_SHRIEKER) ||
                    blockBelow.is(Blocks.SCULK_SENSOR) ||
                    blockBelow.is(Blocks.SCULK_VEIN);

            if (isSculkBlock) {
                if (!attributeInstance.hasModifier(SCULK_SPEED_MODIFIER_ID)) {
                    attributeInstance.addTransientModifier(SCULK_SPEED_MODIFIER);
                }

                if (player.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(
                            ParticleTypes.SCULK_SOUL,
                            player.getX(),
                            player.getY() + 0.5D,
                            player.getZ(),
                            3,
                            0.2D, 0.2D, 0.2D,
                            0.02D
                    );
                }
                return;
            }
        }

        if (attributeInstance.hasModifier(SCULK_SPEED_MODIFIER_ID)) {
            attributeInstance.removeModifier(SCULK_SPEED_MODIFIER_ID);
        }
    }

    @SubscribeEvent
    public static void onExperienceDrop(LivingExperienceDropEvent event) {
        Player player = event.getAttackingPlayer();
        if (player != null && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.SCULK_LEGGINGS.get())) {
            int currentXp = event.getDroppedExperience();
            event.setDroppedExperience(currentXp + Math.round(currentXp * 0.5f));
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            PlayerSoulData soulData = serverPlayer.getData(com.knightlypixels.sculkresonance.soulbar.ModAttachmentTypes.PLAYER_SOUL);
            PacketDistributor.sendToPlayer(
                    serverPlayer,
                    new com.knightlypixels.sculkresonance.network.SyncPlayerSoulPacket(soulData.getSoul())
            );
        }
    }

    public static boolean hasFullSculkArmor(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.SCULK_HELMET.get()) &&
                player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.SCULK_CHESTPLATE.get()) &&
                player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.SCULK_LEGGINGS.get()) &&
                player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.SCULK_BOOTS.get());
    }
}