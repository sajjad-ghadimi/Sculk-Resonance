package com.knightlypixels.sculkresonance.entities.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SonicSlamEntity extends Entity {
    private int lifeTicks = 0;
    private LivingEntity shooter;

    private final Set<BlockPos> processedBlocks = new HashSet<>();
    private final Set<LivingEntity> hitEntities = new HashSet<>();

    public SonicSlamEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.noCulling = true;
    }

    public void setShooter(LivingEntity shooter) {
        this.shooter = shooter;
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide) {
            if (this.shooter == null || !this.shooter.isAlive() || this.lifeTicks >= 2) {
                this.discard();
                return;
            }

            this.setPos(this.shooter.position());

            if (this.lifeTicks == 0) {
                performSlam(2.5, 2, true);
            } else if (this.lifeTicks == 1) {
                performSlam(4.0, 4, false);
            }

            this.lifeTicks++;
        }
    }

    private void performSlam(double radius, int r, boolean isFirstTick) {
        Level level = this.level();
        Vec3 centerPosVec = this.shooter.position().add(0, 0.5, 0);
        BlockPos centerPos = BlockPos.containing(centerPosVec);

        double radiusSq = radius * radius;

        if (isFirstTick && level instanceof ServerLevel serverLevel) {
            Vec3 origin = this.position().add(0, 0.2, 0);
            int points = 24;

            for (int i = 0; i < points; i++) {
                double angle = (2.0 * Math.PI * i) / points;

                double vx = Math.cos(angle) * 0.7;
                double vz = Math.sin(angle) * 0.7;

                double x = origin.x + (2.2 * Math.cos(angle));
                double z = origin.z + (2.2 * Math.sin(angle));
                double y = origin.y + 0.1;

                serverLevel.sendParticles(
                        ParticleTypes.SONIC_BOOM,
                        x, y, z,
                        1, 0.0, 0.1, 0.0, 0.0
                );

                serverLevel.sendParticles(
                        ParticleTypes.SCULK_SOUL,
                        origin.x, origin.y + 0.2, origin.z,
                        1, vx, 0.2, vz, 0.3
                );
            }
        }

        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    double distanceSq = x * x + y * y + z * z;

                    if (distanceSq <= radiusSq) {
                        BlockPos targetPos = centerPos.offset(x, y, z);

                        if (processedBlocks.contains(targetPos)) {
                            continue;
                        }
                        processedBlocks.add(targetPos);

                        BlockState state = level.getBlockState(targetPos);

                        boolean isBush = state.getBlock() instanceof net.minecraft.world.level.block.BushBlock;
                        boolean isRail = state.is(BlockTags.RAILS);
                        boolean needsDiamondToolsToBreak = state.is(BlockTags.NEEDS_DIAMOND_TOOL);
                        boolean isSnowLayer = state.getBlock() instanceof net.minecraft.world.level.block.SnowLayerBlock;

                        if (state.getFluidState().isEmpty()
                                && state.getDestroySpeed(level, targetPos) > 0.0f
                                && !isBush
                                && !isRail
                                && !needsDiamondToolsToBreak
                                && !isSnowLayer) {

                            if (isFirstTick) {
                                level.setBlock(targetPos, Blocks.SCULK.defaultBlockState(), 3);
                            } else {
                                if (level.random.nextBoolean()) {
                                    level.setBlock(targetPos, Blocks.SCULK.defaultBlockState(), 3);
                                }
                            }
                        }
                    }
                }
            }
        }

        float damagemultiplier = isFirstTick ? 2.0F : 1.0F;

        AABB searchBox = this.getBoundingBox().inflate(radius);
        List<LivingEntity> targets = level.getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                entity -> entity != this.shooter && !hitEntities.contains(entity) && entity.distanceToSqr(this.shooter) <= radiusSq
        );

        for (LivingEntity target : targets) {
            if (this.shooter != null) {
                float damageAmount = (target instanceof Player) ? (5.0F * damagemultiplier) : (12.0F * damagemultiplier);

                DamageSource source = this.damageSources().indirectMagic(this, this.shooter);
                target.hurt(source, damageAmount);

                Vec3 knockbackDir = target.position().subtract(this.shooter.position());
                if (knockbackDir.lengthSqr() > 0.0001) {
                    knockbackDir = knockbackDir.normalize();
                } else {
                    knockbackDir = new Vec3(0, 1, 0);
                }

                double knockbackStrength = 1.0 * damagemultiplier;

                target.setDeltaMovement(
                        knockbackDir.x * knockbackStrength,
                        0.35 * damagemultiplier,
                        knockbackDir.z * knockbackStrength
                );
                target.hurtMarked = true;

                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 0));
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 0));

                hitEntities.add(target);
            }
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