package com.renegadeimmortal.spell.spells;

import com.renegadeimmortal.spell.Spell;
import com.renegadeimmortal.spell.SpellCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SwordFormationSpell extends Spell {
    public SwordFormationSpell() {
        super(new Builder("sword_formation", "Sword Formation", "Sword Formation", SpellCategory.SWORD)
                .minRealmTier(4)
                .baseQiCost(2000)
                .baseCooldownTicks(800)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("sword_formation_cast")
                .castTimeSeconds(2.0f)
                .requiresTarget(true));
    }

    @Override
    protected void onCast(Player player, int level) {
    }

    @Override
    protected void onCast(Player player, LivingEntity target, int spellLevel) {
        if (player.level() instanceof ServerLevel serverLevel) {
            Vec3 pos = target.position();
            int count = 8 + spellLevel;

            for (int i = 0; i < count; i++) {
                double angle = (i / (double) count) * Math.PI * 2;
                double radius = 4.0;
                double x = pos.x + Math.cos(angle) * radius;
                double z = pos.z + Math.sin(angle) * radius;

                serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, x, pos.y + 1, z, 10, 0.1, 0.1, 0.1, 0.1);
            }

            serverLevel.playSound(null, pos.x, pos.y, pos.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 2.0f, 1.5f);

            target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 200, spellLevel * 2, false, true));

            float damage = 10.0f + spellLevel * 3.0f;
            target.hurt(serverLevel.damageSources().magic(), damage);
        }
    }
}
