package com.renegadeimmortal.network.packets;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class MeditationPacket {
    private final boolean start;

    public MeditationPacket(boolean start) {
        this.start = start;
    }

    public static void encode(MeditationPacket packet, FriendlyByteBuf buf) {
        buf.writeBoolean(packet.start);
    }

    public static MeditationPacket decode(FriendlyByteBuf buf) {
        return new MeditationPacket(buf.readBoolean());
    }

    public static void handle(MeditationPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            var player = context.getSender();
            if (player != null) {
                var dataOpt = com.renegadeimmortal.util.CultivationUtil.getCultivationData(player);
                dataOpt.ifPresent(data -> data.setMeditation(packet.start));
            }
        });
        context.setPacketHandled(true);
    }

    public boolean isStart() { return start; }
}