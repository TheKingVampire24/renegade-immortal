package com.renegadeimmortal.entity;

import com.renegadeimmortal.init.ModEntities;
import com.renegadeimmortal.util.CultivationUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class TribulationLightningEntity extends Entity {
    private static final EntityDataAccessor<Integer> TRIBULATION_STAGE = SynchedEntityData.defineId(TribulationLightningEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TARGET_PLAYER_ID = SynchedEntityData.defineId(TribulationLightningEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STRIKE_COUNT = SynchedEntityData.defineId(TribulationLightningEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MAX_STRIKES = SynchedEntityData.defineId(TribulationLightningEntity.class, EntityDataSerializers.INT);

    private int strikeTimer = 0;
    private int stageTimer = 0;
    private int currentStage = 1;

    public TribulationLightningEntity(EntityType<? extends TribulationLightningEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
    }

    public TribulationLightningEntity(Level level, Player target, int realmTier) {
        this(ModEntities.TRIBULATION_LIGHTNING.get(), level);
        entityData.set(TARGET_PLAYER_ID, target.getId());
        entityData.set(TRIBULATION_STAGE, 1);
        entityData.set(STRIKE_COUNT, 0);
        entityData.set(MAX_STRIKES, calculateMaxStrikes(realmTier));

        this.setPos(target.getX(), target.getY() + 50, target.getZ());
    }

    private int calculateMaxStrikes(int realmTier) {
        return switch (realmTier) {
            case 1 -> 9;
            case 2 -> 18;
            case 3 -> 36;
            case 4 -> 81;
            case 5 -> 162;
            case 6 -> 361;
            default -> 9;
        };
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(TRIBULATION_STAGE, 1);
        entityData.define(TARGET_PLAYER_ID, 0);
        entityData.define(STRIKE_COUNT, 0);
        entityData.define(MAX_STRIKES, 9);
    }

    @Override
    public void tick() {
        super.tick();

        Player target = getTargetPlayer();
        if (target == null || !target.isAlive()) {
            discard();
            return;
        }

        if (level().isClientSide()) {
            renderTribulationEffects(target);
        } else {
            processTribulation(target);
        }
    }

    private Player getTargetPlayer() {
        int id = entityData.get(TARGET_PLAYER_ID);
        if (level() instanceof ServerLevel serverLevel) {
            return (Player) serverLevel.getEntity(id);
        }
        return null;
    }

    private void renderTribulationEffects(Player target) {
        for (int i = 0; i < 5; i++) {
            double r = 20 + random.nextDouble() * 30;
            double angle = random.nextDouble() * Math.PI * 2;
            double y = 30 + random.nextDouble() * 20;

            level().addParticle(ParticleTypes.SMOKE,
                    target.getX() + Math.cos(angle) * r,
                    target.getY() + y,
                    target.getZ() + Math.sin(angle) * r,
                    0, -0.02, 0);

            if (random.nextInt(3) == 0) {
                level().addParticle(ParticleTypes.ELECTRIC_SPARK,
                        target.getX() + Math.cos(angle) * r,
                        target.getY() + y,
                        target.getZ() + Math.sin(angle) * r,
                        0, 0, 0);
            }
        }

        int strikes = entityData.get(STRIKE_COUNT);
        int maxStrikes = entityData.get(MAX_STRIKES);
        double progress = (double) strikes / maxStrikes;

        if (strikeTimer > 0) {
            strikeTimer--;
            level().addParticle(ParticleTypes.ELECTRIC_SPARK,
                    target.getX(), target.getY() + 2, target.getZ(),
                    0.1, 0.1, 0.1);
        }
    }

    private void processTribulation(Player target) {
        int strikes = entityData.get(STRIKE_COUNT);
        int maxStrikes = entityData.get(MAX_STRIKES);

        if (strikes >= maxStrikes) {
            onTribulationComplete(target);
            discard();
            return;
        }

        strikeTimer--;
        if (strikeTimer <= 0) {
            performLightningStrike(target);
            entityData.set(STRIKE_COUNT, strikes + 1);
            strikeTimer = 40 + random.nextInt(60);

            stageTimer++;
            if (stageTimer >= maxStrikes / 3) {
                stageTimer = 0;
                currentStage = Math.min(currentStage + 1, 3);
                entityData.set(TRIBULATION_STAGE, currentStage);
            }
        }
    }

    private void performLightningStrike(Player target) {
        if (level() instanceof ServerLevel serverLevel) {
            Vec3 strikePos = new Vec3(target.getX(), target.getY(), target.getZ());
            serverLevel.setBlock(BlockPos.containing(strikePos), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);

            net.minecraft.world.entity.LightningBolt bolt = new net.minecraft.world.entity.LightningBolt(
                    net.minecraft.world.entity.EntityType.LIGHTNING_BOLT, serverLevel);
            bolt.setPos(strikePos);
            bolt.setVisualOnly(false);
            serverLevel.addFreshEntity(bolt);

            float damage = calculateStrikeDamage(target);
            target.hurt(serverLevel.damageSources().lightningBolt(), damage);

            AABB area = new AABB(strikePos.x - 3, strikePos.y - 3, strikePos.z - 3,
                    strikePos.x + 3, strikePos.y + 3, strikePos.z + 3);
            List<LivingEntity> entities = serverLevel.getEntitiesOfClass(LivingEntity.class, area);
            for (LivingEntity entity : entities) {
                if (entity != target) {
                    entity.hurt(serverLevel.damageSources().lightningBolt(), damage * 0.5f);
                }
            }

            serverLevel.playSound(null, strikePos.x, strikePos.y, strikePos.z,
                    SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.WEATHER, 2.0f, 1.0f);

            if (random.nextDouble() < 0.1 + currentStage * 0.05) {
                spawnHeartDemon(target);
            }
        }
    }

    private float calculateStrikeDamage(Player target) {
        var dataOpt = CultivationUtil.getCultivationData(target);
        if (dataOpt.isPresent()) {
            var data = dataOpt.get();
            float baseDamage = 10.0f * currentStage;
            return baseDamage * (1.0f + data.getHeartDemonLevel() * 0.2f);
        }
        return 10.0f * currentStage;
    }

    private void spawnHeartDemon(Player target) {
        if (level() instanceof ServerLevel serverLevel) {
            HeartDemonEntity demon = ModEntities.HEART_DEMON.get().create(serverLevel);
            if (demon != null) {
                demon.setPos(target.getX() + (random.nextDouble() - 0.5) * 10, target.getY(), target.getZ() + (random.nextDouble() - 0.5) * 10);
                demon.setTarget(target);
                serverLevel.addFreshEntity(demon);
            }
        }
    }

    private void onTribulationComplete(Player target) {
        var dataOpt = CultivationUtil.getCultivationData(target);
        if (dataOpt.isPresent()) {
            var data = dataOpt.get();
            data.addComprehension(1000);
            data.setHeartDemonLevel(0);

            target.sendSystemMessage(net.minecraft.network.chat.Component.translatable("tribulation.renegadeimmortal.complete")
                    .withStyle(net.minecraft.ChatFormatting.GOLD));
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(TRIBULATION_STAGE, tag.getInt("tribulationStage"));
        entityData.set(TARGET_PLAYER_ID, tag.getInt("targetPlayerId"));
        entityData.set(STRIKE_COUNT, tag.getInt("strikeCount"));
        entityData.set(MAX_STRIKES, tag.getInt("maxStrikes"));
        strikeTimer = tag.getInt("strikeTimer");
        stageTimer = tag.getInt("stageTimer");
        currentStage = tag.getInt("currentStage");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("tribulationStage", entityData.get(TRIBULATION_STAGE));
        tag.putInt("targetPlayerId", entityData.get(TARGET_PLAYER_ID));
        tag.putInt("strikeCount", entityData.get(STRIKE_COUNT));
        tag.putInt("maxStrikes", entityData.get(MAX_STRIKES));
        tag.putInt("strikeTimer", strikeTimer);
        tag.putInt("stageTimer", stageTimer);
        tag.putInt("currentStage", currentStage);
    }
}