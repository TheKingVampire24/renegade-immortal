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

public class KarmaReflectionSpell extends Spell {
    public KarmaReflectionSpell() {
        super(new Builder("karma_reflection", "Karma Reflection", "Karma Reflection", SpellCategory.KARMA)
                .minRealmTier(5)
                .baseQiCost(2000)
                .baseCooldownTicks(600)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("karma_reflection_cast")
                .castTimeSeconds(1.5f)
                .requiresTarget(false)
                .isChannelled(true));
    }

    @Override
    protected void onCast(Player player, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            if (isChanneling(player)) {
                maintainReflection(serverLevel, player, level);
            } else {
                startReflection(serverLevel, player, level);
            }
        }
    }

    @Override
    protected void onCast(Player player, LivingEntity target, int level) {
        onCast(player, level);
    }

    private boolean isChanneling(Player player) {
        return player.getPersistentData().getBoolean("karma_reflection_active");
    }

    private void startReflection(ServerLevel level, Player caster, int spellLevel) {
        caster.getPersistentData().putBoolean("karma_reflection_active", true);
        caster.getPersistentData().putLong("karma_reflection_end", level.getGameTime() + 400 + spellLevel * 100);
        caster.getPersistentData().putInt("karma_reflection_power", spellLevel);

        level.sendParticles(ParticleTypes.ENCHANTED_HIT, caster.getX(), caster.getY(), caster.getZ(), 50, 2, 2, 2, 0.1);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 2.0f, 1.0f);

        caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 400 + spellLevel * 100, spellLevel, false, true));
    }

    private void maintainReflection(ServerLevel level, Player caster, int spellLevel) {
        long endTime = caster.getPersistentData().getLong("karma_reflection_end");

        if (level.getGameTime() >= endTime || !caster.isAlive()) {
            endReflection(level, caster);
            return;
        }

        long qiCostPerTick = getQiCost(spellLevel) / 20;
        if (!com.renegadeimmortal.util.CultivationUtil.consumeQi(caster, qiCostPerTick)) {
            endReflection(level, caster);
            return;
        }

        if (level.getGameTime() % 5 == 0) {
            level.sendParticles(ParticleTypes.ENCHANTED_HIT, caster.getX(), caster.getY(), caster.getZ(), 20, 2, 2, 2, 0.1);
        }
    }

    private void endReflection(ServerLevel level, Player caster) {
        caster.getPersistentData().remove("karma_reflection_active");
        caster.getPersistentData().remove("karma_reflection_end");
        caster.getPersistentData().remove("karma_reflection_power");

        level.sendParticles(ParticleTypes.EXPLOSION, caster.getX(), caster.getY(), caster.getZ(), 30, 2, 2, 2, 0.1);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1.5f, 1.2f);
    }
}