package com.cinema.hollowsignal.entity;

import com.cinema.hollowsignal.registry.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class WatcherEntity extends HostileEntity {
    private static final TrackedData<Integer> ANIM_STATE = DataTracker.registerData(WatcherEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> CINEMATIC_HOLD = DataTracker.registerData(WatcherEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private int stareTicks = 0;

    public WatcherEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createWatcherAttributes() {
        return HostileEntity.createHostileAttributes()
            .add(EntityAttributes.MAX_HEALTH, 120.0)
            .add(EntityAttributes.MOVEMENT_SPEED, 0.34)
            .add(EntityAttributes.ATTACK_DAMAGE, 9.0)
            .add(EntityAttributes.FOLLOW_RANGE, 72.0)
            .add(EntityAttributes.KNOCKBACK_RESISTANCE, 0.9);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(ANIM_STATE, 0);
        builder.add(CINEMATIC_HOLD, false);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.35, false));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.65));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 48.0f));
        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    public int getAnimState() {
        return this.dataTracker.get(ANIM_STATE);
    }

    public void setAnimState(int state) {
        this.dataTracker.set(ANIM_STATE, state);
    }

    public boolean isCinematicHold() {
        return this.dataTracker.get(CINEMATIC_HOLD);
    }

    public void setCinematicHold(boolean hold) {
        this.dataTracker.set(CINEMATIC_HOLD, hold);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getEntityWorld().isClient()) {
            PlayerEntity nearest = this.getEntityWorld().getClosestPlayer(this, 64.0);
            if (isCinematicHold()) {
                this.getNavigation().stop();
                if (nearest != null) {
                    this.getLookControl().lookAt(nearest, 30.0f, 30.0f);
                }
                setAnimState(3);
                return;
            }

            if (nearest != null) {
                boolean lookedAt = isPlayerLookingAtMe(nearest);
                double dist = this.distanceTo(nearest);

                if (lookedAt && dist > 10.0) {
                    this.getNavigation().stop();
                    this.getLookControl().lookAt(nearest, 30.0f, 30.0f);
                    setAnimState(3);
                    stareTicks++;

                    if (stareTicks == 15) {
                        this.getEntityWorld().playSound(null, this.getBlockPos(), ModSounds.STATIC_WHISPER, SoundCategory.HOSTILE, 1.0f, 0.85f);
                        nearest.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 60, 0, false, false));
                    }
                    if (stareTicks > 70) {
                        vanishInSmoke();
                    }
                } else {
                    stareTicks = 0;
                    if (dist < 14.0) {
                        setAnimState(2);
                        nearest.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 40, 0, false, false));
                    } else if (this.getVelocity().horizontalLengthSquared() > 0.002) {
                        setAnimState(1);
                    } else {
                        setAnimState(0);
                    }
                }
            }
        }
    }

    private boolean isPlayerLookingAtMe(PlayerEntity player) {
        Vec3d lookVec = player.getRotationVec(1.0f).normalize();
        Vec3d toEntity = new Vec3d(
            this.getX() - player.getX(),
            this.getEyeY() - player.getEyeY(),
            this.getZ() - player.getZ()
        ).normalize();
        return lookVec.dotProduct(toEntity) > 0.92;
    }

    public void vanishInSmoke() {
        if (this.getEntityWorld() instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.4, this.getZ(), 45, 0.4, 0.9, 0.4, 0.03);
            serverWorld.spawnParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 1.4, this.getZ(), 20, 0.3, 0.8, 0.3, 0.04);
            serverWorld.playSound(null, this.getBlockPos(), ModSounds.JUMPSCARE_STINGER, SoundCategory.HOSTILE, 1.0f, 0.6f);
        }
        this.discard();
    }
}
