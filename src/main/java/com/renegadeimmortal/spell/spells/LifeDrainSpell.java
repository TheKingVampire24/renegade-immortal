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

public class LifeDrainSpell extends Spell {
    public LifeDrainSpell() {
        super(new Builder("life_drain", "Life Drain", "Life Drain", SpellCategory.DEATH)
                .minRealmTier(3)
                .baseQiCost(800)
                .baseCooldownTicks(300)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.RARE)
                .animationName("life_drain_cast")
                .castTimeSeconds(1.5f)
                .requiresTarget(true));
    }

    @Override
    protected void onCast(Player player, int level) {
    }

    @Override
    protected void onCast(Player player, LivingEntity target, int spellLevel) {
        if (player.level() instanceof ServerLevel serverLevel) {
            Vec3 casterPos = player.getEyePosition();
            Vec3 targetPos = target.getEyePosition();
            Vec3 direction = targetPos.subtract(casterPos).normalize();

            for (double d = 0; d < casterPos.distanceTo(targetPos); d += 0.2) {
                Vec3 point = casterPos.add(direction.scale(d));
                serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, point.x, point.y, point.z, 5, 0.1, 0.1, 0.1, 0.05);
                serverLevel.sendParticles(ParticleTypes.SMOKE, point.x, point.y, point.z, 3, 0.1, 0.1, 0.1, 0.02);
            }

            float damage = 12.0f + spellLevel * 2.0f;
            target.hurt(serverLevel.damageSources().magic(), damage);
            player.heal(Math.min(damage * 0.5f, player.getMaxHealth() - player.getHealth()));

            target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.WITHER, 200 + spellLevel * 40, spellLevel - 1));

            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, target.getX(), target.getY(), target.getZ(), 30, 1, 1, 1, 0.1);
            serverLevel.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.WARDEN_HURT, SoundSource.PLAYERS, 2.0f, 0.8f);
        }
    }
}