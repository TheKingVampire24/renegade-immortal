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

public class TimeAccelerationSpell extends Spell {
    public TimeAccelerationSpell() {
        super(new Builder("time_acceleration", "Time Acceleration", "Time Acceleration", SpellCategory.TIME)
                .minRealmTier(5)
                .baseQiCost(3000)
                .baseCooldownTicks(1200)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("time_acceleration_cast")
                .castTimeSeconds(1.5f)
                .requiresTarget(false)
                .isChannelled(true));
    }

    @Override
    protected void onCast(Player player, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            if (isChanneling(player)) {
                maintainAcceleration(serverLevel, player, level);
            } else {
                startAcceleration(serverLevel, player, level);
            }
        }
    }

    @Override
    protected void onCast(Player player, LivingEntity target, int level) {
        onCast(player, level);
    }

    private boolean isChanneling(Player player) {
        return player.getPersistentData().getBoolean("time_accel_active");
    }

    private void startAcceleration(ServerLevel level, Player caster, int spellLevel) {
        caster.getPersistentData().putBoolean("time_accel_active", true);
        caster.getPersistentData().putLong("time_accel_end", level.getGameTime() + 600 + spellLevel * 100);
        caster.getPersistentData().putInt("time_accel_speed", 2 + spellLevel);

        level.sendParticles(ParticleTypes.ENCHANT, caster.getX(), caster.getY(), caster.getZ(), 50, 2, 2, 2, 0.1);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 2.0f, 1.2f);

        caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 600 + spellLevel * 100, spellLevel + 1, false, true));
        caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.DIG_SPEED, 600 + spellLevel * 100, spellLevel + 1, false, true));
    }

    private void maintainAcceleration(ServerLevel level, Player caster, int spellLevel) {
        long endTime = caster.getPersistentData().getLong("time_accel_end");

        if (level.getGameTime() >= endTime || !caster.isAlive()) {
            endAcceleration(level, caster);
            return;
        }

        long qiCostPerTick = getQiCost(spellLevel) / 20;
        if (!com.renegadeimmortal.util.CultivationUtil.consumeQi(caster, qiCostPerTick)) {
            endAcceleration(level, caster);
            return;
        }

        if (level.getGameTime() % 5 == 0) {
            level.sendParticles(ParticleTypes.ENCHANT, caster.getX(), caster.getY(), caster.getZ(), 20, 1, 1, 1, 0.1);
        }
    }

    private void endAcceleration(ServerLevel level, Player caster) {
        caster.getPersistentData().remove("time_accel_active");
        caster.getPersistentData().remove("time_accel_end");
        caster.getPersistentData().remove("time_accel_speed");

        level.sendParticles(ParticleTypes.EXPLOSION, caster.getX(), caster.getY(), caster.getZ(), 30, 2, 2, 2, 0.1);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1.5f, 1.2f);
    }
}