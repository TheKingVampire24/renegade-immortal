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

public class CauseEffectSpell extends Spell {
    public CauseEffectSpell() {
        super(new Builder("cause_effect", "Cause & Effect", "Cause & Effect", SpellCategory.KARMA)
                .minRealmTier(5)
                .baseQiCost(3000)
                .baseCooldownTicks(1200)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("cause_effect_cast")
                .castTimeSeconds(2.0f)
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

            for (double d = 0; d < casterPos.distanceTo(targetPos); d += 0.3) {
                Vec3 point = casterPos.lerp(targetPos, d / casterPos.distanceTo(targetPos));
                serverLevel.sendParticles(ParticleTypes.ENCHANTED_HIT, point.x, point.y, point.z, 5, 0.1, 0.1, 0.1, 0.05);
                serverLevel.sendParticles(ParticleTypes.GLOW, point.x, point.y, point.z, 3, 0.05, 0.05, 0.05, 0.02);
            }

            serverLevel.playSound(null, targetPos.x, targetPos.y, targetPos.z, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 2.0f, 1.0f);

            int existingKarma = target.getPersistentData().getInt("karma");
            int damage = Math.abs(existingKarma) * 2 + spellLevel * 10;
            target.hurt(serverLevel.damageSources().magic(), damage);

            target.getPersistentData().putInt("karma", 0);

            serverLevel.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, target.getX(), target.getY(), target.getZ(), 50, 1, 1, 1, 0.1);
            serverLevel.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 2.0f, 1.5f);
        }
    }
}