package com.renegadeimmortal.network.packets;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SpellCastPacket {
    private final String spellId;
    private final int level;
    private final int hand;

    public SpellCastPacket(String spellId, int level, int hand) {
        this.spellId = spellId;
        this.level = level;
        this.hand = hand;
    }

    public static void encode(SpellCastPacket packet, FriendlyByteBuf buf) {
        buf.writeUtf(packet.spellId);
        buf.writeInt(packet.level);
        buf.writeInt(packet.hand);
    }

    public static SpellCastPacket decode(FriendlyByteBuf buf) {
        return new SpellCastPacket(buf.readUtf(), buf.readInt(), buf.readInt());
    }

    public static void handle(SpellCastPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            var player = context.getSender();
            if (player != null) {
                var spellOpt = com.renegadeimmortal.spell.SpellRegistry.getSpell(packet.spellId);
                if (spellOpt.isPresent()) {
                    var spell = spellOpt.get();
                    net.minecraft.world.InteractionHand hand = packet.hand == 0 ? net.minecraft.world.InteractionHand.MAIN_HAND : net.minecraft.world.InteractionHand.OFF_HAND;
                    spell.cast(player, hand, packet.level);
                }
            }
        });
        context.setPacketHandled(true);
    }

    public String getSpellId() { return spellId; }
    public int getLevel() { return level; }
    public int getHand() { return hand; }
}