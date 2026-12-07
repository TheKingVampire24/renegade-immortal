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

public class IceLanceSpell extends Spell {
    public IceLanceSpell() {
        super(new Builder("ice_lance", "Ice Lance", "Ice Lance", SpellCategory.WATER)
                .minRealmTier(3)
                .baseQiCost(300)
                .baseCooldownTicks(80)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.RARE)
                .animationName("ice_lance_cast")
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
                serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, point.x, point.y, point.z, 5, 0.1, 0.1, 0.1, 0.05);
                serverLevel.sendParticles(ParticleTypes.CRIT, point.x, point.y, point.z, 3, 0.1, 0.1, 0.1, 0.02);
            }

            float damage = 10.0f + spellLevel * 3.0f;
            target.hurt(serverLevel.damageSources().magic(), damage);

            target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 100 + spellLevel * 20, spellLevel, false, true));

            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, target.getX(), target.getY(), target.getZ(), 30, 1, 1, 1, 0.1);
            serverLevel.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 2.0f, 1.5f);
        }
    }
}