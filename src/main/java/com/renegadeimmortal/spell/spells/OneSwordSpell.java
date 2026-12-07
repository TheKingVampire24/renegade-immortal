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

public class OneSwordSpell extends Spell {
    public OneSwordSpell() {
        super(new Builder("one_sword", "One Sword", "One Sword", SpellCategory.SWORD)
                .minRealmTier(5)
                .baseQiCost(10000)
                .baseCooldownTicks(2400)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("one_sword_cast")
                .castTimeSeconds(2.0f)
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

            for (double d = 0; d < pos.distanceTo(targetPos); d += 0.1) {
                Vec3 point = pos.add(direction.scale(d));
                serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, point.x, point.y, point.z, 10, 0.1, 0.1, 0.1, 0.1);
                serverLevel.sendParticles(ParticleTypes.CRIT, point.x, point.y, point.z, 5, 0.1, 0.1, 0.1, 0.05);
            }

            float damage = 50.0f + spellLevel * 10.0f;
            target.hurt(serverLevel.damageSources().playerAttack(player), damage);

            target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.WITHER, 400, spellLevel * 2, false, true));
            target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.WEAKNESS, 400, spellLevel, false, true));

            serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY(), target.getZ(), 100, 2, 2, 2, 0.1);
            serverLevel.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 3.0f, 1.0f);
        }
    }
}