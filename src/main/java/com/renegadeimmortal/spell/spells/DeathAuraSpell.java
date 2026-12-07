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

public class DeathAuraSpell extends Spell {
    public DeathAuraSpell() {
        super(new Builder("death_aura", "Death Aura", "Death Aura", SpellCategory.DEATH)
                .minRealmTier(5)
                .baseQiCost(3000)
                .baseCooldownTicks(1200)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("death_aura_cast")
                .castTimeSeconds(2.0f)
                .requiresTarget(false)
                .isChannelled(true));
    }

    @Override
    protected void onCast(Player player, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            if (isChanneling(player)) {
                maintainDeathAura(serverLevel, player, level);
            } else {
                startDeathAura(serverLevel, player, level);
            }
        }
    }

    @Override
    protected void onCast(Player player, LivingEntity target, int level) {
        onCast(player, level);
    }

    private boolean isChanneling(Player player) {
        return player.getPersistentData().getBoolean("death_aura_active");
    }

    private void startDeathAura(ServerLevel level, Player caster, int spellLevel) {
        caster.getPersistentData().putBoolean("death_aura_active", true);
        caster.getPersistentData().putLong("death_aura_end", level.getGameTime() + 600 + spellLevel * 100);
        caster.getPersistentData().putInt("death_aura_radius", 10 + spellLevel * 2);

        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, caster.getX(), caster.getY(), caster.getZ(), 100, 3, 3, 3, 0.2);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.WARDEN_AMBIENT, SoundSource.PLAYERS, 3.0f, 0.8f);

        caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 600 + spellLevel * 100, spellLevel, false, true));
    }

    private void maintainDeathAura(ServerLevel level, Player caster, int spellLevel) {
        long endTime = caster.getPersistentData().getLong("death_aura_end");
        int radius = caster.getPersistentData().getInt("death_aura_radius");
        net.minecraft.world.phys.Vec3 pos = caster.position();

        if (level.getGameTime() >= endTime || !caster.isAlive()) {
            endDeathAura(level, caster);
            return;
        }

        long qiCostPerTick = getQiCost(spellLevel) / 20;
        if (!com.renegadeimmortal.util.CultivationUtil.consumeQi(caster, qiCostPerTick)) {
            endDeathAura(level, caster);
            return;
        }

        if (level.getGameTime() % 10 == 0) {
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.x, pos.y, pos.z, 30, radius, 2, radius, 0.1);
            level.sendParticles(ParticleTypes.SMOKE, pos.x, pos.y, pos.z, 20, radius, 2, radius, 0.1);

            var entities = level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
                    new net.minecraft.world.phys.AABB(pos.x - radius, pos.y - radius, pos.z - radius,
                            pos.x + radius, pos.y + radius, pos.z + radius));

            for (net.minecraft.world.entity.LivingEntity entity : entities) {
                if (entity != caster && entity.distanceTo(caster) < radius) {
                    entity.hurt(level.damageSources().magic(), (float) (4.0 + spellLevel * 1.0));
                    entity.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.WITHER, 100, spellLevel - 1, false, true));
                }
            }
        }
    }

    private void endDeathAura(ServerLevel level, Player caster) {
        caster.getPersistentData().remove("death_aura_active");
        caster.getPersistentData().remove("death_aura_end");
        caster.getPersistentData().remove("death_aura_radius");

        level.sendParticles(ParticleTypes.EXPLOSION, caster.getX(), caster.getY(), caster.getZ(), 50, 3, 3, 3, 0.1);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.WARDEN_DEATH, SoundSource.PLAYERS, 2.0f, 0.8f);
    }
}