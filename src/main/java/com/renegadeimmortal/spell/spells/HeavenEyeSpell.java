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

public class HeavenEyeSpell extends Spell {
    public HeavenEyeSpell() {
        super(new Builder("heaven_eye", "Heaven's Eye", "Heaven's Eye", SpellCategory.DIVINATION)
                .minRealmTier(5)
                .baseQiCost(3000)
                .baseCooldownTicks(1200)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("heaven_eye_cast")
                .castTimeSeconds(1.0f)
                .requiresTarget(false));
    }

    @Override
    protected void onCast(Player player, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.ENCHANTED_HIT, player.getX(), player.getY(), player.getZ(), 100, 3, 3, 3, 0.1);
            serverLevel.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1, player.getZ(), 50, 3, 3, 3, 0.05);
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 3.0f, 0.8f);

            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.GLOWING, 1200, 3, false, true));
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.NIGHT_VISION, 2400, 0, false, true));

            var entities = serverLevel.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
                    new net.minecraft.world.phys.AABB(player.getX() - 100, player.getY() - 50, player.getZ() - 100,
                            player.getX() + 100, player.getY() + 50, player.getZ() + 100));

            for (net.minecraft.world.entity.LivingEntity entity : entities) {
                entity.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.GLOWING, 600, 0, false, true));
            }
        }
    }

    @Override
    protected void onCast(Player player, net.minecraft.world.entity.LivingEntity target, int level) {
        onCast(player, level);
    }
}