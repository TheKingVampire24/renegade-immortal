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

public class RestrictionArraySpell extends Spell {
    public RestrictionArraySpell() {
        super(new Builder("restriction_array", "Restriction Array", "Restriction Array", SpellCategory.RESTRICTION)
                .minRealmTier(4)
                .baseQiCost(1000)
                .baseCooldownTicks(800)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("restriction_array_cast")
                .castTimeSeconds(3.0f)
                .requiresTarget(false));
    }

    @Override
    protected void onCast(Player player, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            Vec3 pos = player.position();
            double radius = 8.0 + level * 1.0;
            int duration = 200 + level * 50;

            serverLevel.sendParticles(ParticleTypes.ENCHANT, pos.x, pos.y, pos.z, 100, radius, 2, radius, 0.1);
            serverLevel.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 50, radius, 2, radius, 0.05);
            serverLevel.playSound(null, pos.x, pos.y, pos.z, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 2.0f, 1.0f);

            for (int i = 0; i < 24; i++) {
                double angle = (i / 24.0) * Math.PI * 2;
                BlockPos edge = BlockPos.containing(
                        pos.x + Math.cos(angle) * radius,
                        pos.y,
                        pos.z + Math.sin(angle) * radius
                );
            }
        }
    }

    @Override
    protected void onCast(Player player, LivingEntity target, int level) {
    }
}