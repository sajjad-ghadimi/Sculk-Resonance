package com.knightlypixels.sculkresonance.entities.custom;

import com.knightlypixels.sculkresonance.SculkResonance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

public class SonicBoomEntity extends Entity {

    private final Random random = new Random();
    private final Set<UUID> hitEntities = new HashSet<>();
    private int strikeTime = 0;
    private LivingEntity shooter;
    private Vec3 lockedLookVec;
    private Vec3 lockedStartPos;

    public SonicBoomEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    public void setShooter(LivingEntity shooter) {
        this.shooter = shooter;
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide) {
            if (this.strikeTime == 0) {
                if (this.shooter != null) {
                    this.lockedLookVec = this.shooter.getLookAngle().normalize();
                    this.lockedStartPos = this.shooter.getEyePosition();
                } else {
                    this.lockedLookVec = this.getLookAngle().normalize();
                    this.lockedStartPos = this.position().add(0, 1.0, 0);
                }

                Vec3 soundPos = (this.shooter != null) ? this.shooter.position() : this.position();

                this.level().playSound(
                        null,
                        soundPos.x, soundPos.y, soundPos.z,
                        SoundEvents.WARDEN_SONIC_BOOM,
                        net.minecraft.sounds.SoundSource.PLAYERS,
                        3.0F,
                        1.0F
                );
            }

            if (this.strikeTime < 8) {
                int minDistance = 2 + (this.strikeTime * 2);
                int maxDistance = 8 + (this.strikeTime * 2);
                performDirectionalSonicBeam(minDistance, maxDistance);
            }

            this.strikeTime++;

            if (this.strikeTime > 9) {
                this.discard();
            }
        }
    }

    private void performDirectionalSonicBeam(int minDistance, int maxDistance) {
        Vec3 lookVec = (this.lockedLookVec != null) ? this.lockedLookVec : this.getLookAngle().normalize();
        Vec3 startPos = (this.lockedStartPos != null) ? this.lockedStartPos : this.position().add(0, 1.0, 0);

        double beamRadius = 3.0;
        double beamRadiusSq = beamRadius * beamRadius;

        Map<BlockPos, Boolean> blocksToModify = new HashMap<>();
        Set<BlockPos> processedBlocks = new HashSet<>();

        for (int step = minDistance; step < maxDistance; step += 2) {
            Vec3 currentPoint = startPos.add(lookVec.scale(step));
            BlockPos centerPos = BlockPos.containing(currentPoint);
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                        ParticleTypes.SONIC_BOOM,
                        currentPoint.x, currentPoint.y, currentPoint.z,
                        2, 0.2, 0.2, 0.2, 0.0
                );
                for (int i = 0; i < 5; i++) {
                    double offsetX = (random.nextDouble() - 0.5) * beamRadius * 1.5;
                    double offsetY = (random.nextDouble() - 0.5) * beamRadius * 1.5;
                    double offsetZ = (random.nextDouble() - 0.5) * beamRadius * 1.5;

                    serverLevel.sendParticles(
                            ParticleTypes.SCULK_SOUL,
                            currentPoint.x + offsetX, currentPoint.y + offsetY, currentPoint.z + offsetZ,
                            1, 0.0, 0.0, 0.0, 0.05
                    );
                }
            }
            int r = 3;
            for (int x = -r; x <= r; x++) {
                for (int y = -r; y <= r; y++) {
                    for (int z = -r; z <= r; z++) {
                        double distanceSq = x * x + y * y + z * z;

                        if (distanceSq <= beamRadiusSq) {
                            BlockPos targetPos = centerPos.offset(x, y, z);

                            if (processedBlocks.contains(targetPos)) {
                                continue;
                            }
                            processedBlocks.add(targetPos);

                            BlockState targetState = this.level().getBlockState(targetPos);

                            if (targetState.isAir() || targetState.is(BlockTags.NEEDS_DIAMOND_TOOL)) {
                                continue;
                            }

                            boolean isCenter = distanceSq <= 2.25;

                            if (isCenter) {

                                boolean isFluid = !targetState.getFluidState().isEmpty();

                                boolean isSnowLayer = targetState.getBlock() instanceof SnowLayerBlock;

                                if (targetState.getDestroySpeed(this.level(), targetPos) >= 0 && !isFluid && !isSnowLayer) {
                                    blocksToModify.put(targetPos, true);
                                }
                            } else {
                                boolean isBush = targetState.getBlock() instanceof BushBlock;
                                boolean needsDiamond = targetState.is(BlockTags.NEEDS_DIAMOND_TOOL);
                                boolean isRail = targetState.is(BlockTags.RAILS);
                                boolean isFluid = !targetState.getFluidState().isEmpty();
                                boolean isSnowLayer = targetState.getBlock() instanceof SnowLayerBlock;

                                if (targetState.getDestroySpeed(this.level(), targetPos) > 0.0f && !isBush && !needsDiamond && !isRail && !isFluid && !isSnowLayer) {
                                    blocksToModify.putIfAbsent(targetPos, false);
                                }
                            }
                        }
                    }
                }
            }

            AABB stepBox = new AABB(centerPos).inflate(beamRadius);
            List<LivingEntity> targets = this.level().getEntitiesOfClass(
                    LivingEntity.class,
                    stepBox,
                    entity -> !entity.is(this.shooter) && !entity.is(this) && !hitEntities.contains(entity.getUUID())
            );

            for (LivingEntity target : targets) {
                double distToCenter = target.position().distanceTo(currentPoint);

                float damageAmount = 0.0F;
                if (distToCenter <= 1.5) {
                    damageAmount = (target instanceof Player) ? 12.0F : 30.0F;
                } else if (distToCenter <= 3.0) {
                    damageAmount = (target instanceof Player) ? 8.0F : 20.0F;
                }

                if (damageAmount > 0.0F) {
                    hitEntities.add(target.getUUID());

                    if (this.shooter != null) {
                        target.hurt(this.damageSources().indirectMagic(this, this.shooter), damageAmount);
                    } else {
                        target.hurt(this.damageSources().magic(), damageAmount);
                    }

                    target.setDeltaMovement(
                            lookVec.x * 2.4,
                            lookVec.y * 2.4,
                            lookVec.z * 2.4
                    );
                    target.hurtMarked = true;

                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 400, 0));
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 400, 0));

                    if (this.shooter instanceof ServerPlayer serverPlayer) {
                        var advancementHolder = serverPlayer.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath(SculkResonance.MODID, "taste_your_own_medicine"));
                        if (advancementHolder != null) {
                            var playerAdvancements = serverPlayer.getAdvancements();
                            var progress = playerAdvancements.getOrStartProgress(advancementHolder);

                            if (!progress.isDone()) {
                                if (!target.isAlive() && target instanceof Warden) {
                                    playerAdvancements.award(advancementHolder, "taste_your_own_medicine");
                                }
                            }
                        }
                    }
                }
            }
        }

        for (Map.Entry<BlockPos, Boolean> entry : blocksToModify.entrySet()) {
            BlockPos pos = entry.getKey();
            boolean destroyCompletely = entry.getValue();

            if (destroyCompletely) {
                this.level().removeBlock(pos, false);
            } else {
                if (!this.level().getBlockState(pos).isAir()) {
                    int effectType = sonicEffect();

                    if (effectType == 1) {
                        this.level().setBlockAndUpdate(pos, Blocks.SCULK.defaultBlockState());
                    } else if (effectType == 2) {
                        this.level().setBlockAndUpdate(pos, Blocks.SCULK_CATALYST.defaultBlockState());
                    } else if (effectType == 3) {
                        this.level().removeBlock(pos, false);
                    }
                }
            }
        }
    }

    private int sonicEffect() {
        int randomNumber = this.random.nextInt(50);
        if (randomNumber < 17) {
            return 1;
        } else if (randomNumber == 17) {
            return 2;
        } else if (randomNumber < 32) {
            return 3;
        } else {
            return 4;
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        compound.putInt("strikeTime", this.strikeTime);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        this.strikeTime = compound.getInt("strikeTime");
    }
}