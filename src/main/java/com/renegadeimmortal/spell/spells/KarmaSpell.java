package com.renegadeimmortal.spell.spells;

import com.renegadeimmortal.cultivation.CultivationData;
import com.renegadeimmortal.spell.Spell;
import com.renegadeimmortal.spell.SpellCategory;
import com.renegadeimmortal.util.CultivationUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class KarmaSpell extends Spell {
    private static final Map<UUID, Map<UUID, Integer>> KARMA_THREADS = new HashMap<>();

    public KarmaSpell() {
        super(new Builder("karma", "Karma", "Karma", SpellCategory.KARMA)
                .minRealmTier(4)
                .baseQiCost(2000)
                .baseCooldownTicks(1200)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("karma_cast")
                .castTimeSeconds(2.5f)
                .requiresTarget(true));
    }

    @Override
    protected void onCast(Player player, int level) {
    }

    @Override
    protected void onCast(Player player, LivingEntity target, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            performKarma(serverLevel, player, target, level);
        }
    }

    private void performKarma(ServerLevel level, Player caster, LivingEntity target, int spellLevel) {
        Vec3 casterPos = caster.getEyePosition();
        Vec3 targetPos = target.getEyePosition();

        for (double d = 0; d < casterPos.distanceTo(targetPos); d += 0.3) {
            Vec3 point = casterPos.lerp(targetPos, d / casterPos.distanceTo(targetPos));
            level.sendParticles(ParticleTypes.ENCHANTED_HIT, point.x, point.y, point.z, 3, 0.1, 0.1, 0.1, 0.02);
            level.sendParticles(ParticleTypes.GLOW, point.x, point.y, point.z, 2, 0.05, 0.05, 0.05, 0.01);
        }

        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, targetPos.x, targetPos.y, targetPos.z, 30, 0.5, 0.5, 0.5, 0.1);
        level.playSound(null, targetPos.x, targetPos.y, targetPos.z, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.5f, 0.7f);

        UUID casterId = caster.getUUID();
        UUID targetId = target.getUUID();

        int existingKarma = getKarma(casterId, targetId);
        int karmaChange = calculateKarmaChange(caster, target, spellLevel);

        if (existingKarma > 0) {
            int damage = existingKarma * 2 + spellLevel * 5;
            target.hurt(level.damageSources().magic(), damage);
            caster.heal(Math.min(damage / 2, caster.getMaxHealth() - caster.getHealth()));

            caster.sendSystemMessage(Component.translatable("spell.renegadeimmortal.karma.positive", damage).withStyle(net.minecraft.ChatFormatting.GOLD));
        } else if (existingKarma < 0) {
            int damage = Math.abs(existingKarma) * 2 + spellLevel * 5;
            caster.hurt(level.damageSources().magic(), damage);
            target.heal(Math.min(damage / 2, target.getMaxHealth() - target.getHealth()));

            caster.sendSystemMessage(Component.translatable("spell.renegadeimmortal.karma.negative", damage).withStyle(net.minecraft.ChatFormatting.DARK_RED));
        } else {
            setKarma(casterId, targetId, karmaChange);
            caster.sendSystemMessage(Component.translatable("spell.renegadeimmortal.karma.established", karmaChange > 0 ? "positive" : "negative").withStyle(net.minecraft.ChatFormatting.YELLOW));
        }

        int newKarma = getKarma(casterId, targetId);
        spawnKarmaNumber(level, targetPos, newKarma);

        var dataOpt = CultivationUtil.getCultivationData(caster);
        if (dataOpt.isPresent()) {
            dataOpt.get().addKarma(karmaChange);
        }
    }

    private int calculateKarmaChange(Player caster, LivingEntity target, int spellLevel) {
        var dataOpt = CultivationUtil.getCultivationData(caster);
        int baseKarma = dataOpt.map(CultivationData::getKarma).orElse(0);

        int targetKarma = 0;
        if (target instanceof net.minecraft.world.entity.monster.Monster) {
            targetKarma = -10;
        } else if (target instanceof net.minecraft.world.entity.animal.Animal) {
            targetKarma = 5;
        } else if (target instanceof Player) {
            var targetDataOpt = CultivationUtil.getCultivationData((Player) target);
            targetKarma = targetDataOpt.map(CultivationData::getKarma).orElse(0) / 100;
        }

        return (baseKarma + targetKarma + spellLevel * 10) / 20;
    }

    private static int getKarma(UUID caster, UUID target) {
        return KARMA_THREADS.computeIfAbsent(caster, k -> new HashMap<>()).getOrDefault(target, 0);
    }

    private static void setKarma(UUID caster, UUID target, int value) {
        KARMA_THREADS.computeIfAbsent(caster, k -> new HashMap<>()).put(target, value);
    }

    public static void addKarmaThread(UUID caster, UUID target, int amount) {
        int current = getKarma(caster, target);
        setKarma(caster, target, current + amount);
    }

    public static int getKarmaThread(UUID caster, UUID target) {
        return getKarma(caster, target);
    }

    private void spawnKarmaNumber(ServerLevel level, Vec3 pos, int karma) {
        level.sendParticles(ParticleTypes.GLOW, pos.x, pos.y + 1, pos.z, Math.abs(karma) + 5, 0.2, 0.2, 0.2, 0.05);
    }

    public static CompoundTag saveKarmaThreads() {
        CompoundTag tag = new CompoundTag();
        for (Map.Entry<UUID, Map<UUID, Integer>> casterEntry : KARMA_THREADS.entrySet()) {
            CompoundTag targetTag = new CompoundTag();
            for (Map.Entry<UUID, Integer> targetEntry : casterEntry.getValue().entrySet()) {
                targetTag.putInt(targetEntry.getKey().toString(), targetEntry.getValue());
            }
            tag.put(casterEntry.getKey().toString(), targetTag);
        }
        return tag;
    }

    public static void loadKarmaThreads(CompoundTag tag) {
        KARMA_THREADS.clear();
        for (String casterStr : tag.getAllKeys()) {
            UUID casterId = UUID.fromString(casterStr);
            CompoundTag targetTag = tag.getCompound(casterStr);
            Map<UUID, Integer> targets = new HashMap<>();
            for (String targetStr : targetTag.getAllKeys()) {
                targets.put(UUID.fromString(targetStr), targetTag.getInt(targetStr));
            }
            KARMA_THREADS.put(casterId, targets);
        }
    }
}