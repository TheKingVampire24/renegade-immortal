package com.renegadeimmortal.entity;

import com.renegadeimmortal.init.ModEntities;
import com.renegadeimmortal.init.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.common.ForgeMod;

import javax.annotation.Nullable;

public class SpiritBeastEntity extends TamableAnimal {
    private static final EntityDataAccessor<Integer> BEAST_TYPE = SynchedEntityData.defineId(SpiritBeastEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CULTIVATION_REALM = SynchedEntityData.defineId(SpiritBeastEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> TAMED = SynchedEntityData.defineId(SpiritBeastEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> OWNER_UUID = SynchedEntityData.defineId(SpiritBeastEntity.class, EntityDataSerializers.STRING);

    public enum BeastType {
        NORMAL(0, 1.0, 1.0),
        SPIRIT(1, 2.0, 2.0),
        ANCIENT(2, 5.0, 4.0);

        public final int id;
        public final double healthMultiplier;
        public final double damageMultiplier;

        BeastType(int id, double healthMultiplier, double damageMultiplier) {
            this.id = id;
            this.healthMultiplier = healthMultiplier;
            this.damageMultiplier = damageMultiplier;
        }

        public static BeastType fromId(int id) {
            for (BeastType type : values()) {
                if (type.id == id) return type;
            }
            return NORMAL;
        }
    }

    public SpiritBeastEntity(EntityType<? extends SpiritBeastEntity> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(BEAST_TYPE, BeastType.NORMAL.id);
        entityData.define(CULTIVATION_REALM, 1);
        entityData.define(TAMED, false);
        entityData.define(OWNER_UUID, "");
    }

    public void setBeastType(BeastType type) {
        entityData.set(BEAST_TYPE, type.id);
        refreshAttributes();
    }

    public BeastType getBeastType() {
        return BeastType.fromId(entityData.get(BEAST_TYPE));
    }

    public void setCultivationRealm(int realmTier) {
        entityData.set(CULTIVATION_REALM, realmTier);
        refreshAttributes();
    }

    public int getCultivationRealm() {
        return entityData.get(CULTIVATION_REALM);
    }

    public boolean isTamed() {
        return entityData.get(TAMED);
    }

    public void setTamed(boolean tamed) {
        entityData.set(TAMED, tamed);
    }

    public void setOwner(Player player) {
        if (player != null) {
            entityData.set(OWNER_UUID, player.getUUID().toString());
            setTamed(true);
        }
    }

    @Nullable
    public Player getOwner() {
        String uuidStr = entityData.get(OWNER_UUID);
        if (!uuidStr.isEmpty() && level() instanceof ServerLevel serverLevel) {
            return serverLevel.getPlayerByUUID(java.util.UUID.fromString(uuidStr));
        }
        return null;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.0, 10.0f, 2.0f, false));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(ForgeMod.STEP_HEIGHT_ADDITION.get(), 1.0)
                .add(ForgeMod.SWIM_SPEED.get(), 1.0);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
    }

    protected void refreshAttributes() {
        BeastType type = getBeastType();
        int realm = getCultivationRealm();

        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20.0 * type.healthMultiplier * (1.0 + realm * 0.5));
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(4.0 * type.damageMultiplier * (1.0 + realm * 0.3));
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.3 * (1.0 + realm * 0.1));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("beastType", getBeastType().id);
        tag.putInt("cultivationRealm", getCultivationRealm());
        tag.putBoolean("tamed", isTamed());
        tag.putString("ownerUUID", entityData.get(OWNER_UUID));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setBeastType(BeastType.fromId(tag.getInt("beastType")));
        setCultivationRealm(tag.getInt("cultivationRealm"));
        setTamed(tag.getBoolean("tamed"));
        if (tag.contains("ownerUUID")) {
            entityData.set(OWNER_UUID, tag.getString("ownerUUID"));
        }
    }

    @Override
    public net.minecraft.world.InteractionResult mobInteract(Player player, net.minecraft.world.InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!isTamed() && !level().isClientSide && stack.is(ModItems.BEAST_CORE.get())) {
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            setOwner(player);
            level().broadcastEntityEvent(this, (byte) 7);
            return net.minecraft.world.InteractionResult.SUCCESS;
        }

        if (isTamed() && getOwner() == player && level().isClientSide && stack.is(ModItems.SPIRIT_BEAST_CORE.get())) {
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            heal(20.0f);
            return net.minecraft.world.InteractionResult.SUCCESS;
        }

        if (isTamed() && getOwner() == player && stack.isEmpty()) {
            if (!level().isClientSide) {
                setOrderedToSit(!isOrderedToSit());
            }
            return net.minecraft.world.InteractionResult.SUCCESS;
        }

        return super.mobInteract(player, hand);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WOLF_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WOLF_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WOLF_DEATH;
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (level().isClientSide && getCultivationRealm() > 0) {
            if (random.nextInt(10) == 0) {
                level().addParticle(ParticleTypes.ENCHANTED_HIT,
                        getX() + (random.nextDouble() - 0.5) * getBbWidth(),
                        getY() + random.nextDouble() * getBbHeight(),
                        getZ() + (random.nextDouble() - 0.5) * getBbWidth(),
                        0, 0.1, 0);
            }
        }
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        SpiritBeastEntity baby = ModEntities.SPIRIT_BEAST.get().create(level);
        if (baby != null) {
            baby.setBeastType(getBeastType());
            baby.setCultivationRealm(Math.max(getCultivationRealm(), ((SpiritBeastEntity) otherParent).getCultivationRealm()));
        }
        return baby;
    }

    @Override
    public boolean canMate(Animal other) {
        return other instanceof SpiritBeastEntity &&
                getBeastType() == ((SpiritBeastEntity) other).getBeastType() &&
                isTamed() && ((SpiritBeastEntity) other).isTamed();
    }
}