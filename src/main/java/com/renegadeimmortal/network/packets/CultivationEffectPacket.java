package com.renegadeimmortal.network.packets;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class CultivationEffectPacket {
    private final int effectType;
    private final double x, y, z;
    private final int realmTier;
    private final int stageNumber;

    public CultivationEffectPacket(int effectType, double x, double y, double z, int realmTier, int stageNumber) {
        this.effectType = effectType;
        this.x = x;
        this.y = y;
        this.z = z;
        this.realmTier = realmTier;
        this.stageNumber = stageNumber;
    }

    public static void encode(CultivationEffectPacket packet, FriendlyByteBuf buf) {
        buf.writeInt(packet.effectType);
        buf.writeDouble(packet.x);
        buf.writeDouble(packet.y);
        buf.writeDouble(packet.z);
        buf.writeInt(packet.realmTier);
        buf.writeInt(packet.stageNumber);
    }

    public static CultivationEffectPacket decode(FriendlyByteBuf buf) {
        return new CultivationEffectPacket(
                buf.readInt(), buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readInt(), buf.readInt()
        );
    }

    public static void handle(CultivationEffectPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            Level level = net.minecraft.client.Minecraft.getInstance().level;
            if (level == null) return;

            Vec3 pos = new Vec3(packet.x, packet.y, packet.z);

            switch (packet.effectType) {
                case 0 -> playBreakthroughEffect(level, pos, packet.realmTier, packet.stageNumber);
                case 1 -> playTribulationEffect(level, pos, packet.realmTier);
                case 2 -> playEnlightenmentEffect(level, pos);
                case 3 -> playMeditationStartEffect(level, pos);
                case 4 -> playMeditationEndEffect(level, pos);
            }
        });
        context.setPacketHandled(true);
    }

    private static void playBreakthroughEffect(Level level, Vec3 pos, int realmTier, int stageNumber) {
        for (int i = 0; i < 50; i++) {
            double angle = (i / 50.0) * Math.PI * 2;
            double r = 2 + level.random.nextDouble() * 3;
            double y = level.random.nextDouble() * 3;

            if (realmTier >= 4) {
                level.addParticle(ParticleTypes.ENCHANTED_HIT, pos.x + Math.cos(angle) * r, pos.y + y, pos.z + Math.sin(angle) * r, 0, 0.2, 0);
            }
            level.addParticle(ParticleTypes.END_ROD, pos.x + Math.cos(angle) * r, pos.y + y, pos.z + Math.sin(angle) * r, 0, 0.1, 0);
            level.addParticle(ParticleTypes.REVERSE_PORTAL, pos.x, pos.y + 1, pos.z, 0, 0.05, 0);
        }

        level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 2.0f, 1.0f, false);
        level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.5f, 1.2f, false);
    }

    private static void playTribulationEffect(Level level, Vec3 pos, int realmTier) {
        for (int i = 0; i < 100; i++) {
            double r = 10 + level.random.nextDouble() * 20;
            double angle = level.random.nextDouble() * Math.PI * 2;
            double y = 20 + level.random.nextDouble() * 30;

            level.addParticle(ParticleTypes.SMOKE, pos.x + Math.cos(angle) * r, pos.y + y, pos.z + Math.sin(angle) * r, 0, -0.05, 0);
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.x + Math.cos(angle) * r, pos.y + y, pos.z + Math.sin(angle) * r, 0, 0, 0);
        }

        level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 3.0f, 0.5f, false);
        level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2.0f, 0.3f, false);
    }

    private static void playEnlightenmentEffect(Level level, Vec3 pos) {
        for (int i = 0; i < 30; i++) {
            level.addParticle(ParticleTypes.GLOW, pos.x, pos.y + i * 0.1, pos.z, 0, 0.1, 0);
            level.addParticle(ParticleTypes.ENCHANT, pos.x, pos.y + i * 0.1, pos.z, 0, 0.05, 0);
        }
        level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1.0f, 1.5f, false);
    }

    private static void playMeditationStartEffect(Level level, Vec3 pos) {
        for (int i = 0; i < 20; i++) {
            level.addParticle(ParticleTypes.ENCHANT, pos.x, pos.y + 1, pos.z, 0, 0.05, 0);
        }
    }

    private static void playMeditationEndEffect(Level level, Vec3 pos) {
        for (int i = 0; i < 15; i++) {
            level.addParticle(ParticleTypes.REVERSE_PORTAL, pos.x, pos.y + 1, pos.z, 0, 0.1, 0);
        }
    }

    public int getEffectType() { return effectType; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
    public int getRealmTier() { return realmTier; }
    public int getStageNumber() { return stageNumber; }
}