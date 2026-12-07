package com.renegadeimmortal.spell.spells;

import com.renegadeimmortal.spell.Spell;
import com.renegadeimmortal.spell.SpellCategory;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TimeStopSpell extends Spell {
    private static final Map<UUID, EntityState> FROZEN_ENTITIES = new ConcurrentHashMap<>();

    public TimeStopSpell() {
        super(new Builder("time_stop", "Time Stop", "Time Stop", SpellCategory.TIME)
                .minRealmTier(5)
                .baseQiCost(5000)
                .baseCooldownTicks(2400)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("time_stop_cast")
                .castTimeSeconds(3.0f)
                .requiresTarget(false)
                .isChannelled(true));
    }

    @Override
    protected void onCast(Player player, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            if (isChanneling(player)) {
                maintainTimeStop(serverLevel, player, level);
            } else {
                startTimeStop(serverLevel, player, level);
            }
        }
    }

    @Override
    protected void onCast(Player player, LivingEntity target, int level) {
        onCast(player, level);
    }

    private boolean isChanneling(Player player) {
        return player.getPersistentData().getBoolean("time_stop_active");
    }

    private void startTimeStop(ServerLevel level, Player caster, int spellLevel) {
        int radius = 15 + spellLevel * 3;
        int duration = 40 + spellLevel * 10;

        Vec3 pos = caster.position();

        AABB box = new AABB(pos.x - radius, pos.y - radius, pos.z - radius,
                pos.x + radius, pos.y + radius, pos.z + radius);

        List<Entity> entities = level.getEntitiesOfClass(Entity.class, box, e -> e != caster);

        for (Entity entity : entities) {
            EntityState state = new EntityState(entity);
            FROZEN_ENTITIES.put(entity.getUUID(), state);

            entity.getPersistentData().putBoolean("time_frozen", true);
            entity.getPersistentData().putLong("time_freeze_end", level.getGameTime() + duration);
        }

        createTimeStopVisuals(level, pos, radius);

        caster.getPersistentData().putBoolean("time_stop_active", true);
        caster.getPersistentData().putLong("time_stop_end", level.getGameTime() + duration);
        caster.getPersistentData().putInt("time_stop_radius", radius);

        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 2.0f, 0.3f);
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1.0f, 0.5f);
    }

    private void maintainTimeStop(ServerLevel level, Player caster, int spellLevel) {
        long endTime = caster.getPersistentData().getLong("time_stop_end");
        int radius = caster.getPersistentData().getInt("time_stop_radius");
        Vec3 pos = caster.position();

        if (level.getGameTime() >= endTime || !caster.isAlive()) {
            endTimeStop(level, caster);
            return;
        }

        long qiCostPerTick = getQiCost(spellLevel) / 20;
        if (!com.renegadeimmortal.util.CultivationUtil.consumeQi(caster, qiCostPerTick)) {
            endTimeStop(level, caster);
            return;
        }

        if (level.getGameTime() % 5 == 0) {
            createTimeStopVisuals(level, pos, radius);
        }

        for (Entity entity : level.getEntitiesOfClass(Entity.class,
                new AABB(pos.x - radius, pos.y - radius, pos.z - radius,
                        pos.x + radius, pos.y + radius, pos.z + radius))) {
            if (entity != caster) {
                entity.getPersistentData().putBoolean("time_frozen", true);
                entity.setDeltaMovement(Vec3.ZERO);
            }
        }
    }

    private void endTimeStop(ServerLevel level, Player caster) {
        caster.getPersistentData().remove("time_stop_active");
        caster.getPersistentData().remove("time_stop_end");
        caster.getPersistentData().remove("time_stop_radius");

        for (Map.Entry<UUID, EntityState> entry : FROZEN_ENTITIES.entrySet()) {
            Entity entity = level.getEntity(entry.getKey());
            if (entity != null) {
                entity.getPersistentData().remove("time_frozen");
                entity.getPersistentData().remove("time_freeze_end");
                entry.getValue().restore(entity);
            }
        }
        FROZEN_ENTITIES.clear();

        Vec3 pos = caster.position();
        level.sendParticles(ParticleTypes.EXPLOSION, pos.x, pos.y, pos.z, 30, 5, 5, 5, 0.1);
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 1.5f, 1.2f);
    }

    private void createTimeStopVisuals(ServerLevel level, Vec3 center, int radius) {
        for (int i = 0; i < 3; i++) {
            double r = radius * (0.3 + i * 0.3);
            level.sendParticles(ParticleTypes.ENCHANT, center.x, center.y, center.z, 20, r, 2, r, 0.05);
            level.sendParticles(ParticleTypes.END_ROD, center.x, center.y + 1, center.z, 15, r, 2, r, 0.03);
        }

        for (int i = 0; i < 10; i++) {
            double angle = (i / 10.0) * Math.PI * 2;
            double r = radius * 0.8;
            Vec3 point = new Vec3(center.x + Math.cos(angle) * r, center.y + 1, center.z + Math.sin(angle) * r);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, point.x, point.y, point.z, 2, 0.1, 0.1, 0.1, 0.01);
        }
    }

    public static boolean isEntityFrozen(Entity entity) {
        return entity.getPersistentData().getBoolean("time_frozen");
    }

    public static void onEntityTick(Entity entity) {
        if (isEntityFrozen(entity)) {
            entity.setDeltaMovement(Vec3.ZERO);
        }
    }

    private static class EntityState {
        final Vec3 position;
        final Vec3 deltaMovement;
        final float yaw, pitch;
        final boolean onGround;

        EntityState(Entity entity) {
            this.position = entity.position();
            this.deltaMovement = entity.getDeltaMovement();
            this.yaw = entity.getYRot();
            this.pitch = entity.getXRot();
            this.onGround = entity.onGround();
        }

        void restore(Entity entity) {
            entity.setDeltaMovement(deltaMovement);
            entity.setYRot(yaw);
            entity.setXRot(pitch);
        }
    }
}