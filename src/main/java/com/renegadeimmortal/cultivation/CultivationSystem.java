package com.renegadeimmortal.cultivation;

import com.renegadeimmortal.Config;
import com.renegadeimmortal.RenegadeImmortal;
import com.renegadeimmortal.network.PacketHandler;
import com.renegadeimmortal.network.packets.SyncCultivationDataPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class CultivationSystem {
    private static final String DATA_NAME = "renegadeimmortal_cultivation";
    private static CultivationSystem INSTANCE;
    private final Map<UUID, CultivationData> playerData = new HashMap<>();
    private ServerLevel serverLevel;

    private CultivationSystem() {}

    public static void init() {
        INSTANCE = new CultivationSystem();
    }

    public static CultivationSystem getInstance() {
        if (INSTANCE == null) {
            init();
        }
        return INSTANCE;
    }

    public void setServerLevel(ServerLevel level) {
        this.serverLevel = level;
        loadData(level);
    }

    public CultivationData getCultivationData(Player player) {
        return playerData.computeIfAbsent(player.getUUID(), uuid -> new CultivationData(player));
    }

    public Optional<CultivationData> getCultivationData(UUID uuid) {
        return Optional.ofNullable(playerData.get(uuid));
    }

    public void onPlayerJoin(ServerPlayer player) {
        CultivationData data = getCultivationData(player);
        PacketHandler.sendToPlayer(player, new SyncCultivationDataPacket(data));
    }

    public void onPlayerRespawn(ServerPlayer player) {
        CultivationData data = getCultivationData(player);
        if (data.getRealm().tier >= 4 && data.getFailedBreakthroughs() > 0) {
            data.setTechniqueLevel("resurrection", data.getTechniqueLevel("resurrection") + 1);
        }
        PacketHandler.sendToPlayer(player, new SyncCultivationDataPacket(data));
    }

    public void onPlayerDeath(ServerPlayer player) {
        CultivationData data = getCultivationData(player);
        if (data.getRealm() == Realm.ASCENSION && Config.COMMON.enablePermadeathOnFailedAscension.get()) {
            player.getServer().getPlayerList().getPlayers().forEach(p ->
                p.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        player.getName().getString() + " has fallen during ascension...").withStyle(net.minecraft.ChatFormatting.DARK_RED))
            );
        }
    }

    public void serverTick(ServerLevel level) {
        for (ServerPlayer player : level.players()) {
            CultivationData data = getCultivationData(player);

            if (!data.isInMeditation()) {
                double rate = Config.COMMON.qiRegenRatePerTick.get() * data.getStage().getStatMultiplier() * data.getRealm().tier;
                data.addQi((long) rate);
            } else {
                data.tickMeditation();
            }

            if (data.getHeartDemonLevel() > 0 && player.level().getGameTime() % 6000 == 0) {
                data.setHeartDemonLevel(data.getHeartDemonLevel() - 1);
            }

            if (player.level().getGameTime() % 200 == 0) {
                data.syncToClient();
            }
        }

        if (level.getGameTime() % 6000 == 0) {
            saveData(level);
        }
    }

    public void saveData(ServerLevel level) {
        DimensionDataStorage storage = level.getDataStorage();
        CultivationSavedData savedData = storage.computeIfAbsent(CultivationSavedData::load, CultivationSavedData::new, DATA_NAME);

        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();

        for (Map.Entry<UUID, CultivationData> entry : playerData.entrySet()) {
            CompoundTag playerTag = entry.getValue().serializeNBT();
            playerTag.putUUID("uuid", entry.getKey());
            list.add(playerTag);
        }

        tag.put("players", list);
        savedData.setData(tag);
        savedData.setDirty();
    }

    private void loadData(ServerLevel level) {
        DimensionDataStorage storage = level.getDataStorage();
        CultivationSavedData savedData = storage.computeIfAbsent(CultivationSavedData::load, CultivationSavedData::new, DATA_NAME);

        if (savedData.getData() != null) {
            CompoundTag tag = savedData.getData();
            if (tag.contains("players")) {
                ListTag list = tag.getList("players", 10);
                for (int i = 0; i < list.size(); i++) {
                    CompoundTag playerTag = list.getCompound(i);
                    UUID uuid = playerTag.getUUID("uuid");
                    CultivationData data = new CultivationData(null);
                    data.deserializeNBT(playerTag);
                    playerData.put(uuid, data);
                }
            }
        }
    }

    public static class CultivationSavedData extends SavedData {
        private CompoundTag data;

        public CultivationSavedData() {}

        public CultivationSavedData(CompoundTag tag) {
            this.data = tag;
        }

        public static CultivationSavedData load(CompoundTag tag) {
            return new CultivationSavedData(tag);
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            if (data != null) {
                tag.merge(data);
            }
            return tag;
        }

        public CompoundTag getData() { return data; }
        public void setData(CompoundTag data) { this.data = data; }
    }

    public Map<UUID, CultivationData> getAllPlayerData() {
        return new HashMap<>(playerData);
    }

    public void forceSync(ServerPlayer player) {
        CultivationData data = getCultivationData(player);
        PacketHandler.sendToPlayer(player, new SyncCultivationDataPacket(data));
    }
}