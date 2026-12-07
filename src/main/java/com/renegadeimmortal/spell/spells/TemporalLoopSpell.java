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

public class TemporalLoopSpell extends Spell {
    public TemporalLoopSpell() {
        super(new Builder("temporal_loop", "Temporal Loop", "Temporal Loop", SpellCategory.TIME)
                .minRealmTier(6)
                .baseQiCost(20000)
                .baseCooldownTicks(12000)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("temporal_loop_cast")
                .castTimeSeconds(5.0f)
                .requiresTarget(true));
    }

    @Override
    protected void onCast(Player player, int level) {
    }

    @Override
    protected void onCast(Player player, LivingEntity target, int spellLevel) {
        if (player.level() instanceof ServerLevel serverLevel) {
            Vec3 pos = target.position();

            serverLevel.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 200, 3, 3, 3, 0.1);
            serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, pos.x, pos.y, pos.z, 100, 3, 3, 3, 0.05);
            serverLevel.playSound(null, pos.x, pos.y, pos.z, SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 4.0f, 0.5f);

            target.getPersistentData().putLong("temporal_loop_start", serverLevel.getGameTime());
            target.getPersistentData().putInt("temporal_loop_level", spellLevel);
            target.getPersistentData().putLong("temporal_loop_end", serverLevel.getGameTime() + 1200 + spellLevel * 400);

            serverLevel.sendParticles(ParticleTypes.END_ROD, target.getX(), target.getY(), target.getZ(), 100, 2, 2, 2, 0.1);
            serverLevel.playSound(null, pos.x, pos.y, pos.z, SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 3.0f, 0.8f);
        }
    }
}
