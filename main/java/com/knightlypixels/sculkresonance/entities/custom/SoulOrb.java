package com.knightlypixels.sculkresonance.entities.custom;

import com.knightlypixels.sculkresonance.entities.ModEntities;
import com.knightlypixels.sculkresonance.soulbar.PlayerSoulData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SoulOrb extends Entity {
    private int age;
    private int health = 5;
    public int value;
    private int count = 1;
    private Player followingPlayer;

    public SoulOrb(Level level, double x, double y, double z, int value) {
        super(ModEntities.SCULK_SOUL_ORB.get(), level);
        this.setPos(x, y, z);
        this.setYRot((float)(this.random.nextDouble() * 360.0));
        this.setDeltaMovement(
                (this.random.nextDouble() * 0.2F - 0.1F) * 2.0, this.random.nextDouble() * 0.2 * 2.0, (this.random.nextDouble() * 0.2F - 0.1F) * 2.0
        );
        this.value = value;
    }

    public int getIcon() {
        return (this.tickCount / 3) % 4;
    }

    public SoulOrb(EntityType<? extends SoulOrb> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.NONE;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected double getDefaultGravity() {
        return 0.03;
    }

    @Override
    public void tick() {
        super.tick();
        this.xo = this.getX();
        this.yo = this.getY();
        this.zo = this.getZ();
        if (this.isEyeInFluid(FluidTags.WATER)) {
            this.setUnderwaterMovement();
        } else {
            this.applyGravity();
        }

        if (this.level().getFluidState(this.blockPosition()).is(FluidTags.LAVA)) {
            this.setDeltaMovement(
                    (double)((this.random.nextFloat() - this.random.nextFloat()) * 0.2F),
                    0.2F,
                    (double)((this.random.nextFloat() - this.random.nextFloat()) * 0.2F)
            );
        }

        if (!this.level().noCollision(this.getBoundingBox())) {
            this.moveTowardsClosestSpace(this.getX(), (this.getBoundingBox().minY + this.getBoundingBox().maxY) / 2.0, this.getZ());
        }

        if (this.tickCount % 20 == 1) {
            this.scanForEntities();
        }

        if (this.followingPlayer != null && (this.followingPlayer.isSpectator() || this.followingPlayer.isDeadOrDying())) {
            this.followingPlayer = null;
        }

        if (this.followingPlayer != null) {
            Vec3 vec3 = new Vec3(
                    this.followingPlayer.getX() - this.getX(),
                    this.followingPlayer.getY() + (double)this.followingPlayer.getEyeHeight() / 2.0 - this.getY(),
                    this.followingPlayer.getZ() - this.getZ()
            );
            double d0 = vec3.lengthSqr();
            if (d0 < 64.0) {
                double d1 = 1.0 - Math.sqrt(d0) / 8.0;
                this.setDeltaMovement(this.getDeltaMovement().add(vec3.normalize().scale(d1 * d1 * 0.1)));
            }
        }

        this.move(MoverType.SELF, this.getDeltaMovement());
        float f = 0.98F;
        if (this.onGround()) {
            BlockPos pos = getBlockPosBelowThatAffectsMyMovement();
            f = this.level().getBlockState(pos).getFriction(this.level(), pos, this) * 0.98F;
        }

        this.setDeltaMovement(this.getDeltaMovement().multiply((double)f, 0.98, (double)f));
        if (this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, -0.9, 1.0));
        }

        this.age++;
        if (this.age >= 6000) {
            this.discard();
        }
    }

    @Override
    public BlockPos getBlockPosBelowThatAffectsMyMovement() {
        return this.getOnPos(0.999999F);
    }

    private void scanForEntities() {
        if (this.followingPlayer == null || this.followingPlayer.distanceToSqr(this) > 64.0) {
            this.followingPlayer = this.level().getNearestPlayer(this, 8.0);
        }
    }

    public static void award(ServerLevel level, Vec3 pos, int amount) {
        level.addFreshEntity(new SoulOrb(level, pos.x(), pos.y(), pos.z(), amount));
    }

    private void setUnderwaterMovement() {
        Vec3 vec3 = this.getDeltaMovement();
        this.setDeltaMovement(vec3.x * 0.99F, Math.min(vec3.y + 5.0E-4F, 0.06F), vec3.z * 0.99F);
    }

    @Override
    protected void doWaterSplashEffect() {}

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) return false;
        else if (this.level().isClientSide) return true;
        else {
            this.markHurt();
            this.health = (int)((float)this.health - amount);
            if (this.health <= 0) this.discard();
            return true;
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        compound.putShort("Health", (short)this.health);
        compound.putShort("Age", (short)this.age);
        compound.putShort("Value", (short)this.value);
        compound.putInt("Count", this.count);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        this.health = compound.getShort("Health");
        this.age = compound.getShort("Age");
        this.value = compound.getShort("Value");
        this.count = Math.max(compound.getInt("Count"), 1);
    }

    @Override
    public void playerTouch(Player entity) {
        if (!this.level().isClientSide && entity instanceof ServerPlayer serverplayer) {
            entity.take(this, 1);

            PlayerSoulData soulData = serverplayer.getData(com.knightlypixels.sculkresonance.soulbar.ModAttachmentTypes.PLAYER_SOUL);
            soulData.addSoul(this.value);

            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(
                    serverplayer,
                    new com.knightlypixels.sculkresonance.network.SyncPlayerSoulPacket(soulData.getSoul())
            );

            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.playSound(
                        null,
                        serverplayer.getX(),
                        serverplayer.getY(),
                        serverplayer.getZ(),
                        SoundEvents.SCULK_BLOCK_SPREAD,
                        SoundSource.PLAYERS,
                        0.6F,
                        0.8F + serverLevel.random.nextFloat() * 0.4F
                );

                serverLevel.sendParticles(
                        ParticleTypes.SCULK_SOUL,
                        serverplayer.getX(),
                        serverplayer.getY() + 0.5D,
                        serverplayer.getZ(),
                        2,
                        0.2D, 0.2D, 0.2D,
                        0.02D
                );
            }

            this.discard();
        }
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public SoundSource getSoundSource() {
        return SoundSource.AMBIENT;
    }
}