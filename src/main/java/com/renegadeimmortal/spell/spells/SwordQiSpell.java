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

public class SwordQiSpell extends Spell {
    public SwordQiSpell() {
        super(new Builder("sword_qi", "Sword Qi", "Sword Qi", SpellCategory.SWORD)
                .minRealmTier(2)
                .baseQiCost(200)
                .baseCooldownTicks(60)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.RARE)
                .animationName("sword_qi_cast")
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
                serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, point.x, point.y, point.z, 5, 0.1, 0.1, 0.1, 0.1);
                serverLevel.sendParticles(ParticleTypes.CRIT, point.x, point.y, point.z, 3, 0.1, 0.1, 0.1, 0.05);
            }

            float damage = 8.0f + spellLevel * 2.5f;
            target.hurt(serverLevel.damageSources().playerAttack(player), damage);

            serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY(), target.getZ(), 30, 1, 1, 1, 0.1);
            serverLevel.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 2.0f, 1.5f);
        }
    }
}