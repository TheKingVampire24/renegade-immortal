package com.renegadeimmortal.client;

import com.renegadeimmortal.cultivation.Realm;
import com.renegadeimmortal.cultivation.Stage;
import com.renegadeimmortal.network.packets.SyncCultivationDataPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Map;

@OnlyIn(Dist.CLIENT)
public class ClientCultivationData {
    private static ClientCultivationData INSTANCE;

    private String realmId = "mortal";
    private int stageNumber = 1;
    private long currentQi = 0;
    private long maxQi = 100;
    private long totalQiGained = 0;
    private int comprehension = 0;
    private int heartDemonLevel = 0;
    private int tribulationCount = 0;
    private int karma = 0;
    private int fateThreads = 0;
    private boolean hasNascentSoul = false;
    private boolean hasSpiritBody = false;
    private long soulPower = 0;
    private int daoComprehension = 0;
    private Map<String, Integer> techniqueLevels = Map.of();
    private Map<String, Long> techniqueExperience = Map.of();

    private ClientCultivationData() {}

    public static ClientCultivationData getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new ClientCultivationData();
        }
        return INSTANCE;
    }

    public void updateFromPacket(SyncCultivationDataPacket packet) {
        this.realmId = packet.getRealmId();
        this.stageNumber = packet.getStageNumber();
        this.currentQi = packet.getCurrentQi();
        this.maxQi = packet.getMaxQi();
        this.totalQiGained = packet.getTotalQiGained();
        this.comprehension = packet.getComprehension();
        this.heartDemonLevel = packet.getHeartDemonLevel();
        this.tribulationCount = packet.getTribulationCount();
        this.karma = packet.getKarma();
        this.fateThreads = packet.getFateThreads();
        this.hasNascentSoul = packet.hasNascentSoul();
        this.hasSpiritBody = packet.hasSpiritBody();
        this.soulPower = packet.getSoulPower();
        this.daoComprehension = packet.getDaoComprehension();
        this.techniqueLevels = packet.getTechniqueLevels();
        this.techniqueExperience = packet.getTechniqueExperience();
    }

    public Realm getRealm() {
        return Realm.fromId(realmId);
    }

    public Stage getStage() {
        return Stage.fromNumber(stageNumber);
    }

    public long getCurrentQi() { return currentQi; }
    public long getMaxQi() { return maxQi; }
    public double getQiPercent() { return maxQi > 0 ? (double) currentQi / maxQi : 0; }
    public long getTotalQiGained() { return totalQiGained; }
    public int getComprehension() { return comprehension; }
    public int getHeartDemonLevel() { return heartDemonLevel; }
    public int getTribulationCount() { return tribulationCount; }
    public int getKarma() { return karma; }
    public int getFateThreads() { return fateThreads; }
    public boolean hasNascentSoul() { return hasNascentSoul; }
    public boolean hasSpiritBody() { return hasSpiritBody; }
    public long getSoulPower() { return soulPower; }
    public int getDaoComprehension() { return daoComprehension; }
    public Map<String, Integer> getTechniqueLevels() { return techniqueLevels; }
    public Map<String, Long> getTechniqueExperience() { return techniqueExperience; }

    public int getTechniqueLevel(String techniqueId) {
        return techniqueLevels.getOrDefault(techniqueId, 0);
    }

    public long getTechniqueExperience(String techniqueId) {
        return techniqueExperience.getOrDefault(techniqueId, 0L);
    }

    public String getCultivationTitle() {
        Realm realm = getRealm();
        Stage stage = getStage();
        if (realm == Realm.MORTAL) return "Mortal";
        return realm.chineseName + " " + stage.chineseSuffix;
    }

    public Component getDisplayComponent() {
        return Component.literal(getCultivationTitle()).withStyle(getRealm().color);
    }

    public void reset() {
        this.realmId = "mortal";
        this.stageNumber = 1;
        this.currentQi = 0;
        this.maxQi = 100;
        this.totalQiGained = 0;
        this.comprehension = 0;
        this.heartDemonLevel = 0;
        this.tribulationCount = 0;
        this.karma = 0;
        this.fateThreads = 0;
        this.hasNascentSoul = false;
        this.hasSpiritBody = false;
        this.soulPower = 0;
        this.daoComprehension = 0;
        this.techniqueLevels = Map.of();
        this.techniqueExperience = Map.of();
    }
}