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

public class IronBodySpell extends Spell {
    public IronBodySpell() {
        super(new Builder("iron_body", "Iron Body", "Iron Body", SpellCategory.BODY)
                .minRealmTier(2)
                .baseQiCost(300)
                .baseCooldownTicks(400)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.RARE)
                .animationName("iron_body_cast")
                .castTimeSeconds(1.0f)
                .requiresTarget(false)
                .isChannelled(true));
    }

    @Override
    protected void onCast(Player player, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            if (isChanneling(player)) {
                maintainIronBody(serverLevel, player, level);
            } else {
                startIronBody(serverLevel, player, level);
            }
        }
    }

    @Override
    protected void onCast(Player player, net.minecraft.world.entity.LivingEntity target, int level) {
        onCast(player, level);
    }

    private boolean isChanneling(Player player) {
        return player.getPersistentData().getBoolean("iron_body_active");
    }

    private void startIronBody(ServerLevel level, Player caster, int spellLevel) {
        caster.getPersistentData().putBoolean("iron_body_active", true);
        caster.getPersistentData().putLong("iron_body_end", level.getGameTime() + 400 + spellLevel * 100);
        caster.getPersistentData().putInt("iron_body_power", spellLevel);

        level.sendParticles(ParticleTypes.ENCHANT, caster.getX(), caster.getY(), caster.getZ(), 50, 2, 2, 2, 0.1);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 2.0f, 1.0f);

        caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 400 + spellLevel * 100, spellLevel * 2, false, true));
        caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 400 + spellLevel * 100, spellLevel, false, true));
    }

    private void maintainIronBody(ServerLevel level, Player caster, int spellLevel) {
        long endTime = caster.getPersistentData().getLong("iron_body_end");

        if (level.getGameTime() >= endTime || !caster.isAlive()) {
            endIronBody(level, caster);
            return;
        }

        long qiCostPerTick = getQiCost(spellLevel) / 20;
        if (!com.renegadeimmortal.util.CultivationUtil.consumeQi(caster, qiCostPerTick)) {
            endIronBody(level, caster);
            return;
        }

        if (level.getGameTime() % 5 == 0) {
            level.sendParticles(ParticleTypes.ENCHANT, caster.getX(), caster.getY(), caster.getZ(), 20, 1, 1, 1, 0.1);
        }
    }

    private void endIronBody(ServerLevel level, Player caster) {
        caster.getPersistentData().remove("iron_body_active");
        caster.getPersistentData().remove("iron_body_end");
        caster.getPersistentData().remove("iron_body_power");

        level.sendParticles(ParticleTypes.EXPLOSION, caster.getX(), caster.getY(), caster.getZ(), 30, 2, 2, 2, 0.1);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.5f, 1.2f);
    }
}