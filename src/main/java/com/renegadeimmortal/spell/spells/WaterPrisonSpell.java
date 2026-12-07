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

public class WaterPrisonSpell extends Spell {
    public WaterPrisonSpell() {
        super(new Builder("water_prison", "Water Prison", "Water Prison", SpellCategory.WATER)
                .minRealmTier(3)
                .baseQiCost(400)
                .baseCooldownTicks(300)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.RARE)
                .animationName("water_prison_cast")
                .castTimeSeconds(1.5f)
                .requiresTarget(true));
    }

    @Override
    protected void onCast(Player player, int level) {
    }

    @Override
    protected void onCast(Player player, LivingEntity target, int spellLevel) {
        if (player.level() instanceof ServerLevel serverLevel) {
            Vec3 pos = target.position();

            for (int y = 0; y < 5; y++) {
                for (int i = 0; i < 16; i++) {
                    double angle = (i / 16.0) * Math.PI * 2;
                    double radius = 2.0;
                    double x = pos.x + Math.cos(angle) * radius;
                    double z = pos.z + Math.sin(angle) * radius;
                    serverLevel.sendParticles(ParticleTypes.RAIN, x, pos.y + y, z, 10, 0.1, 0.1, 0.1, 0.05);
                }
            }

            serverLevel.playSound(null, pos.x, pos.y, pos.z, SoundEvents.GENERIC_SPLASH, SoundSource.PLAYERS, 2.0f, 1.0f);

            target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 200 + spellLevel * 40, spellLevel * 2, false, true));
            target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.DIG_SLOWDOWN, 200 + spellLevel * 40, spellLevel * 2, false, true));

            float damage = 6.0f + spellLevel * 2.0f;
            target.hurt(serverLevel.damageSources().magic(), damage);
        }
    }
}