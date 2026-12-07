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

public class WindWalkSpell extends Spell {
    public WindWalkSpell() {
        super(new Builder("wind_walk", "Wind Walk", "Wind Walk", SpellCategory.WIND)
                .minRealmTier(3)
                .baseQiCost(500)
                .baseCooldownTicks(400)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("wind_walk_cast")
                .castTimeSeconds(1.5f)
                .requiresTarget(false)
                .isChannelled(true));
    }

    @Override
    protected void onCast(Player player, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            if (isChanneling(player)) {
                maintainWindWalk(serverLevel, player, level);
            } else {
                startWindWalk(serverLevel, player, level);
            }
        }
    }

    @Override
    protected void onCast(Player player, LivingEntity target, int level) {
        onCast(player, level);
    }

    private boolean isChanneling(Player player) {
        return player.getPersistentData().getBoolean("wind_walk_active");
    }

    private void startWindWalk(ServerLevel level, Player caster, int spellLevel) {
        caster.getPersistentData().putBoolean("wind_walk_active", true);
        caster.getPersistentData().putLong("wind_walk_end", level.getGameTime() + 600 + spellLevel * 100);
        caster.getPersistentData().putFloat("wind_walk_speed", 1.0f + spellLevel * 0.2f);

        level.sendParticles(ParticleTypes.CLOUD, caster.getX(), caster.getY(), caster.getZ(), 50, 2, 2, 2, 0.1);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 2.0f, 1.0f);

        caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 600 + spellLevel * 100, spellLevel, false, true));
        caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.SLOW_FALLING, 600 + spellLevel * 100, 0, false, true));
    }

    private void maintainWindWalk(ServerLevel level, Player caster, int spellLevel) {
        long endTime = caster.getPersistentData().getLong("wind_walk_end");

        if (level.getGameTime() >= endTime || !caster.isAlive()) {
            endWindWalk(level, caster);
            return;
        }

        long qiCostPerTick = getQiCost(spellLevel) / 20;
        if (!com.renegadeimmortal.util.CultivationUtil.consumeQi(caster, qiCostPerTick)) {
            endWindWalk(level, caster);
            return;
        }

        if (level.getGameTime() % 5 == 0) {
            level.sendParticles(ParticleTypes.CLOUD, caster.getX(), caster.getY(), caster.getZ(), 20, 1, 1, 1, 0.1);
        }
    }

    private void endWindWalk(ServerLevel level, Player caster) {
        caster.getPersistentData().remove("wind_walk_active");
        caster.getPersistentData().remove("wind_walk_end");
        caster.getPersistentData().remove("wind_walk_speed");

        level.sendParticles(ParticleTypes.EXPLOSION, caster.getX(), caster.getY(), caster.getZ(), 30, 2, 2, 2, 0.1);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 1.5f, 1.0f);
    }
}