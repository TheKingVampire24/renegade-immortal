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

public class PossessionSpell extends Spell {
    public PossessionSpell() {
        super(new Builder("possession", "Possession", "Possession", SpellCategory.SOUL)
                .minRealmTier(5)
                .baseQiCost(10000)
                .baseCooldownTicks(4800)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("possession_cast")
                .castTimeSeconds(3.0f)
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

            for (double d = 0; d < casterPos.distanceTo(targetPos); d += 0.2) {
                Vec3 point = casterPos.lerp(targetPos, d / casterPos.distanceTo(targetPos));
                serverLevel.sendParticles(ParticleTypes.ENCHANTED_HIT, point.x, point.y, point.z, 5, 0.1, 0.1, 0.1, 0.05);
                serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, point.x, point.y, point.z, 3, 0.05, 0.05, 0.05, 0.02);
            }

            serverLevel.playSound(null, targetPos.x, targetPos.y, targetPos.z, SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 3.0f, 0.8f);

            target.getPersistentData().putLong("possession_until", serverLevel.getGameTime() + 400 + spellLevel * 100);
            target.getPersistentData().putInt("possession_level", spellLevel);
            target.getPersistentData().putUUID("possession_caster", player.getUUID());

            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, target.getX(), target.getY(), target.getZ(), 100, 2, 2, 2, 0.2);
            serverLevel.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.WARDEN_DEATH, SoundSource.PLAYERS, 2.0f, 0.5f);
        }
    }
}