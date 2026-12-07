package com.renegadeimmortal.network.packets;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class BreakthroughPacket {
    public BreakthroughPacket() {}

    public static void encode(BreakthroughPacket packet, FriendlyByteBuf buf) {}

    public static BreakthroughPacket decode(FriendlyByteBuf buf) {
        return new BreakthroughPacket();
    }

    public static void handle(BreakthroughPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            var player = context.getSender();
            if (player != null) {
                com.renegadeimmortal.util.CultivationUtil.attemptBreakthrough(player);
            }
        });
        context.setPacketHandled(true);
    }
}