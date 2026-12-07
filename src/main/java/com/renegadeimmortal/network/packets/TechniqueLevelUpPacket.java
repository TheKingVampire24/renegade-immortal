package com.renegadeimmortal.network.packets;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class TechniqueLevelUpPacket {
    private final String techniqueId;
    private final int newLevel;

    public TechniqueLevelUpPacket(String techniqueId, int newLevel) {
        this.techniqueId = techniqueId;
        this.newLevel = newLevel;
    }

    public static void encode(TechniqueLevelUpPacket packet, FriendlyByteBuf buf) {
        buf.writeUtf(packet.techniqueId);
        buf.writeInt(packet.newLevel);
    }

    public static TechniqueLevelUpPacket decode(FriendlyByteBuf buf) {
        return new TechniqueLevelUpPacket(buf.readUtf(), buf.readInt());
    }

    public static void handle(TechniqueLevelUpPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
        });
        context.setPacketHandled(true);
    }

    public String getTechniqueId() { return techniqueId; }
    public int getNewLevel() { return newLevel; }
}