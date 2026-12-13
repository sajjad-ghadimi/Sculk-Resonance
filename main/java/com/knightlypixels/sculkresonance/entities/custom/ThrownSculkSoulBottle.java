package com.knightlypixels.sculkresonance.entities.custom;

import com.knightlypixels.sculkresonance.items.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ThrownSculkSoulBottle extends ThrowableItemProjectile {

    public ThrownSculkSoulBottle(EntityType<? extends ThrownSculkSoulBottle> entityType, Level level) {
        super(entityType, level);
    }

    public ThrownSculkSoulBottle(Level level, LivingEntity shooter) {
        super(EntityType.EXPERIENCE_BOTTLE, shooter, level);
    }

    public ThrownSculkSoulBottle(Level level, double x, double y, double z) {
        super(EntityType.EXPERIENCE_BOTTLE, x, y, z, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.SOUL_BOTTLE.get();
    }

    @Override
    protected double getDefaultGravity() {
        return 0.07;
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);

        if (!this.level().isClientSide) {
            Level lvl = this.level();
            Vec3 pos = this.position();

            lvl.playSound(null, pos.x(), pos.y(), pos.z(), SoundEvents.GLASS_BREAK, SoundSource.NEUTRAL, 1.0F, 1.2F);
            lvl.playSound(null, pos.x(), pos.y(), pos.z(), SoundEvents.SCULK_BLOCK_SPREAD, SoundSource.BLOCKS, 0.8F, 0.5F);

            if (lvl instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.SOUL, pos.x(), pos.y() + 0.2, pos.z(), 15, 0.3, 0.3, 0.3, 0.05);

                for (int i = 0; i < 5; i++) {
                    SoulOrb.award(serverLevel, pos, 1);
                }
            }

            this.discard();
        }
    }
}