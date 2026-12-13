package com.knightlypixels.sculkresonance.entities.custom;

import com.knightlypixels.sculkresonance.SculkResonance;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SonicDashEntity extends Entity {
    private int lifeTicks = 0;
    private LivingEntity shooter;
    private Vec3 initialLookVec;

    private final Set<LivingEntity> hitEntities = new HashSet<>();

    public SonicDashEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.noCulling = true;
    }

    public void setShooter(LivingEntity shooter) {
        this.shooter = shooter;
        if (shooter != null) {
            this.initialLookVec = shooter.getLookAngle();
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide) {
            if (this.shooter == null || !this.shooter.isAlive() || this.lifeTicks >= 10) {
                this.discard();
                return;
            }

            if (this.initialLookVec == null && this.shooter != null) {
                this.initialLookVec = this.shooter.getLookAngle();
            }

            this.setPos(this.shooter.position());

            if (this.level() instanceof ServerLevel serverLevel) {
                Vec3 playerPos = this.shooter.position().add(0, 0.8, 0);
                Vec3 lookVec = this.shooter.getLookAngle().scale(-0.5);

                for (int i = 0; i < 3; i++) {
                    double offsetX = (serverLevel.random.nextDouble() - 0.5) * 0.5;
                    double offsetY = (serverLevel.random.nextDouble() - 0.5) * 0.5;
                    double offsetZ = (serverLevel.random.nextDouble() - 0.5) * 0.5;

                    serverLevel.sendParticles(
                            ParticleTypes.SONIC_BOOM,
                            playerPos.x + lookVec.x + offsetX,
                            playerPos.y + lookVec.y + offsetY,
                            playerPos.z + lookVec.z + offsetZ,
                            1, 0.0, 0.0, 0.0, 0.0
                    );

                    serverLevel.sendParticles(
                            ParticleTypes.SCULK_SOUL,
                            playerPos.x + offsetX,
                            playerPos.y + offsetY,
                            playerPos.z + offsetZ,
                            2,
                            -lookVec.x * 0.3 + (serverLevel.random.nextDouble() - 0.5) * 0.2,
                            0.1,
                            -lookVec.z * 0.3 + (serverLevel.random.nextDouble() - 0.5) * 0.2,
                            0.15
                    );
                }
            }

            AABB hitBox = this.getBoundingBox().inflate(1.5);
            List<LivingEntity> targets = this.level().getEntitiesOfClass(
                    LivingEntity.class,
                    hitBox,
                    entity -> entity != this.shooter && !hitEntities.contains(entity)
            );

            for (LivingEntity target : targets) {
                if (this.shooter != null) {
                    float damageAmount = (target instanceof Player) ? 4.0F : 12.0F;

                    DamageSource source = this.damageSources().indirectMagic(this, this.shooter);
                    target.hurt(source, damageAmount);

                    Vec3 dashDir = (this.initialLookVec != null) ? this.initialLookVec : this.shooter.getLookAngle();
                    target.setDeltaMovement(
                            dashDir.x * 1.2,
                            0.35,
                            dashDir.z * 1.2
                    );
                    target.hurtMarked = true;

                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 0));
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));

                    if (this.shooter instanceof ServerPlayer serverPlayer) {
                        var advancementHolder = serverPlayer.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath(SculkResonance.MODID, "anti_air_protocol"));
                        if (advancementHolder != null) {
                            var playerAdvancements = serverPlayer.getAdvancements();
                            var progress = playerAdvancements.getOrStartProgress(advancementHolder);

                            if (!progress.isDone()) {
                                if (!target.isAlive() && target instanceof Phantom && serverPlayer.isFallFlying()) {
                                    playerAdvancements.award(advancementHolder, "anti_air_protocol");
                                }
                            }
                        }
                    }

                    hitEntities.add(target);
                }
            }

            this.lifeTicks++;
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        this.lifeTicks = compound.getInt("LifeTicks");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        compound.putInt("LifeTicks", this.lifeTicks);
    }
}