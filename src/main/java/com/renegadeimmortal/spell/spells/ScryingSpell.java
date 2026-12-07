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

public class ScryingSpell extends Spell {
    public ScryingSpell() {
        super(new Builder("scrying", "Scrying", "Scrying", SpellCategory.DIVINATION)
                .minRealmTier(4)
                .baseQiCost(1500)
                .baseCooldownTicks(600)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("scrying_cast")
                .castTimeSeconds(2.0f)
                .requiresTarget(false)
                .isChannelled(true));
    }

    @Override
    protected void onCast(Player player, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            if (isChanneling(player)) {
                maintainScrying(serverLevel, player, level);
            } else {
                startScrying(serverLevel, player, level);
            }
        }
    }

    @Override
    protected void onCast(Player player, net.minecraft.world.entity.LivingEntity target, int level) {
        onCast(player, level);
    }

    private boolean isChanneling(Player player) {
        return player.getPersistentData().getBoolean("scrying_active");
    }

    private void startScrying(ServerLevel level, Player caster, int spellLevel) {
        caster.getPersistentData().putBoolean("scrying_active", true);
        caster.getPersistentData().putLong("scrying_end", level.getGameTime() + 400 + spellLevel * 100);
        caster.getPersistentData().putInt("scrying_radius", 50 + spellLevel * 20);

        level.sendParticles(ParticleTypes.ENCHANTED_HIT, caster.getX(), caster.getY(), caster.getZ(), 50, 3, 3, 3, 0.1);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 2.0f, 1.0f);

        caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.GLOWING, 400 + spellLevel * 100, spellLevel, false, true));
    }

    private void maintainScrying(ServerLevel level, Player caster, int spellLevel) {
        long endTime = caster.getPersistentData().getLong("scrying_end");
        int radius = caster.getPersistentData().getInt("scrying_radius");

        if (level.getGameTime() >= endTime || !caster.isAlive()) {
            endScrying(level, caster);
            return;
        }

        long qiCostPerTick = getQiCost(spellLevel) / 20;
        if (!com.renegadeimmortal.util.CultivationUtil.consumeQi(caster, qiCostPerTick)) {
            endScrying(level, caster);
            return;
        }

        if (level.getGameTime() % 20 == 0) {
            var entities = level.getEntitiesOfClass(net.minecraft.world.entity.player.Player.class,
                    new net.minecraft.world.phys.AABB(caster.getX() - radius, caster.getY() - radius, caster.getZ() - radius,
                            caster.getX() + radius, caster.getY() + radius, caster.getZ() + radius));

            for (net.minecraft.world.entity.player.Player target : entities) {
                if (target != caster) {
                    target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.GLOWING, 40, spellLevel, false, true));
                }
            }
        }
    }

    private void endScrying(ServerLevel level, Player caster) {
        caster.getPersistentData().remove("scrying_active");
        caster.getPersistentData().remove("scrying_end");
        caster.getPersistentData().remove("scrying_radius");

        level.sendParticles(ParticleTypes.EXPLOSION, caster.getX(), caster.getY(), caster.getZ(), 30, 2, 2, 2, 0.1);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1.5f, 1.2f);
    }
}