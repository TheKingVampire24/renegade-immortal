package com.renegadeimmortal.network.packets;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class FormationPlacePacket {
    private final BlockPos pos;
    private final int formationType;

    public FormationPlacePacket(BlockPos pos, int formationType) {
        this.pos = pos;
        this.formationType = formationType;
    }

    public static void encode(FormationPlacePacket packet, FriendlyByteBuf buf) {
        buf.writeBlockPos(packet.pos);
        buf.writeInt(packet.formationType);
    }

    public static FormationPlacePacket decode(FriendlyByteBuf buf) {
        return new FormationPlacePacket(buf.readBlockPos(), buf.readInt());
    }

    public static void handle(FormationPlacePacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
        });
        context.setPacketHandled(true);
    }

    public BlockPos getPos() { return pos; }
    public int getFormationType() { return formationType; }
}