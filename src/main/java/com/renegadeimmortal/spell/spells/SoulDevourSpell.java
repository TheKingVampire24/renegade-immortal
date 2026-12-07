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

public class SoulDevourSpell extends Spell {
    public SoulDevourSpell() {
        super(new Builder("soul_devour", "Soul Devour", "Soul Devour", SpellCategory.SOUL)
                .minRealmTier(5)
                .baseQiCost(3000)
                .baseCooldownTicks(600)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("soul_devour_cast")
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

            for (double d = 0; d < casterPos.distanceTo(targetPos); d += 0.2) {
                Vec3 point = casterPos.lerp(targetPos, d / casterPos.distanceTo(targetPos));
                serverLevel.sendParticles(ParticleTypes.SOUL, point.x, point.y, point.z, 5, 0.1, 0.1, 0.1, 0.05);
                serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, point.x, point.y, point.z, 3, 0.05, 0.05, 0.05, 0.02);
            }

            float damage = 10.0f + spellLevel * 3.0f;
            target.hurt(serverLevel.damageSources().magic(), damage);

            var dataOpt = com.renegadeimmortal.util.CultivationUtil.getCultivationData(player);
            if (dataOpt.isPresent()) {
                long soulGain = (long) (target.getMaxHealth() * 20 * (1.0 + spellLevel * 0.2));
                dataOpt.get().addSoulPower(soulGain);
                player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                        "spell.renegadeimmortal.soul_devour.soul_absorbed", soulGain).withStyle(net.minecraft.ChatFormatting.DARK_PURPLE));
            }

            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, target.getX(), target.getY(), target.getZ(), 50, 1, 1, 1, 0.2);
            serverLevel.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 2.0f, 0.8f);
        }
    }
}