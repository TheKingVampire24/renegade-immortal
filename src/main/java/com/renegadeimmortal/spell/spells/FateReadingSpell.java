package com.renegadeimmortal.spell.spells;

import com.renegadeimmortal.cultivation.CultivationData;
import com.renegadeimmortal.spell.Spell;
import com.renegadeimmortal.spell.SpellCategory;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class FateReadingSpell extends Spell {
    public FateReadingSpell() {
        super(new Builder("fate_reading", "Fate Reading", "Fate Reading", SpellCategory.DIVINATION)
                .minRealmTier(4)
                .baseQiCost(1000)
                .baseCooldownTicks(400)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("fate_reading_cast")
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
                serverLevel.sendParticles(ParticleTypes.ENCHANTED_HIT, point.x, point.y, point.z, 5, 0.1, 0.1, 0.1, 0.05);
                serverLevel.sendParticles(ParticleTypes.GLOW, point.x, point.y, point.z, 3, 0.05, 0.05, 0.05, 0.02);
            }

            serverLevel.playSound(null, targetPos.x, targetPos.y, targetPos.z, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 2.0f, 1.0f);

            if (target instanceof ServerPlayer targetPlayer) {
                var data = com.renegadeimmortal.util.CultivationUtil.getCultivationData(targetPlayer).orElse(null);
                if (data != null) {
                    String info = String.format("Fate: %s | Qi: %d | Karma: %d | Heart Demons: %d",
                            data.getRealm().englishName + " " + data.getStage().englishSuffix,
                            data.getCurrentQi(),
                            data.getKarma(),
                            data.getHeartDemonLevel());
                    player.sendSystemMessage(Component.literal("§6Fate Reading: §r" + info));
                }
            }

            serverLevel.sendParticles(ParticleTypes.GLOW, target.getX(), target.getY(), target.getZ(), 50, 1, 1, 1, 0.1);
            serverLevel.playSound(null, targetPos.x, targetPos.y, targetPos.z, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 2.0f, 1.5f);
        }
    }
}