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

public class RestrictionCollapseSpell extends Spell {
    public RestrictionCollapseSpell() {
        super(new Builder("restriction_collapse", "Restriction Collapse", "Restriction Collapse", SpellCategory.RESTRICTION)
                .minRealmTier(2)
                .baseQiCost(100)
                .baseCooldownTicks(100)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.RARE)
                .animationName("restriction_collapse_cast")
                .castTimeSeconds(1.0f)
                .requiresTarget(true));
    }

    @Override
    protected void onCast(Player player, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            Vec3 pos = player.position();
            serverLevel.sendParticles(ParticleTypes.EXPLOSION, pos.x, pos.y, pos.z, 30, 3, 3, 3, 0.1);
            serverLevel.playSound(null, pos.x, pos.y, pos.z, SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 2.0f, 1.0f);
        }
    }

    @Override
    protected void onCast(Player player, LivingEntity target, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            target.getPersistentData().remove("restriction_level");
            target.getPersistentData().remove("restriction_end");
            serverLevel.sendParticles(ParticleTypes.END_ROD, target.getX(), target.getY(), target.getZ(), 50, 1, 1, 1, 0.1);
        }
    }
}