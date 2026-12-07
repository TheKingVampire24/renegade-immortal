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

public class DiamondBodySpell extends Spell {
    public DiamondBodySpell() {
        super(new Builder("diamond_body", "Diamond Body", "Diamond Body", SpellCategory.BODY)
                .minRealmTier(5)
                .baseQiCost(10000)
                .baseCooldownTicks(1200)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("diamond_body_cast")
                .castTimeSeconds(1.0f)
                .requiresTarget(false)
                .isChannelled(true));
    }

    @Override
    protected void onCast(Player player, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            if (isChanneling(player)) {
                maintainDiamondBody(serverLevel, player, level);
            } else {
                startDiamondBody(serverLevel, player, level);
            }
        }
    }

    @Override
    protected void onCast(Player player, net.minecraft.world.entity.LivingEntity target, int level) {
        onCast(player, level);
    }

    private boolean isChanneling(Player player) {
        return player.getPersistentData().getBoolean("diamond_body_active");
    }

    private void startDiamondBody(ServerLevel level, Player caster, int spellLevel) {
        caster.getPersistentData().putBoolean("diamond_body_active", true);
        caster.getPersistentData().putLong("diamond_body_end", level.getGameTime() + 600 + spellLevel * 100);
        caster.getPersistentData().putInt("diamond_body_power", spellLevel);

        level.sendParticles(ParticleTypes.ENCHANT, caster.getX(), caster.getY(), caster.getZ(), 100, 3, 3, 3, 0.1);
        level.sendParticles(ParticleTypes.END_ROD, caster.getX(), caster.getY(), caster.getZ(), 50, 3, 3, 3, 0.05);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 3.0f, 1.0f);

        caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 600 + spellLevel * 100, spellLevel * 3, false, true));
        caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 600 + spellLevel * 100, spellLevel * 2, false, true));
        caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 600 + spellLevel * 100, spellLevel * 2, false, true));
    }

    private void maintainDiamondBody(ServerLevel level, Player caster, int spellLevel) {
        long endTime = caster.getPersistentData().getLong("diamond_body_end");

        if (level.getGameTime() >= endTime || !caster.isAlive()) {
            endDiamondBody(level, caster);
            return;
        }

        long qiCostPerTick = getQiCost(spellLevel) / 20;
        if (!com.renegadeimmortal.util.CultivationUtil.consumeQi(caster, qiCostPerTick)) {
            endDiamondBody(level, caster);
            return;
        }

        if (level.getGameTime() % 5 == 0) {
            level.sendParticles(ParticleTypes.END_ROD, caster.getX(), caster.getY(), caster.getZ(), 30, 2, 2, 2, 0.1);
        }
    }

    private void endDiamondBody(ServerLevel level, Player caster) {
        caster.getPersistentData().remove("diamond_body_active");
        caster.getPersistentData().remove("diamond_body_end");
        caster.getPersistentData().remove("diamond_body_power");

        level.sendParticles(ParticleTypes.EXPLOSION, caster.getX(), caster.getY(), caster.getZ(), 50, 3, 3, 3, 0.1);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 2.0f, 1.0f);
    }
}