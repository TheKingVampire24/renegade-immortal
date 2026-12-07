package com.renegadeimmortal.cultivation;

import com.renegadeimmortal.Config;
import com.renegadeimmortal.RenegadeImmortal;
import com.renegadeimmortal.network.PacketHandler;
import com.renegadeimmortal.network.packets.SyncCultivationDataPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.util.INBTSerializable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class CultivationData implements INBTSerializable<CompoundTag> {
    private final Player player;
    private Realm realm = Realm.MORTAL;
    private Stage stage = Stage.STAGE_1;
    private long currentQi = 0;
    private long maxQi = 100;
    private long totalQiGained = 0;
    private int comprehension = 0;
    private int heartDemonLevel = 0;
    private int tribulationCount = 0;
    private long lastTribulationTime = 0;
    private int karma = 0;
    private int fateThreads = 0;
    private boolean inMeditation = false;
    private int meditationTicks = 0;
    private Map<String, Integer> techniqueLevels = new HashMap<>();
    private Map<String, Long> techniqueExperience = new HashMap<>();
    private int breakthroughAttempts = 0;
    private int failedBreakthroughs = 0;
    private boolean hasNascentSoul = false;
    private boolean hasSpiritBody = false;
    private long soulPower = 0;
    private int daoComprehension = 0;

    public CultivationData(Player player) {
        this.player = player;
        recalculateMaxQi();
    }

    public void recalculateMaxQi() {
        if (realm == Realm.MORTAL) {
            maxQi = 100;
            return;
        }
        long base = realm.baseQiRequirement;
        double stageMult = Math.pow(stage.number, 2.2);
        double realmMult = Math.pow(realm.tier, 2.5);
        maxQi = (long) (base * stageMult * realmMult * (1.0 + comprehension * 0.01));
    }

    public boolean addQi(long amount) {
        if (amount <= 0) return false;
        long oldQi = currentQi;
        currentQi = Math.min(currentQi + amount, maxQi);
        totalQiGained += currentQi - oldQi;
        return currentQi > oldQi;
    }

    public boolean consumeQi(long amount) {
        if (currentQi >= amount) {
            currentQi -= amount;
            return true;
        }
        return false;
    }

    public boolean canBreakthrough() {
        if (realm == Realm.ASCENSION) return false;
        if (stage.number < realm.maxStages) return false;
        if (currentQi < getQiForNextStage()) return false;
        if (player.level().getGameTime() - lastTribulationTime < Config.COMMON.tribulationCooldownTicks.get()) return false;
        return true;
    }

    public long getQiForNextStage() {
        if (stage.number >= realm.maxStages) {
            return realm.getNext().getQiRequiredForStage(1);
        }
        return realm.getQiRequiredForStage(stage.number + 1);
    }

    public BreakthroughResult attemptBreakthrough() {
        if (!canBreakthrough()) {
            return BreakthroughResult.NOT_READY;
        }

        breakthroughAttempts++;
        lastTribulationTime = player.level().getGameTime();

        double baseChance = Config.COMMON.breakthroughBaseChance.get() / 100.0;
        double comprehensionBonus = Math.min(comprehension * 0.005, 0.3);
        double stagePenalty = stage.getBreakthroughDifficulty() * 0.02;
        double karmaModifier = karma > 0 ? Math.min(karma * 0.001, 0.1) : Math.max(karma * 0.001, -0.2);
        double heartDemonPenalty = heartDemonLevel * 0.05;

        double finalChance = baseChance + comprehensionBonus - stagePenalty + karmaModifier - heartDemonPenalty;
        finalChance = Math.max(0.01, Math.min(0.95, finalChance));

        boolean success = player.getRandom().nextDouble() < finalChance;

        if (success) {
            performBreakthrough();
            return BreakthroughResult.SUCCESS;
        } else {
            failedBreakthroughs++;
            handleFailedBreakthrough();
            return BreakthroughResult.FAILED;
        }
    }

    private void performBreakthrough() {
        if (stage.number < realm.maxStages) {
            stage = stage.getNext();
        } else {
            Realm oldRealm = realm;
            realm = realm.getNext();
            stage = Stage.STAGE_1;

            if (realm == Realm.NASCENT_SOUL) {
                hasNascentSoul = true;
            }
            if (realm == Realm.SPIRIT_SEVERING) {
                hasSpiritBody = true;
            }
            if (realm == Realm.ASCENSION) {
                triggerAscension();
            }

            tribulationCount++;
            onRealmBreakthrough(oldRealm);
        }

        comprehension += 50 + realm.tier * 10;
        currentQi = 0;
        recalculateMaxQi();
        syncToClient();
    }

    private void handleFailedBreakthrough() {
        long qiLoss = maxQi / 10;
        currentQi = Math.max(0, currentQi - qiLoss);
        heartDemonLevel = Math.min(heartDemonLevel + 1, 10);

        if (failedBreakthroughs >= 3 && realm.tier >= 3) {
            realm = realm.getPrevious();
            stage = Stage.STAGE_1;
            comprehension = Math.max(0, comprehension - 200);
        }

        recalculateMaxQi();
        syncToClient();
    }

    private void onRealmBreakthrough(Realm oldRealm) {
        if (player instanceof ServerPlayer serverPlayer) {
            PacketHandler.sendToPlayer(serverPlayer, new SyncCultivationDataPacket(this));
        }
    }

    private void triggerAscension() {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(Component.translatable("cultivation.renegadeimmortal.ascension.success").withStyle(net.minecraft.ChatFormatting.GOLD));
        }
    }

    public void addComprehension(int amount) {
        comprehension = Math.max(0, comprehension + amount);
    }

    public void addKarma(int amount) {
        karma += amount;
        karma = (int) (karma * Config.COMMON.karmaGainMultiplier.get());
    }

    public void addFateThreads(int amount) {
        fateThreads += amount;
    }

    public void setMeditation(boolean meditating) {
        inMeditation = meditating;
        if (!meditating) meditationTicks = 0;
    }

    public void tickMeditation() {
        if (inMeditation) {
            meditationTicks++;
            if (meditationTicks % 20 == 0) {
                double rate = Config.COMMON.baseQiGainRate.get() * stage.getStatMultiplier() * realm.tier;
                rate *= (1.0 + comprehension * 0.001);
                addQi((long) rate);
            }
        }
    }

    public void setTechniqueLevel(String techniqueId, int level) {
        techniqueLevels.put(techniqueId, Math.max(0, level));
    }

    public int getTechniqueLevel(String techniqueId) {
        return techniqueLevels.getOrDefault(techniqueId, 0);
    }

    public void addTechniqueExperience(String techniqueId, long exp) {
        techniqueExperience.merge(techniqueId, exp, Long::sum);
        checkTechniqueLevelUp(techniqueId);
    }

    private void checkTechniqueLevelUp(String techniqueId) {
        long exp = techniqueExperience.getOrDefault(techniqueId, 0L);
        int currentLevel = techniqueLevels.getOrDefault(techniqueId, 0);
        long required = getTechniqueExpRequired(currentLevel + 1);
        if (exp >= required) {
            setTechniqueLevel(techniqueId, currentLevel + 1);
            if (player instanceof ServerPlayer sp) {
                sp.sendSystemMessage(Component.translatable("cultivation.renegadeimmortal.technique.levelup", techniqueId, currentLevel + 1));
            }
        }
    }

    private long getTechniqueExpRequired(int level) {
        return (long) (100 * Math.pow(level, 2.5));
    }

    public void syncToClient() {
        if (player instanceof ServerPlayer serverPlayer) {
            PacketHandler.sendToPlayer(serverPlayer, new SyncCultivationDataPacket(this));
        }
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putString("realm", realm.id);
        tag.putInt("stage", stage.number);
        tag.putLong("currentQi", currentQi);
        tag.putLong("maxQi", maxQi);
        tag.putLong("totalQiGained", totalQiGained);
        tag.putInt("comprehension", comprehension);
        tag.putInt("heartDemonLevel", heartDemonLevel);
        tag.putInt("tribulationCount", tribulationCount);
        tag.putLong("lastTribulationTime", lastTribulationTime);
        tag.putInt("karma", karma);
        tag.putInt("fateThreads", fateThreads);
        tag.putBoolean("hasNascentSoul", hasNascentSoul);
        tag.putBoolean("hasSpiritBody", hasSpiritBody);
        tag.putLong("soulPower", soulPower);
        tag.putInt("daoComprehension", daoComprehension);
        tag.putInt("breakthroughAttempts", breakthroughAttempts);
        tag.putInt("failedBreakthroughs", failedBreakthroughs);

        CompoundTag techLevels = new CompoundTag();
        techniqueLevels.forEach(techLevels::putInt);
        tag.put("techniqueLevels", techLevels);

        CompoundTag techExp = new CompoundTag();
        techniqueExperience.forEach(techExp::putLong);
        tag.put("techniqueExperience", techExp);

        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        realm = Realm.fromId(tag.getString("realm"));
        stage = Stage.fromNumber(tag.getInt("stage"));
        currentQi = tag.getLong("currentQi");
        maxQi = tag.getLong("maxQi");
        totalQiGained = tag.getLong("totalQiGained");
        comprehension = tag.getInt("comprehension");
        heartDemonLevel = tag.getInt("heartDemonLevel");
        tribulationCount = tag.getInt("tribulationCount");
        lastTribulationTime = tag.getLong("lastTribulationTime");
        karma = tag.getInt("karma");
        fateThreads = tag.getInt("fateThreads");
        hasNascentSoul = tag.getBoolean("hasNascentSoul");
        hasSpiritBody = tag.getBoolean("hasSpiritBody");
        soulPower = tag.getLong("soulPower");
        daoComprehension = tag.getInt("daoComprehension");
        breakthroughAttempts = tag.getInt("breakthroughAttempts");
        failedBreakthroughs = tag.getInt("failedBreakthroughs");

        techniqueLevels.clear();
        if (tag.contains("techniqueLevels")) {
            CompoundTag techLevels = tag.getCompound("techniqueLevels");
            techLevels.getAllKeys().forEach(key -> techniqueLevels.put(key, techLevels.getInt(key)));
        }

        techniqueExperience.clear();
        if (tag.contains("techniqueExperience")) {
            CompoundTag techExp = tag.getCompound("techniqueExperience");
            techExp.getAllKeys().forEach(key -> techniqueExperience.put(key, techExp.getLong(key)));
        }

        recalculateMaxQi();
    }

    // Getters
    public Realm getRealm() { return realm; }
    public Stage getStage() { return stage; }
    public long getCurrentQi() { return currentQi; }
    public long getMaxQi() { return maxQi; }
    public double getQiPercent() { return maxQi > 0 ? (double) currentQi / maxQi : 0; }
    public long getTotalQiGained() { return totalQiGained; }
    public int getComprehension() { return comprehension; }
    public int getHeartDemonLevel() { return heartDemonLevel; }
    public void setHeartDemonLevel(int level) { this.heartDemonLevel = Math.max(0, Math.min(10, level)); }
    public int getFailedBreakthroughs() { return failedBreakthroughs; }
    public int getTribulationCount() { return tribulationCount; }
    public int getKarma() { return karma; }
    public int getFateThreads() { return fateThreads; }
    public boolean isInMeditation() { return inMeditation; }
    public int getMeditationTicks() { return meditationTicks; }
    public boolean hasNascentSoul() { return hasNascentSoul; }
    public boolean hasSpiritBody() { return hasSpiritBody; }
    public long getSoulPower() { return soulPower; }
    public void addSoulPower(long amount) { this.soulPower = Math.max(0, this.soulPower + amount); }
    public int getDaoComprehension() { return daoComprehension; }
    public Map<String, Integer> getTechniqueLevels() { return techniqueLevels; }
    public Map<String, Long> getTechniqueExperience() { return techniqueExperience; }

    public String getCultivationTitle() {
        if (realm == Realm.MORTAL) return "Mortal";
        return realm.chineseName + " " + stage.chineseSuffix;
    }

    public Component getDisplayComponent() {
        return Component.literal(getCultivationTitle()).withStyle(realm.color);
    }

    public enum BreakthroughResult {
        SUCCESS, FAILED, NOT_READY
    }
}