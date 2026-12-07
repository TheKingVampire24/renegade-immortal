package com.renegadeimmortal.spell.spells;

import com.renegadeimmortal.spell.Spell;
import com.renegadeimmortal.spell.SpellCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Random;

public class SummonRainSpell extends Spell {
    public SummonRainSpell() {
        super(new Builder("summon_rain", "Summon the Rain", "Summon the Rain", SpellCategory.WATER)
                .minRealmTier(2)
                .baseQiCost(300)
                .baseCooldownTicks(400)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("rain_cast")
                .castTimeSeconds(3.0f)
                .requiresTarget(false));
    }

    @Override
    protected void onCast(Player player, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            Vec3 pos = player.position();

            serverLevel.setRainLevel(1.0f);
            serverLevel.setThunderLevel(level >= 5 ? 1.0f : 0.0f);
            serverLevel.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_WEATHER_CYCLE);

            createRainCloud(serverLevel, pos, level);
            affectEntitiesInRain(serverLevel, pos, level);
        }
    }

    @Override
    protected void onCast(Player player, LivingEntity target, int level) {
        onCast(player, level);
    }

    private void createRainCloud(ServerLevel level, Vec3 center, int spellLevel) {
        int radius = 15 + spellLevel * 2;
        int height = 20;
        int duration = 600 + spellLevel * 100;

        for (int y = 0; y < height; y += 2) {
            for (int i = 0; i < 20; i++) {
                double angle = (i / 20.0) * Math.PI * 2;
                double r = radius * (0.3 + 0.7 * level.random.nextDouble());
                Vec3 point = new Vec3(
                        center.x + Math.cos(angle) * r,
                        center.y + height - y,
                        center.z + Math.sin(angle) * r
                );
                level.sendParticles(ParticleTypes.RAIN, point.x, point.y, point.z, 1, 0, 0, 0, 0);
                level.sendParticles(ParticleTypes.DRIPPING_WATER, point.x, point.y, point.z, 1, 0, 0, 0, 0);
            }
        }

        level.playSound(null, center.x, center.y, center.z, SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, 2.0f, 0.8f);
        if (spellLevel >= 5) {
            level.playSound(null, center.x, center.y, center.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 1.0f, 1.0f);
        }
    }

    private void affectEntitiesInRain(ServerLevel level, Vec3 center, int spellLevel) {
        int radius = 15 + spellLevel * 2;
        double healAmount = 2.0 + spellLevel * 0.5;
        double damageAmount = 3.0 + spellLevel * 1.0;

        AABB box = new AABB(center.x - radius, center.y - radius, center.z - radius,
                center.x + radius, center.y + radius, center.z + radius);

        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, box);

        for (LivingEntity entity : entities) {
            double dist = entity.position().distanceTo(center);
            if (dist > radius) continue;

            boolean isAlly = false;
            if (entity instanceof Player targetPlayer) {
                isAlly = targetPlayer.getTeam() != null && targetPlayer.getTeam() == ((Player) level.getNearestPlayer(center.x, center.y, center.z, -1.0, false)).getTeam();
            }

            if (isAlly || entity == level.getNearestPlayer(center.x, center.y, center.z, -1.0, false)) {
                entity.heal((float) healAmount);
                entity.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.REGENERATION, 200, spellLevel - 1));
            } else {
                entity.hurt(level.damageSources().magic(), (float) damageAmount);
                entity.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 100, 0));
            }
        }
    }
}