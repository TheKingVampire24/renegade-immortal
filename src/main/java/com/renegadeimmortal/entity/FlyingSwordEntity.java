package com.renegadeimmortal.entity;

import com.renegadeimmortal.init.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class FlyingSwordEntity extends Projectile {
    private static final EntityDataAccessor<Integer> SWORD_TIER = SynchedEntityData.defineId(FlyingSwordEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> OWNER_ID = SynchedEntityData.defineId(FlyingSwordEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> RETURNING = SynchedEntityData.defineId(FlyingSwordEntity.class, EntityDataSerializers.BOOLEAN);

    private LivingEntity target = null;
    private int lifeTicks = 0;
    private static final int MAX_LIFE = 600;

    public FlyingSwordEntity(EntityType<? extends FlyingSwordEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public FlyingSwordEntity(Level level, LivingEntity owner, int tier) {
        this(ModEntities.FLYING_SWORD.get(), level);
        this.setOwner(owner);
        entityData.set(SWORD_TIER, tier);
        entityData.set(OWNER_ID, owner.getId());
        this.setPos(owner.getX(), owner.getEyeY(), owner.getZ());
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(SWORD_TIER, 1);
        entityData.define(OWNER_ID, 0);
        entityData.define(RETURNING, false);
    }

    public void setTarget(LivingEntity target) {
        this.target = target;
    }

    public int getSwordTier() {
        return entityData.get(SWORD_TIER);
    }

    @Override
    public void tick() {
        super.tick();
        lifeTicks++;

        if (lifeTicks >= MAX_LIFE || (entityData.get(RETURNING) && target == null)) {
            discard();
            return;
        }

        if (level().isClientSide()) {
            level().addParticle(ParticleTypes.ENCHANTED_HIT, getX(), getY(), getZ(), 0, 0, 0);
            level().addParticle(ParticleTypes.CRIT, getX(), getY(), getZ(), 0, 0, 0);
        } else {
            if (target != null && target.isAlive()) {
                Vec3 toTarget = target.position().subtract(position());
                double dist = toTarget.length();

                if (dist < 2.0) {
                    onHitEntity(target);
                    return;
                }

                double speed = 1.5 + getSwordTier() * 0.3;
                setDeltaMovement(toTarget.normalize().scale(speed));
                setYRot((float) (Math.atan2(toTarget.z, toTarget.x) * 180 / Math.PI) - 90);
            } else if (entityData.get(RETURNING)) {
                Entity owner = level().getEntity(entityData.get(OWNER_ID));
                if (owner != null && owner.isAlive()) {
                    Vec3 toOwner = owner.position().subtract(position());
                    double dist = toOwner.length();

                    if (dist < 2.0) {
                        discard();
                        return;
                    }

                    double speed = 2.0;
                    setDeltaMovement(toOwner.normalize().scale(speed));
                    setYRot((float) (Math.atan2(toOwner.z, toOwner.x) * 180 / Math.PI) - 90);
                } else {
                    discard();
                }
            } else {
                findTarget();
            }
        }

        hasImpulse = true;
    }

    private void findTarget() {
        if (level() instanceof ServerLevel serverLevel) {
            LivingEntity owner = (LivingEntity) serverLevel.getEntity(entityData.get(OWNER_ID));
            if (owner != null) {
                var targets = serverLevel.getEntitiesOfClass(LivingEntity.class,
                        getBoundingBox().inflate(20.0),
                        e -> e != owner && e.isAlive() && e instanceof net.minecraft.world.entity.monster.Monster);

                if (!targets.isEmpty()) {
                    target = targets.get(0);
                } else {
                    entityData.set(RETURNING, true);
                }
            }
        }
    }

    private void onHitEntity(LivingEntity target) {
        if (level() instanceof ServerLevel serverLevel) {
            float damage = 6.0f + getSwordTier() * 3.0f;
            target.hurt(serverLevel.damageSources().playerAttack((Player) getOwner()), damage);

            Vec3 knockback = target.position().subtract(position()).normalize().scale(1.0);
            target.push(knockback.x, 0.5, knockback.z);

            serverLevel.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(), target.getZ(), 20, 0.5, 0.5, 0.5, 0.1);
            serverLevel.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, net.minecraft.sounds.SoundSource.PLAYERS, 1.0f, 1.5f);

            entityData.set(RETURNING, true);
            this.target = null;
        }
    }

    @Override
    protected void onHit(HitResult result) {
        if (result.getType() == HitResult.Type.ENTITY) {
            EntityHitResult entityHit = (EntityHitResult) result;
            if (entityHit.getEntity() instanceof LivingEntity living) {
                onHitEntity(living);
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("swordTier", getSwordTier());
        tag.putInt("ownerId", entityData.get(OWNER_ID));
        tag.putBoolean("returning", entityData.get(RETURNING));
        tag.putInt("lifeTicks", lifeTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(SWORD_TIER, tag.getInt("swordTier"));
        entityData.set(OWNER_ID, tag.getInt("ownerId"));
        entityData.set(RETURNING, tag.getBoolean("returning"));
        lifeTicks = tag.getInt("lifeTicks");
    }
}