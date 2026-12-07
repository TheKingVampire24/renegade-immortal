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

public class WindBladeSpell extends Spell {
    public WindBladeSpell() {
        super(new Builder("wind_blade", "Wind Blade", "Wind Blade", SpellCategory.WIND)
                .minRealmTier(2)
                .baseQiCost(300)
                .baseCooldownTicks(100)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.RARE)
                .animationName("wind_blade_cast")
                .castTimeSeconds(1.0f)
                .requiresTarget(true));
    }

    @Override
    protected void onCast(Player player, int level) {
    }

    @Override
    protected void onCast(Player player, LivingEntity target, int spellLevel) {
        if (player.level() instanceof ServerLevel serverLevel) {
            Vec3 pos = player.getEyePosition();
            Vec3 targetPos = target.getEyePosition();
            Vec3 direction = targetPos.subtract(pos).normalize();

            for (double d = 0; d < pos.distanceTo(targetPos); d += 0.2) {
                Vec3 point = pos.add(direction.scale(d));
                serverLevel.sendParticles(ParticleTypes.CLOUD, point.x, point.y, point.z, 5, 0.2, 0.2, 0.2, 0.1);
                serverLevel.sendParticles(ParticleTypes.CRIT, point.x, point.y, point.z, 3, 0.1, 0.1, 0.1, 0.05);
            }

            float damage = 8.0f + spellLevel * 2.0f;
            target.hurt(serverLevel.damageSources().magic(), damage);

            serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY(), target.getZ(), 20, 1, 1, 1, 0.1);
            serverLevel.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0f, 1.5f);
        }
    }
}