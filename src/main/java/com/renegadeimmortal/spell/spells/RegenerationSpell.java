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

public class RegenerationSpell extends Spell {
    public RegenerationSpell() {
        super(new Builder("regeneration", "Regeneration", "Regeneration", SpellCategory.BODY)
                .minRealmTier(3)
                .baseQiCost(500)
                .baseCooldownTicks(400)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.RARE)
                .animationName("regeneration_cast")
                .castTimeSeconds(1.0f)
                .requiresTarget(false)
                .isChannelled(true));
    }

    @Override
    protected void onCast(Player player, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            if (isChanneling(player)) {
                maintainRegeneration(serverLevel, player, level);
            } else {
                startRegeneration(serverLevel, player, level);
            }
        }
    }

    @Override
    protected void onCast(Player player, net.minecraft.world.entity.LivingEntity target, int level) {
        onCast(player, level);
    }

    private boolean isChanneling(Player player) {
        return player.getPersistentData().getBoolean("regeneration_active");
    }

    private void startRegeneration(ServerLevel level, Player caster, int spellLevel) {
        caster.getPersistentData().putBoolean("regeneration_active", true);
        caster.getPersistentData().putLong("regeneration_end", level.getGameTime() + 400 + spellLevel * 100);
        caster.getPersistentData().putInt("regeneration_power", spellLevel);

        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, caster.getX(), caster.getY(), caster.getZ(), 50, 2, 2, 2, 0.1);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.BEEHIVE_EXIT, SoundSource.PLAYERS, 2.0f, 1.2f);

        caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.REGENERATION, 400 + spellLevel * 100, spellLevel * 2, false, true));
        caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 400 + spellLevel * 100, spellLevel, false, true));
    }

    private void maintainRegeneration(ServerLevel level, Player caster, int spellLevel) {
        long endTime = caster.getPersistentData().getLong("regeneration_end");

        if (level.getGameTime() >= endTime || !caster.isAlive()) {
            endRegeneration(level, caster);
            return;
        }

        long qiCostPerTick = getQiCost(spellLevel) / 20;
        if (!com.renegadeimmortal.util.CultivationUtil.consumeQi(caster, qiCostPerTick)) {
            endRegeneration(level, caster);
            return;
        }

        if (level.getGameTime() % 20 == 0) {
            caster.heal(1.0f + spellLevel * 0.5f);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, caster.getX(), caster.getY(), caster.getZ(), 20, 1, 1, 1, 0.05);
        }
    }

    private void endRegeneration(ServerLevel level, Player caster) {
        caster.getPersistentData().remove("regeneration_active");
        caster.getPersistentData().remove("regeneration_end");
        caster.getPersistentData().remove("regeneration_power");

        level.sendParticles(ParticleTypes.EXPLOSION, caster.getX(), caster.getY(), caster.getZ(), 30, 2, 2, 2, 0.1);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.BEEHIVE_EXIT, SoundSource.PLAYERS, 1.5f, 1.2f);
    }
}