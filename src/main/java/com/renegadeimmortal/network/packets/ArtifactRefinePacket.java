package com.renegadeimmortal.network.packets;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ArtifactRefinePacket {
    private final int slot;
    private final boolean useScroll;

    public ArtifactRefinePacket(int slot, boolean useScroll) {
        this.slot = slot;
        this.useScroll = useScroll;
    }

    public static void encode(ArtifactRefinePacket packet, FriendlyByteBuf buf) {
        buf.writeInt(packet.slot);
        buf.writeBoolean(packet.useScroll);
    }

    public static ArtifactRefinePacket decode(FriendlyByteBuf buf) {
        return new ArtifactRefinePacket(buf.readInt(), buf.readBoolean());
    }

    public static void handle(ArtifactRefinePacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
        });
        context.setPacketHandled(true);
    }

    public int getSlot() { return slot; }
    public boolean isUseScroll() { return useScroll; }
}