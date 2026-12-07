package com.renegadeimmortal.network;

import com.renegadeimmortal.RenegadeImmortal;
import com.renegadeimmortal.network.packets.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class PacketHandler {
    private static final String PROTOCOL_VERSION = "1";
    public static SimpleChannel CHANNEL;

    public static void register() {
        CHANNEL = NetworkRegistry.newSimpleChannel(
                new ResourceLocation(RenegadeImmortal.MODID, "main"),
                () -> PROTOCOL_VERSION,
                PROTOCOL_VERSION::equals,
                PROTOCOL_VERSION::equals
        );

        int index = 0;
        // Client -> Server
        CHANNEL.registerMessage(index++, MeditationPacket.class, MeditationPacket::encode, MeditationPacket::decode, MeditationPacket::handle);
        CHANNEL.registerMessage(index++, BreakthroughPacket.class, BreakthroughPacket::encode, BreakthroughPacket::decode, BreakthroughPacket::handle);
        CHANNEL.registerMessage(index++, SpellCastPacket.class, SpellCastPacket::encode, SpellCastPacket::decode, SpellCastPacket::handle);
        CHANNEL.registerMessage(index++, TechniqueLevelUpPacket.class, TechniqueLevelUpPacket::encode, TechniqueLevelUpPacket::decode, TechniqueLevelUpPacket::handle);
        CHANNEL.registerMessage(index++, FormationPlacePacket.class, FormationPlacePacket::encode, FormationPlacePacket::decode, FormationPlacePacket::handle);
        CHANNEL.registerMessage(index++, ArtifactRefinePacket.class, ArtifactRefinePacket::encode, ArtifactRefinePacket::decode, ArtifactRefinePacket::handle);

        // Server -> Client
        CHANNEL.registerMessage(index++, SyncCultivationDataPacket.class, SyncCultivationDataPacket::encode, SyncCultivationDataPacket::decode, SyncCultivationDataPacket::handle);
        CHANNEL.registerMessage(index++, CultivationEffectPacket.class, CultivationEffectPacket::encode, CultivationEffectPacket::decode, CultivationEffectPacket::handle);
    }

    public static <MSG> void sendToServer(MSG message) {
        CHANNEL.sendToServer(message);
    }

    public static <MSG> void sendToPlayer(net.minecraft.server.level.ServerPlayer player, MSG message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static <MSG> void sendToAll(MSG message) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), message);
    }

    public static <MSG> void sendToDimension(net.minecraft.server.level.ServerLevel level, MSG message) {
        CHANNEL.send(PacketDistributor.DIMENSION.with(() -> level.dimension()), message);
    }

    public static <MSG> void sendToTracking(net.minecraft.world.entity.Entity entity, MSG message) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity), message);
    }

    public static <MSG> void sendToTrackingChunk(net.minecraft.world.level.chunk.LevelChunk chunk, MSG message) {
        CHANNEL.send(PacketDistributor.TRACKING_CHUNK.with(() -> chunk), message);
    }
}