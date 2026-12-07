package com.renegadeimmortal.spell.spells;

import com.renegadeimmortal.spell.Spell;
import com.renegadeimmortal.spell.SpellCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class RestrictionSpell extends Spell {
    public RestrictionSpell() {
        super(new Builder("restriction", "Restriction", "Restriction", SpellCategory.RESTRICTION)
                .minRealmTier(1)
                .baseQiCost(50)
                .baseCooldownTicks(60)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.RARE)
                .animationName("restriction_cast")
                .castTimeSeconds(1.5f)
                .requiresTarget(true));
    }

    @Override
    protected void onCast(Player player, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            Vec3 pos = player.position();
            createRestrictionField(serverLevel, pos, level);
        }
    }

    @Override
    protected void onCast(Player player, LivingEntity target, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            applyRestriction(target, level);
        }
    }

    private void createRestrictionField(ServerLevel level, Vec3 center, int spellLevel) {
        double radius = 4.0 + spellLevel * 0.5;
        int duration = 100 + spellLevel * 20;

        level.sendParticles(ParticleTypes.ENCHANT, center.x, center.y, center.z, 50, radius, 1, radius, 0.1);
        level.sendParticles(ParticleTypes.END_ROD, center.x, center.y, center.z, 30, radius, 1, radius, 0.05);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.0f, 1.0f);

        AABB box = new AABB(center.x - radius, center.y - radius, center.z - radius,
                center.x + radius, center.y + radius, center.z + radius);
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, box);

        for (LivingEntity entity : entities) {
            if (entity != level.getNearestPlayer(center.x, center.y, center.z, -1.0, false)) {
                applyRestriction(entity, spellLevel);
            }
        }

        for (int i = 0; i < 12; i++) {
            double angle = (i / 12.0) * Math.PI * 2;
            BlockPos pos = BlockPos.containing(
                    center.x + Math.cos(angle) * radius,
                    center.y,
                    center.z + Math.sin(angle) * radius
            );
        }
    }

    private void applyRestriction(LivingEntity entity, int spellLevel) {
        entity.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,
                100 + spellLevel * 20, spellLevel - 1, false, true));
        entity.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.DIG_SLOWDOWN,
                100 + spellLevel * 20, spellLevel - 1, false, true));

        entity.getPersistentData().putInt("restriction_level", spellLevel);
        entity.getPersistentData().putLong("restriction_end", entity.level().getGameTime() + 100 + spellLevel * 20);
    }
}