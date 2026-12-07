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

public class BerserkSpell extends Spell {
    public BerserkSpell() {
        super(new Builder("berserk", "Berserk", "Berserk", SpellCategory.BODY)
                .minRealmTier(4)
                .baseQiCost(2000)
                .baseCooldownTicks(600)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("berserk_cast")
                .castTimeSeconds(1.0f)
                .requiresTarget(false)
                .isChannelled(true));
    }

    @Override
    protected void onCast(Player player, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            if (isChanneling(player)) {
                maintainBerserk(serverLevel, player, level);
            } else {
                startBerserk(serverLevel, player, level);
            }
        }
    }

    @Override
    protected void onCast(Player player, net.minecraft.world.entity.LivingEntity target, int level) {
        onCast(player, level);
    }

    private boolean isChanneling(Player player) {
        return player.getPersistentData().getBoolean("berserk_active");
    }

    private void startBerserk(ServerLevel level, Player caster, int spellLevel) {
        caster.getPersistentData().putBoolean("berserk_active", true);
        caster.getPersistentData().putLong("berserk_end", level.getGameTime() + 400 + spellLevel * 100);
        caster.getPersistentData().putInt("berserk_power", spellLevel);

        level.sendParticles(ParticleTypes.ANGRY_VILLAGER, caster.getX(), caster.getY(), caster.getZ(), 50, 2, 2, 2, 0.1);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 2.0f, 0.8f);

        caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.DAMAGE_BOOST, 400 + spellLevel * 100, spellLevel + 1, false, true));
        caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 400 + spellLevel * 100, spellLevel, false, true));
        caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 400 + spellLevel * 100, spellLevel, false, true));
    }

    private void maintainBerserk(ServerLevel level, Player caster, int spellLevel) {
        long endTime = caster.getPersistentData().getLong("berserk_end");

        if (level.getGameTime() >= endTime || !caster.isAlive()) {
            endBerserk(level, caster);
            return;
        }

        long qiCostPerTick = getQiCost(spellLevel) / 20;
        if (!com.renegadeimmortal.util.CultivationUtil.consumeQi(caster, qiCostPerTick)) {
            endBerserk(level, caster);
            return;
        }

        if (level.getGameTime() % 5 == 0) {
            level.sendParticles(ParticleTypes.ANGRY_VILLAGER, caster.getX(), caster.getY(), caster.getZ(), 20, 1, 1, 1, 0.1);
        }
    }

    private void endBerserk(ServerLevel level, Player caster) {
        caster.getPersistentData().remove("berserk_active");
        caster.getPersistentData().remove("berserk_end");
        caster.getPersistentData().remove("berserk_power");

        level.sendParticles(ParticleTypes.EXPLOSION, caster.getX(), caster.getY(), caster.getZ(), 30, 2, 2, 2, 0.1);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.RAVAGER_DEATH, SoundSource.PLAYERS, 1.5f, 1.0f);
    }
}