package com.knightlypixels.sculkresonance.items.custom;

import com.knightlypixels.sculkresonance.entities.ModEntities;
import com.knightlypixels.sculkresonance.entities.custom.SonicDashEntity;
import com.knightlypixels.sculkresonance.soulbar.ModAttachmentTypes;
import com.knightlypixels.sculkresonance.soulbar.PlayerSoulData;
import com.knightlypixels.sculkresonance.network.SyncPlayerSoulPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public class SculkSword extends SwordItem {

    public SculkSword(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.level().isClientSide() && attacker instanceof Player player) {

            boolean isCritical = player.fallDistance > 0.0F
                    && !player.onGround()
                    && !player.onClimbable()
                    && !player.isInWater()
                    && !player.hasEffect(MobEffects.BLINDNESS)
                    && !player.isPassenger()
                    && player.getAttackStrengthScale(0.5F) > 0.9F;

            if (isCritical) {
                target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0));
            }
        }

        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            PlayerSoulData soulData = serverPlayer.getData(ModAttachmentTypes.PLAYER_SOUL);

            if (soulData.getSoul() >= 10) {
                soulData.addSoul(-10);
                PacketDistributor.sendToPlayer(
                        serverPlayer,
                        new SyncPlayerSoulPacket(soulData.getSoul())
                );

                player.invulnerableTime = 20;

                Vec3 lookVec = player.getLookAngle();
                Vec3 dashVelocity = new Vec3(lookVec.x * 1.5, 0.2, lookVec.z * 1.5);
                player.setDeltaMovement(player.getDeltaMovement().add(dashVelocity));
                player.hurtMarked = true;

                level.playSound(
                        null,
                        player.getX(), player.getY(), player.getZ(),
                        SoundEvents.WARDEN_SONIC_BOOM,
                        SoundSource.PLAYERS,
                        0.8F,
                        0.65F
                );

                SonicDashEntity dashEntity = new SonicDashEntity(ModEntities.SONIC_DASH.get(), level);
                dashEntity.setPos(player.position());
                dashEntity.setShooter(player);
                level.addFreshEntity(dashEntity);

                player.getCooldowns().addCooldown(this, 100);
            } else {
                return InteractionResultHolder.pass(stack);
            }
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}