package com.renegadeimmortal;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public class Config {
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final CommonConfig COMMON;
    public static final ClientConfig CLIENT;

    static {
        Pair<CommonConfig, ForgeConfigSpec> commonPair = new ForgeConfigSpec.Builder().configure(CommonConfig::new);
        COMMON = commonPair.getLeft();
        COMMON_SPEC = commonPair.getRight();

        Pair<ClientConfig, ForgeConfigSpec> clientPair = new ForgeConfigSpec.Builder().configure(ClientConfig::new);
        CLIENT = clientPair.getLeft();
    }

    public static class CommonConfig {
        public final ForgeConfigSpec.ConfigValue<Double> baseQiGainRate;
        public final ForgeConfigSpec.ConfigValue<Integer> breakthroughBaseChance;
        public final ForgeConfigSpec.ConfigValue<Boolean> enableTribulationDamage;
        public final ForgeConfigSpec.ConfigValue<Integer> tribulationCooldownTicks;
        public final ForgeConfigSpec.ConfigValue<Double> karmaGainMultiplier;
        public final ForgeConfigSpec.ConfigValue<Boolean> enablePermadeathOnFailedAscension;
        public final ForgeConfigSpec.ConfigValue<Integer> maxQiStorageBase;
        public final ForgeConfigSpec.ConfigValue<Double> qiRegenRatePerTick;

        CommonConfig(ForgeConfigSpec.Builder builder) {
            builder.push("cultivation");
            baseQiGainRate = builder.comment("Base Qi gain rate per tick from meditation")
                    .defineInRange("baseQiGainRate", 0.5, 0.0, 100.0);
            breakthroughBaseChance = builder.comment("Base breakthrough success chance (0-100)")
                    .defineInRange("breakthroughBaseChance", 30, 1, 100);
            enableTribulationDamage = builder.comment("Whether heavenly tribulations deal damage")
                    .define("enableTribulationDamage", true);
            tribulationCooldownTicks = builder.comment("Cooldown between tribulation attempts (ticks)")
                    .defineInRange("tribulationCooldownTicks", 24000, 6000, 600000);
            karmaGainMultiplier = builder.comment("Multiplier for karma gain/loss")
                    .defineInRange("karmaGainMultiplier", 1.0, 0.1, 10.0);
            enablePermadeathOnFailedAscension = builder.comment("Hardcore: failed ascension = permanent death")
                    .define("enablePermadeathOnFailedAscension", false);
            maxQiStorageBase = builder.comment("Base maximum Qi storage at Qi Condensation 1")
                    .defineInRange("maxQiStorageBase", 1000, 100, 1000000);
            qiRegenRatePerTick = builder.comment("Passive Qi regeneration per tick")
                    .defineInRange("qiRegenRatePerTick", 0.1, 0.0, 10.0);
            builder.pop();
        }
    }

    public static class ClientConfig {
        public final ForgeConfigSpec.ConfigValue<Boolean> showQiHud;
        public final ForgeConfigSpec.ConfigValue<Boolean> showCultivationParticles;
        public final ForgeConfigSpec.ConfigValue<Boolean> showSpellTrajectories;
        public final ForgeConfigSpec.ConfigValue<Integer> particleQuality;

        ClientConfig(ForgeConfigSpec.Builder builder) {
            builder.push("client");
            showQiHud = builder.comment("Show Qi bar and cultivation realm on HUD")
                    .define("showQiHud", true);
            showCultivationParticles = builder.comment("Show cultivation aura particles around player")
                    .define("showCultivationParticles", true);
            showSpellTrajectories = builder.comment("Show spell trajectory prediction lines")
                    .define("showSpellTrajectories", true);
            particleQuality = builder.comment("Particle quality: 0=Low, 1=Medium, 2=High, 3=Ultra")
                    .defineInRange("particleQuality", 2, 0, 3);
            builder.pop();
        }
    }
}