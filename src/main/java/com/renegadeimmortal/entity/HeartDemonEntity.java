package com.renegadeimmortal.entity;

import com.renegadeimmortal.init.ModEntities;
import com.renegadeimmortal.util.CultivationUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

public class HeartDemonEntity extends Monster {
    private static final EntityDataAccessor<Integer> TARGET_PLAYER_ID = SynchedEntityData.defineId(HeartDemonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DEMON_STRENGTH = SynchedEntityData.defineId(HeartDemonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> IS_PLAYER_COPY = SynchedEntityData.defineId(HeartDemonEntity.class, EntityDataSerializers.BOOLEAN);

    private Player targetPlayer = null;
    private int despawnTimer = 6000;

    public HeartDemonEntity(EntityType<? extends HeartDemonEntity> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TARGET_PLAYER_ID, 0);
        entityData.define(DEMON_STRENGTH, 1);
        entityData.define(IS_PLAYER_COPY, false);
    }

    public void setTarget(Player player) {
        this.targetPlayer = player;
        entityData.set(TARGET_PLAYER_ID, player.getId());

        if (level() instanceof ServerLevel serverLevel) {
            var dataOpt = CultivationUtil.getCultivationData(player);
            if (dataOpt.isPresent()) {
                int strength = dataOpt.get().getHeartDemonLevel() + 1;
                entityData.set(DEMON_STRENGTH, strength);
                refreshAttributes();
            }
        }
    }

    public int getDemonStrength() {
        return entityData.get(DEMON_STRENGTH);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.3, true));
        this.goalSelector.addGoal(2, new MoveTowardsTargetGoal(this, 1.2, 16.0f));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 50.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.ARMOR, 4.0);
    }

    protected void refreshAttributes() {
        int strength = getDemonStrength();
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(50.0 * strength);
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(8.0 * strength);
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.3 * (1.0 + strength * 0.1));
    }

    @Override
    public void tick() {
        super.tick();

        if (level().isClientSide()) {
            level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 1, getZ(), 0, 0.1, 0);
            level().addParticle(ParticleTypes.SMOKE, getX(), getY() + 1, getZ(), 0, 0.05, 0);
        } else {
            despawnTimer--;
            if (despawnTimer <= 0) {
                discard();
            }

            if (targetPlayer == null || !targetPlayer.isAlive()) {
                if (level() instanceof ServerLevel serverLevel) {
                    int id = entityData.get(TARGET_PLAYER_ID);
                    targetPlayer = (Player) serverLevel.getEntity(id);
                }
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity entity) {
        boolean result = super.doHurtTarget(entity);
        if (result && entity instanceof Player player) {
            var dataOpt = CultivationUtil.getCultivationData(player);
            if (dataOpt.isPresent()) {
                var data = dataOpt.get();
                data.setHeartDemonLevel(data.getHeartDemonLevel() + 1);
            }
        }
        return result;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WARDEN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WARDEN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WARDEN_DEATH;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("targetPlayerId", entityData.get(TARGET_PLAYER_ID));
        tag.putInt("demonStrength", getDemonStrength());
        tag.putBoolean("isPlayerCopy", entityData.get(IS_PLAYER_COPY));
        tag.putInt("despawnTimer", despawnTimer);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(TARGET_PLAYER_ID, tag.getInt("targetPlayerId"));
        entityData.set(DEMON_STRENGTH, tag.getInt("demonStrength"));
        entityData.set(IS_PLAYER_COPY, tag.getBoolean("isPlayerCopy"));
        despawnTimer = tag.getInt("despawnTimer");
        refreshAttributes();
    }
}