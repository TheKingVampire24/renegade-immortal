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

public class DangerSenseSpell extends Spell {
    public DangerSenseSpell() {
        super(new Builder("danger_sense", "Danger Sense", "Danger Sense", SpellCategory.DIVINATION)
                .minRealmTier(3)
                .baseQiCost(300)
                .baseCooldownTicks(400)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.RARE)
                .animationName("danger_sense_cast")
                .castTimeSeconds(1.0f)
                .requiresTarget(false)
                .isChannelled(true));
    }

    @Override
    protected void onCast(Player player, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            if (isChanneling(player)) {
                maintainDangerSense(serverLevel, player, level);
            } else {
                startDangerSense(serverLevel, player, level);
            }
        }
    }

    @Override
    protected void onCast(Player player, net.minecraft.world.entity.LivingEntity target, int level) {
        onCast(player, level);
    }

    private boolean isChanneling(Player player) {
        return player.getPersistentData().getBoolean("danger_sense_active");
    }

    private void startDangerSense(ServerLevel level, Player caster, int spellLevel) {
        caster.getPersistentData().putBoolean("danger_sense_active", true);
        caster.getPersistentData().putLong("danger_sense_end", level.getGameTime() + 600 + spellLevel * 100);
        caster.getPersistentData().putInt("danger_sense_radius", 20 + spellLevel * 5);

        level.sendParticles(ParticleTypes.ENCHANTED_HIT, caster.getX(), caster.getY(), caster.getZ(), 30, 2, 2, 2, 0.1);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 2.0f, 1.2f);

        caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.GLOWING, 600 + spellLevel * 100, spellLevel - 1, false, true));
    }

    private void maintainDangerSense(ServerLevel level, Player caster, int spellLevel) {
        long endTime = caster.getPersistentData().getLong("danger_sense_end");
        int radius = caster.getPersistentData().getInt("danger_sense_radius");

        if (level.getGameTime() >= endTime || !caster.isAlive()) {
            endDangerSense(level, caster);
            return;
        }

        long qiCostPerTick = getQiCost(spellLevel) / 20;
        if (!com.renegadeimmortal.util.CultivationUtil.consumeQi(caster, qiCostPerTick)) {
            endDangerSense(level, caster);
            return;
        }

        if (level.getGameTime() % 20 == 0) {
            var entities = level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class,
                    new net.minecraft.world.phys.AABB(caster.getX() - radius, caster.getY() - radius, caster.getZ() - radius,
                            caster.getX() + radius, caster.getY() + radius, caster.getZ() + radius));

            for (net.minecraft.world.entity.monster.Monster mob : entities) {
                mob.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.GLOWING, 40, spellLevel, false, true));
            }
        }
    }

    private void endDangerSense(ServerLevel level, Player caster) {
        caster.getPersistentData().remove("danger_sense_active");
        caster.getPersistentData().remove("danger_sense_end");
        caster.getPersistentData().remove("danger_sense_radius");

        level.sendParticles(ParticleTypes.EXPLOSION, caster.getX(), caster.getY(), caster.getZ(), 30, 2, 2, 2, 0.1);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1.5f, 1.2f);
    }
}