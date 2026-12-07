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

public class HealingRainSpell extends Spell {
    public HealingRainSpell() {
        super(new Builder("healing_rain", "Healing Rain", "Healing Rain", SpellCategory.WATER)
                .minRealmTier(3)
                .baseQiCost(600)
                .baseCooldownTicks(400)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.RARE)
                .animationName("healing_rain_cast")
                .castTimeSeconds(2.0f)
                .requiresTarget(false));
    }

    @Override
    protected void onCast(Player player, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            Vec3 pos = player.position();
            int radius = 10 + level * 2;

            for (int y = 0; y < 10; y++) {
                for (int i = 0; i < 16; i++) {
                    double angle = (i / 16.0) * Math.PI * 2;
                    double r = radius * (0.3 + 0.7 * player.level().random.nextDouble());
                    double x = pos.x + Math.cos(angle) * r;
                    double z = pos.z + Math.sin(angle) * r;
                    serverLevel.sendParticles(ParticleTypes.RAIN, x, pos.y + y, z, 10, 0.1, 0.1, 0.1, 0.05);
                }
            }

            serverLevel.playSound(null, pos.x, pos.y, pos.z, SoundEvents.WEATHER_RAIN, SoundSource.PLAYERS, 2.0f, 0.8f);

            serverLevel.getEntitiesOfClass(net.minecraft.world.entity.player.Player.class,
                    new net.minecraft.world.phys.AABB(pos.x - radius, pos.y - radius, pos.z - radius,
                            pos.x + radius, pos.y + radius, pos.z + radius))
                    .forEach(p -> {
                        p.heal(4.0f + level * 1.0f);
                        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                                net.minecraft.world.effect.MobEffects.REGENERATION, 200, level - 1, false, true));
                    });
        }
    }

    @Override
    protected void onCast(Player player, net.minecraft.world.entity.LivingEntity target, int level) {
        onCast(player, level);
    }
}