package com.renegadeimmortal.network.packets;

import com.renegadeimmortal.cultivation.CultivationData;
import com.renegadeimmortal.cultivation.Realm;
import com.renegadeimmortal.cultivation.Stage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

import java.util.Map;
import java.util.function.Supplier;

public class SyncCultivationDataPacket {
    private final String realmId;
    private final int stageNumber;
    private final long currentQi;
    private final long maxQi;
    private final long totalQiGained;
    private final int comprehension;
    private final int heartDemonLevel;
    private final int tribulationCount;
    private final int karma;
    private final int fateThreads;
    private final boolean hasNascentSoul;
    private final boolean hasSpiritBody;
    private final long soulPower;
    private final int daoComprehension;
    private final Map<String, Integer> techniqueLevels;
    private final Map<String, Long> techniqueExperience;

    public SyncCultivationDataPacket(CultivationData data) {
        this(
                data.getRealm().id,
                data.getStage().number,
                data.getCurrentQi(),
                data.getMaxQi(),
                data.getTotalQiGained(),
                data.getComprehension(),
                data.getHeartDemonLevel(),
                data.getTribulationCount(),
                data.getKarma(),
                data.getFateThreads(),
                data.hasNascentSoul(),
                data.hasSpiritBody(),
                data.getSoulPower(),
                data.getDaoComprehension(),
                data.getTechniqueLevels(),
                data.getTechniqueExperience()
        );
    }

    public SyncCultivationDataPacket(
            String realmId, int stageNumber, long currentQi, long maxQi, long totalQiGained,
            int comprehension, int heartDemonLevel, int tribulationCount, int karma, int fateThreads,
            boolean hasNascentSoul, boolean hasSpiritBody, long soulPower, int daoComprehension,
            Map<String, Integer> techniqueLevels, Map<String, Long> techniqueExperience) {
        this.realmId = realmId;
        this.stageNumber = stageNumber;
        this.currentQi = currentQi;
        this.maxQi = maxQi;
        this.totalQiGained = totalQiGained;
        this.comprehension = comprehension;
        this.heartDemonLevel = heartDemonLevel;
        this.tribulationCount = tribulationCount;
        this.karma = karma;
        this.fateThreads = fateThreads;
        this.hasNascentSoul = hasNascentSoul;
        this.hasSpiritBody = hasSpiritBody;
        this.soulPower = soulPower;
        this.daoComprehension = daoComprehension;
        this.techniqueLevels = techniqueLevels;
        this.techniqueExperience = techniqueExperience;
    }

    public static void encode(SyncCultivationDataPacket packet, FriendlyByteBuf buf) {
        buf.writeUtf(packet.realmId);
        buf.writeInt(packet.stageNumber);
        buf.writeLong(packet.currentQi);
        buf.writeLong(packet.maxQi);
        buf.writeLong(packet.totalQiGained);
        buf.writeInt(packet.comprehension);
        buf.writeInt(packet.heartDemonLevel);
        buf.writeInt(packet.tribulationCount);
        buf.writeInt(packet.karma);
        buf.writeInt(packet.fateThreads);
        buf.writeBoolean(packet.hasNascentSoul);
        buf.writeBoolean(packet.hasSpiritBody);
        buf.writeLong(packet.soulPower);
        buf.writeInt(packet.daoComprehension);

        buf.writeVarInt(packet.techniqueLevels.size());
        for (Map.Entry<String, Integer> entry : packet.techniqueLevels.entrySet()) {
            buf.writeUtf(entry.getKey());
            buf.writeInt(entry.getValue());
        }

        buf.writeVarInt(packet.techniqueExperience.size());
        for (Map.Entry<String, Long> entry : packet.techniqueExperience.entrySet()) {
            buf.writeUtf(entry.getKey());
            buf.writeLong(entry.getValue());
        }
    }

    public static SyncCultivationDataPacket decode(FriendlyByteBuf buf) {
        String realmId = buf.readUtf();
        int stageNumber = buf.readInt();
        long currentQi = buf.readLong();
        long maxQi = buf.readLong();
        long totalQiGained = buf.readLong();
        int comprehension = buf.readInt();
        int heartDemonLevel = buf.readInt();
        int tribulationCount = buf.readInt();
        int karma = buf.readInt();
        int fateThreads = buf.readInt();
        boolean hasNascentSoul = buf.readBoolean();
        boolean hasSpiritBody = buf.readBoolean();
        long soulPower = buf.readLong();
        int daoComprehension = buf.readInt();

        java.util.Map<String, Integer> techniqueLevels = new java.util.HashMap<>();
        int techLevelsSize = buf.readVarInt();
        for (int i = 0; i < techLevelsSize; i++) {
            techniqueLevels.put(buf.readUtf(), buf.readInt());
        }

        java.util.Map<String, Long> techniqueExperience = new java.util.HashMap<>();
        int techExpSize = buf.readVarInt();
        for (int i = 0; i < techExpSize; i++) {
            techniqueExperience.put(buf.readUtf(), buf.readLong());
        }

        return new SyncCultivationDataPacket(
                realmId, stageNumber, currentQi, maxQi, totalQiGained,
                comprehension, heartDemonLevel, tribulationCount, karma, fateThreads,
                hasNascentSoul, hasSpiritBody, soulPower, daoComprehension,
                techniqueLevels, techniqueExperience
        );
    }

    public static void handle(SyncCultivationDataPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            com.renegadeimmortal.client.ClientCultivationData.getInstance().updateFromPacket(packet);
        });
        context.setPacketHandled(true);
    }

    public String getRealmId() { return realmId; }
    public int getStageNumber() { return stageNumber; }
    public long getCurrentQi() { return currentQi; }
    public long getMaxQi() { return maxQi; }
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
}