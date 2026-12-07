package com.renegadeimmortal.util;

import com.renegadeimmortal.RenegadeImmortal;
import com.renegadeimmortal.cultivation.CultivationData;
import com.renegadeimmortal.cultivation.CultivationSystem;
import com.renegadeimmortal.cultivation.Realm;
import com.renegadeimmortal.cultivation.Stage;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = RenegadeImmortal.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CultivationUtil {
    public static final Capability<ICultivationData> CULTIVATION_CAPABILITY =
            CapabilityManager.get(new CapabilityToken<>() {});

    @SubscribeEvent
    public static void onAttachCapabilitiesPlayer(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player player) {
            event.addCapability(
                    new net.minecraft.resources.ResourceLocation(RenegadeImmortal.MODID, "cultivation"),
                    new CultivationProvider(player)
            );
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.isWasDeath()) {
            event.getOriginal().getCapability(CULTIVATION_CAPABILITY).ifPresent(oldCap -> {
                event.getEntity().getCapability(CULTIVATION_CAPABILITY).ifPresent(newCap -> {
                    newCap.deserializeNBT(oldCap.serializeNBT());
                });
            });
        }
    }

    public static Optional<CultivationData> getCultivationData(Player player) {
        return player.getCapability(CULTIVATION_CAPABILITY)
                .resolve()
                .map(ICultivationData::getData);
    }

    public static CultivationData getOrCreateCultivationData(Player player) {
        return getCultivationData(player).orElseGet(() -> {
            if (player.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                return CultivationSystem.getInstance().getCultivationData(player);
            }
            return new CultivationData(player);
        });
    }

    public static void registerSyncedData() {
    }

    public static double getDamageMultiplier(Player player) {
        return getCultivationData(player).map(data -> 1.0 + data.getRealm().tier * 0.25 + data.getStage().number * 0.05).orElse(1.0);
    }

    public static double getSpeedMultiplier(Player player) {
        return getCultivationData(player).map(data -> 1.0 + data.getRealm().tier * 0.1 + data.getStage().number * 0.02).orElse(1.0);
    }

    public static double getHealthMultiplier(Player player) {
        return getCultivationData(player).map(data -> 1.0 + data.getRealm().tier * 0.5 + data.getStage().number * 0.1).orElse(1.0);
    }

    public static double getManaRegenMultiplier(Player player) {
        return getCultivationData(player).map(data -> 1.0 + data.getComprehension() * 0.005 + data.getRealm().tier * 0.2).orElse(1.0);
    }

    public static int getMaxQi(Player player) {
        return getCultivationData(player).map(CultivationData::getMaxQi).map(Long::intValue).orElse(100);
    }

    public static int getCurrentQi(Player player) {
        return getCultivationData(player).map(CultivationData::getCurrentQi).map(Long::intValue).orElse(0);
    }

    public static boolean canCastSpell(Player player, long qiCost) {
        return getCurrentQi(player) >= qiCost;
    }

    public static boolean consumeQi(Player player, long amount) {
        return getCultivationData(player).map(data -> data.consumeQi(amount)).orElse(false);
    }

    public static void addQi(Player player, long amount) {
        getCultivationData(player).ifPresent(data -> data.addQi(amount));
    }

    public static void addComprehension(Player player, int amount) {
        getCultivationData(player).ifPresent(data -> data.addComprehension(amount));
    }

    public static void addKarma(Player player, int amount) {
        getCultivationData(player).ifPresent(data -> data.addKarma(amount));
    }

    public static void attemptBreakthrough(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            getCultivationData(serverPlayer).ifPresent(data -> {
                var result = data.attemptBreakthrough();
                if (result == CultivationData.BreakthroughResult.SUCCESS) {
                    serverPlayer.sendSystemMessage(
                            net.minecraft.network.chat.Component.translatable("cultivation.renegadeimmortal.breakthrough.success")
                                    .withStyle(net.minecraft.ChatFormatting.GOLD)
                    );
                } else if (result == CultivationData.BreakthroughResult.FAILED) {
                    serverPlayer.sendSystemMessage(
                            net.minecraft.network.chat.Component.translatable("cultivation.renegadeimmortal.breakthrough.failed")
                                    .withStyle(net.minecraft.ChatFormatting.DARK_RED)
                    );
                }
            });
        }
    }

    public static boolean isCultivator(Player player) {
        return getCultivationData(player).map(data -> data.getRealm().isCultivator()).orElse(false);
    }

    public static Realm getRealm(Player player) {
        return getCultivationData(player).map(CultivationData::getRealm).orElse(Realm.MORTAL);
    }

    public static Stage getStage(Player player) {
        return getCultivationData(player).map(CultivationData::getStage).orElse(Stage.STAGE_1);
    }

    public interface ICultivationData extends net.minecraftforge.common.util.INBTSerializable<net.minecraft.nbt.CompoundTag> {
        com.renegadeimmortal.cultivation.CultivationData getData();
        void setData(com.renegadeimmortal.cultivation.CultivationData data);
    }

    public static class CultivationProvider implements net.minecraftforge.common.capabilities.ICapabilityProvider, ICultivationData {
        private final CultivationData data;
        private final LazyOptional<ICultivationData> optional = LazyOptional.of(() -> this);

        public CultivationProvider(Player player) {
            this.data = CultivationSystem.getInstance().getCultivationData(player);
        }

        @Nonnull
        @Override
        public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
            return CULTIVATION_CAPABILITY.orEmpty(cap, optional);
        }

        @Override
        public CultivationData getData() {
            return data;
        }

        @Override
        public void setData(com.renegadeimmortal.cultivation.CultivationData data) {
        }

        @Override
        public net.minecraft.nbt.CompoundTag serializeNBT() {
            return data.serializeNBT();
        }

        @Override
        public void deserializeNBT(net.minecraft.nbt.CompoundTag nbt) {
            data.deserializeNBT(nbt);
        }
    }
}