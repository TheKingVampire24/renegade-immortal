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

public class CallWindSpell extends Spell {
    public CallWindSpell() {
        super(new Builder("call_wind", "Call the Wind", "Call the Wind", SpellCategory.WIND)
                .minRealmTier(2)
                .baseQiCost(200)
                .baseCooldownTicks(200)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("wind_cast")
                .castTimeSeconds(2.0f)
                .requiresTarget(false));
    }

    @Override
    protected void onCast(Player player, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            Vec3 pos = player.position();
            Vec3 look = player.getLookAngle();

            createWindVortex(serverLevel, pos, look, level);
            pushEntitiesInCone(serverLevel, pos, look, level);
        }
    }

    @Override
    protected void onCast(Player player, LivingEntity target, int level) {
        onCast(player, level);
    }

    private void createWindVortex(ServerLevel level, Vec3 center, Vec3 direction, int spellLevel) {
        double radius = 3.0 + spellLevel * 0.3;
        int length = 10 + spellLevel * 2;
        double damage = 4.0 + spellLevel * 1.5;

        for (int i = 0; i < length; i++) {
            Vec3 point = center.add(direction.scale(i));
            double currentRadius = radius * (1.0 - i / (double) length * 0.5);

            level.sendParticles(ParticleTypes.CLOUD, point.x, point.y, point.z,
                    10, currentRadius, 0.5, currentRadius, 0.2);
            level.sendParticles(ParticleTypes.CLOUD, point.x, point.y, point.z,
                    5, currentRadius, 0.5, currentRadius, 0.1);
        }

        level.playSound(null, center.x, center.y, center.z, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 2.0f, 0.5f);
    }

    private void pushEntitiesInCone(ServerLevel level, Vec3 center, Vec3 direction, int spellLevel) {
        double radius = 3.0 + spellLevel * 0.3;
        int length = 10 + spellLevel * 2;
        double force = 1.5 + spellLevel * 0.3;

        AABB box = new AABB(center.x - radius, center.y - radius, center.z - radius,
                center.x + direction.x * length + radius,
                center.y + direction.y * length + radius,
                center.z + direction.z * length + radius);

        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, box);

        for (LivingEntity entity : entities) {
            if (entity == level.getNearestPlayer(center.x, center.y, center.z, -1.0, false)) continue;

            Vec3 toEntity = entity.position().subtract(center);
            double projection = toEntity.dot(direction);

            if (projection > 0 && projection < length) {
                double perpendicularDist = toEntity.subtract(direction.scale(projection)).length();
                if (perpendicularDist < radius + entity.getBbWidth()) {
                    Vec3 push = direction.scale(force).add(0, 0.3, 0);
                    entity.push(push.x, push.y, push.z);
                    entity.hurt(level.damageSources().magic(), (float) (4.0 + spellLevel * 1.5));
                }
            }
        }
    }
}