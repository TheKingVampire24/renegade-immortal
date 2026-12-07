package com.renegadeimmortal.spell.spells;

import com.renegadeimmortal.cultivation.CultivationData;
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

public class FingerOfDeathSpell extends Spell {
    public FingerOfDeathSpell() {
        super(new Builder("finger_of_death", "Finger of Death", "Finger of Death", SpellCategory.DEATH)
                .minRealmTier(3)
                .baseQiCost(1000)
                .baseCooldownTicks(600)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("death_finger_cast")
                .castTimeSeconds(1.0f)
                .requiresTarget(true));
    }

    @Override
    protected void onCast(Player player, int level) {
    }

    @Override
    protected void onCast(Player player, LivingEntity target, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            performFingerOfDeath(serverLevel, player, target, level);
        }
    }

    private void performFingerOfDeath(ServerLevel level, Player caster, LivingEntity target, int spellLevel) {
        Vec3 casterPos = caster.getEyePosition();
        Vec3 targetPos = target.getEyePosition();
        Vec3 direction = targetPos.subtract(casterPos).normalize();

        for (double d = 0; d < casterPos.distanceTo(targetPos); d += 0.2) {
            Vec3 point = casterPos.add(direction.scale(d));
            level.sendParticles(ParticleTypes.SOUL, point.x, point.y, point.z, 5, 0.1, 0.1, 0.1, 0.05);
            level.sendParticles(ParticleTypes.SMOKE, point.x, point.y, point.z, 3, 0.1, 0.1, 0.1, 0.02);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, point.x, point.y, point.z, 2, 0.1, 0.1, 0.1, 0.01);
        }

        level.sendParticles(ParticleTypes.EXPLOSION, targetPos.x, targetPos.y, targetPos.z, 20, 0.5, 0.5, 0.5, 0.1);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, targetPos.x, targetPos.y, targetPos.z, 30, 0.5, 0.5, 0.5, 0.2);

        level.playSound(null, targetPos.x, targetPos.y, targetPos.z, SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 2.0f, 0.5f);
        level.playSound(null, casterPos.x, casterPos.y, casterPos.z, SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.5f, 0.8f);

        float maxHealthDamage = (float) (target.getMaxHealth() * (0.15 + spellLevel * 0.03));
        float flatDamage = 20.0f + spellLevel * 5.0f;
        float totalDamage = maxHealthDamage + flatDamage;

        target.hurt(level.damageSources().magic(), totalDamage);

        target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.WITHER, 200 + spellLevel * 40, spellLevel - 1));

        if (!target.isAlive()) {
            absorbSoulPower(caster, target, spellLevel);
        }

        if (spellLevel >= 7 && level.random.nextDouble() < 0.1) {
            caster.hurt(level.damageSources().magic(), 10.0f);
            caster.getPersistentData().putInt("karma_debt", caster.getPersistentData().getInt("karma_debt") + 1);
        }
    }

    private void absorbSoulPower(Player caster, LivingEntity target, int spellLevel) {
        var dataOpt = com.renegadeimmortal.util.CultivationUtil.getCultivationData(caster);
        if (dataOpt.isPresent()) {
            CultivationData data = dataOpt.get();
            long soulGain = (long) (target.getMaxHealth() * 10 * (1.0 + spellLevel * 0.2));
            data.addSoulPower(soulGain);
            caster.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                    "spell.renegadeimmortal.finger_of_death.soul_absorbed", soulGain).withStyle(net.minecraft.ChatFormatting.DARK_PURPLE));
        }
    }
}