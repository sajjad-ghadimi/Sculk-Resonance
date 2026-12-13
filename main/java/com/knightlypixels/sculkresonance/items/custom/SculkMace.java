package com.knightlypixels.sculkresonance.items.custom;

import java.util.List;
import java.util.function.Predicate;

import com.knightlypixels.sculkresonance.SculkResonance;
import com.knightlypixels.sculkresonance.entities.ModEntities;
import com.knightlypixels.sculkresonance.entities.custom.SonicSlamEntity;
import com.knightlypixels.sculkresonance.network.SyncPlayerSoulPacket;
import com.knightlypixels.sculkresonance.soulbar.ModAttachmentTypes;
import com.knightlypixels.sculkresonance.soulbar.PlayerSoulData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public class SculkMace extends Item {

    public SculkMace(Item.Properties properties) {
        super(properties);
    }

    public static ItemAttributeModifiers createAttributes() {
        return ItemAttributeModifiers.builder()
                .add(
                        Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 5.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND
                )
                .add(
                        Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -3.4F, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND
                )
                .build();
    }

    public static Tool createToolProperties() {
        return new Tool(List.of(), 1.0F, 2);
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return !player.isCreative();
    }

    @Override
    public int getEnchantmentValue() {
        return 15;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean isSmash = attacker instanceof ServerPlayer serverplayer && canSmashAttack(serverplayer);

        boolean isCrit = false;
        if (attacker instanceof Player player) {
            boolean flag4 = player.getAttackStrengthScale(0.5F) > 0.9F;
            isCrit = flag4
                    && player.fallDistance > 0.0F
                    && !player.onGround()
                    && !player.onClimbable()
                    && !player.isInWater()
                    && !player.hasEffect(MobEffects.BLINDNESS)
                    && !player.isPassenger()
                    && !player.isSprinting();
        }

        if (isSmash) {
            ServerPlayer serverplayer = (ServerPlayer) attacker;
            ServerLevel serverlevel = (ServerLevel) serverplayer.level();
            if (serverplayer.isIgnoringFallDamageFromCurrentImpulse() && serverplayer.currentImpulseImpactPos != null) {
                if (serverplayer.currentImpulseImpactPos.y > serverplayer.position().y) {
                    serverplayer.currentImpulseImpactPos = serverplayer.position();
                }
            } else {
                serverplayer.currentImpulseImpactPos = serverplayer.position();
            }

            serverplayer.setIgnoreFallDamageFromCurrentImpulse(true);
            serverplayer.setDeltaMovement(serverplayer.getDeltaMovement().with(Direction.Axis.Y, 0.01F));
            serverplayer.connection.send(new ClientboundSetEntityMotionPacket(serverplayer));
            if (target.onGround()) {
                serverplayer.setSpawnExtraParticlesOnFall(true);
                SoundEvent soundevent = serverplayer.fallDistance > 5.0F ? SoundEvents.MACE_SMASH_GROUND_HEAVY : SoundEvents.MACE_SMASH_GROUND;
                serverlevel.playSound(
                        null, serverplayer.getX(), serverplayer.getY(), serverplayer.getZ(), soundevent, serverplayer.getSoundSource(), 1.0F, 1.0F
                );
            } else {
                serverlevel.playSound(
                        null, serverplayer.getX(), serverplayer.getY(), serverplayer.getZ(), SoundEvents.MACE_SMASH_AIR, serverplayer.getSoundSource(), 1.0F, 1.0F
                );
            }

            knockback(serverlevel, serverplayer, target);

            target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 200, 0));

        } else if (isCrit) {
            target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 200, 0));
        }

        return true;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
        if (canSmashAttack(attacker)) {
            attacker.resetFallDistance();
        }
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        return repairCandidate.is(Items.ECHO_SHARD);
    }

    @Override
    public float getAttackDamageBonus(Entity target, float damage, DamageSource damageSource) {
        if (damageSource.getDirectEntity() instanceof LivingEntity livingentity) {
            if (!canSmashAttack(livingentity)) {
                return 0.0F;
            } else {
                float f1 = livingentity.fallDistance;
                float f2;
                if (f1 <= 3.0F) {
                    f2 = 4.0F * f1;
                } else if (f1 <= 8.0F) {
                    f2 = 12.0F + 2.0F * (f1 - 3.0F);
                } else {
                    f2 = 22.0F + f1 - 8.0F;
                }

                float bonusDamage = livingentity.level() instanceof ServerLevel serverlevel
                        ? f2 + EnchantmentHelper.modifyFallBasedDamage(serverlevel, livingentity.getWeaponItem(), target, damageSource, 0.0F) * f1
                        : f2;

                if (bonusDamage > 0.0F && livingentity instanceof ServerPlayer serverPlayer) {
                    repairItemsBasedOnDamage(serverPlayer, bonusDamage);
                }

                return bonusDamage;
            }
        } else {
            return 0.0F;
        }
    }

    private void repairItemsBasedOnDamage(ServerPlayer player, float incomingDamage) {
        int repairAmount = (int) (incomingDamage * 0.25F);

        var advancementHolder = player.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath(SculkResonance.MODID, "who_needs_mending"));
        if (advancementHolder != null) {
            var playerAdvancements = player.server.getPlayerList().getPlayer(player.getUUID()).getAdvancements();
            var progress = playerAdvancements.getOrStartProgress(advancementHolder);

            if (!progress.isDone() && repairAmount >= 100) {
                playerAdvancements.award(advancementHolder, "who_needs_mending");
            }
        }


        if (repairAmount <= 0) return;

        List<ItemStack> repairableItems = new java.util.ArrayList<>();

        for (ItemStack stack : player.getAllSlots()) {
            if (!stack.isEmpty() && stack.isDamaged()) {
                repairableItems.add(stack);
            }
        }

        if (repairableItems.isEmpty()) return;

        while (repairAmount > 0 && !repairableItems.isEmpty()) {
            int index = player.getRandom().nextInt(repairableItems.size());
            ItemStack itemstack = repairableItems.get(index);

            int currentDamage = itemstack.getDamageValue();
            itemstack.setDamageValue(Math.max(0, currentDamage - 1));

            repairAmount--;

            if (!itemstack.isDamaged()) {
                repairableItems.remove(index);
            }
        }
    }

    private static void knockback(Level level, Player player, Entity entity) {
        level.levelEvent(2013, entity.getOnPos(), 750);
        level.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(3.5), knockbackPredicate(player, entity))
                .forEach(entity2 -> {
                    Vec3 vec3 = entity2.position().subtract(entity.position());
                    double d0 = getKnockbackPower(player, entity2, vec3);
                    Vec3 vec31 = vec3.normalize().scale(d0);
                    if (d0 > 0.0) {
                        entity2.push(vec31.x, 0.7F, vec31.z);
                        if (entity2 instanceof ServerPlayer serverplayer) {
                            serverplayer.connection.send(new ClientboundSetEntityMotionPacket(serverplayer));
                        }
                    }
                });
    }

    private static Predicate<LivingEntity> knockbackPredicate(Player player, Entity entity) {
        return entity1 -> {
            boolean flag;
            boolean flag1;
            boolean flag2;
            boolean flag6;
            label62: {
                flag = !entity1.isSpectator();
                flag1 = entity1 != player && entity1 != entity;
                flag2 = !player.isAlliedTo(entity1);
                if (entity1 instanceof TamableAnimal tamableanimal && tamableanimal.isTame() && player.getUUID().equals(tamableanimal.getOwnerUUID())) {
                    flag6 = true;
                    break label62;
                }

                flag6 = false;
            }

            boolean flag3;
            label55: {
                flag3 = !flag6;
                if (entity1 instanceof ArmorStand armorstand && armorstand.isMarker()) {
                    flag6 = false;
                    break label55;
                }

                flag6 = true;
            }

            boolean flag4 = flag6;
            boolean flag5 = entity.distanceToSqr(entity1) <= Math.pow(3.5, 2.0);
            return flag && flag1 && flag2 && flag3 && flag4 && flag5;
        };
    }

    private static double getKnockbackPower(Player player, LivingEntity entity, Vec3 entityPos) {
        return (3.5 - entityPos.length())
                * 0.7F
                * (double)(player.fallDistance > 5.0F ? 2 : 1)
                * (1.0 - entity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
    }

    public static boolean canSmashAttack(LivingEntity entity) {
        return entity.fallDistance > 1.5F && !entity.isFallFlying();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);

        if (!player.onGround()) {
            return InteractionResultHolder.pass(itemStack);
        }

        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {

            PlayerSoulData soulData = serverPlayer.getData(ModAttachmentTypes.PLAYER_SOUL);

            if (soulData.getSoul() >= 15) {

                soulData.addSoul(-15);

                PacketDistributor.sendToPlayer(
                        serverPlayer,
                        new SyncPlayerSoulPacket(soulData.getSoul())
                );

                level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 2.0F, 1.0F);

                SonicSlamEntity slamEntity = ModEntities.SONIC_SLAM.get().create(level);
                if (slamEntity != null) {
                    slamEntity.setShooter(player);
                    slamEntity.setPos(player.position());
                    level.addFreshEntity(slamEntity);
                }

                player.getCooldowns().addCooldown(this, 300);

                itemStack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            } else {
                return InteractionResultHolder.pass(itemStack);
            }
        }

        player.swing(hand, true);

        return InteractionResultHolder.sidedSuccess(itemStack, level.isClientSide());
    }
}