package com.renegadeimmortal.spell.spells;

import com.renegadeimmortal.spell.Spell;
import com.renegadeimmortal.spell.SpellCategory;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class TimeRewindSpell extends Spell {
    public TimeRewindSpell() {
        super(new Builder("time_rewind", "Time Rewind", "Time Rewind", SpellCategory.TIME)
                .minRealmTier(5)
                .baseQiCost(10000)
                .baseCooldownTicks(4800)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("time_rewind_cast")
                .castTimeSeconds(3.0f)
                .requiresTarget(false));
    }

    @Override
    protected void onCast(Player player, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            Vec3 pos = player.position();

            serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, pos.x, pos.y, pos.z, 100, 3, 3, 3, 0.1);
            serverLevel.playSound(null, pos.x, pos.y, pos.z, SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 3.0f, 0.8f);

            var entities = serverLevel.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
                    new net.minecraft.world.phys.AABB(pos.x - 20, pos.y - 20, pos.z - 20,
                            pos.x + 20, pos.y + 20, pos.z + 20));

            for (net.minecraft.world.entity.LivingEntity entity : entities) {
                if (entity != player) {
                    entity.getPersistentData().putLong("time_rewind_snapshot", serverLevel.getGameTime());
                    entity.getPersistentData().putDouble("rewind_x", entity.getX());
                    entity.getPersistentData().putDouble("rewind_y", entity.getY());
                    entity.getPersistentData().putDouble("rewind_z", entity.getZ());
                    entity.getPersistentData().putFloat("rewind_yaw", entity.getYRot());
                    entity.getPersistentData().putFloat("rewind_pitch", entity.getXRot());
                    entity.getPersistentData().putFloat("rewind_health", entity.getHealth());
                }
            }

            // Schedule rewind after 5 seconds
            serverLevel.getServer().execute(() -> {
                try { Thread.sleep(5000); } catch (InterruptedException ignored) {}
                performRewind(serverLevel);
            });
        }
    }

    private void performRewind(ServerLevel serverLevel) {
        var entities = serverLevel.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
                new net.minecraft.world.phys.AABB(-30000000, -64, -30000000, 30000000, 320, 30000000));

        for (net.minecraft.world.entity.LivingEntity entity : entities) {
            if (entity.getPersistentData().contains("rewind_x")) {
                double x = entity.getPersistentData().getDouble("rewind_x");
                double y = entity.getPersistentData().getDouble("rewind_y");
                double z = entity.getPersistentData().getDouble("rewind_z");
                float yaw = entity.getPersistentData().getFloat("rewind_yaw");
                float pitch = entity.getPersistentData().getFloat("rewind_pitch");
                float health = entity.getPersistentData().getFloat("rewind_health");

                entity.teleportTo(x, y, z);
                entity.setYRot(yaw);
                entity.setXRot(pitch);
                entity.setHealth(health);

                entity.getPersistentData().remove("rewind_x");
                entity.getPersistentData().remove("rewind_y");
                entity.getPersistentData().remove("rewind_z");
                entity.getPersistentData().remove("rewind_yaw");
                entity.getPersistentData().remove("rewind_pitch");
                entity.getPersistentData().remove("rewind_health");
                entity.getPersistentData().remove("rewind_snapshot");

                serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, entity.getX(), entity.getY(), entity.getZ(), 30, 1, 1, 1, 0.1);
            }
        }
    }

    @Override
    protected void onCast(Player player, net.minecraft.world.entity.LivingEntity target, int level) {
        onCast(player, level);
    }
}