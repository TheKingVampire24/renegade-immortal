package com.renegadeimmortal.cultivation;

import com.renegadeimmortal.RenegadeImmortal;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.Arrays;
import java.util.Locale;

public enum Realm {
    MORTAL("mortal", "Mortal", "Mortal", 0, ChatFormatting.WHITE, 0, 0),
    QI_CONDENSATION("qi_condensation", "Qi Condensation", "Qi Condensation", 1, ChatFormatting.GREEN, 1000, 13),
    FOUNDATION_ESTABLISHMENT("foundation_establishment", "Foundation Establishment", "Foundation Establishment", 2, ChatFormatting.AQUA, 50000, 13),
    CORE_FORMATION("core_formation", "Core Formation", "Core Formation", 3, ChatFormatting.GOLD, 500000, 13),
    NASCENT_SOUL("nascent_soul", "Nascent Soul", "Nascent Soul", 4, ChatFormatting.LIGHT_PURPLE, 5000000, 13),
    SPIRIT_SEVERING("spirit_severing", "Spirit Severing", "Spirit Severing", 5, ChatFormatting.DARK_PURPLE, 50000000, 13),
    ASCENSION("ascension", "Ascension", "Ascension", 6, ChatFormatting.YELLOW, 500000000, 1);

    public final String id;
    public final String englishName;
    public final String chineseName;
    public final int tier;
    public final ChatFormatting color;
    public final long baseQiRequirement;
    public final int maxStages;

    Realm(String id, String englishName, String chineseName, int tier, ChatFormatting color,
          long baseQiRequirement, int maxStages) {
        this.id = id;
        this.englishName = englishName;
        this.chineseName = chineseName;
        this.tier = tier;
        this.color = color;
        this.baseQiRequirement = baseQiRequirement;
        this.maxStages = maxStages;
    }

    public String getTranslationKey() {
        return "realm.renegadeimmortal." + id;
    }

    public Component getDisplayName() {
        return Component.translatable(getTranslationKey())
                .withStyle(color);
    }

    public Component getFullDisplayName() {
        return Component.literal(chineseName + " - " + englishName).withStyle(color);
    }

    public long getQiRequiredForStage(int stage) {
        if (stage < 1 || stage > maxStages) return Long.MAX_VALUE;
        double multiplier = Math.pow(stage, 2.5) * Math.pow(tier, 3);
        return (long) (baseQiRequirement * multiplier);
    }

    public long getTotalQiForRealm() {
        long total = 0;
        for (int i = 1; i <= maxStages; i++) {
            total += getQiRequiredForStage(i);
        }
        return total;
    }

    public Realm getNext() {
        return switch (this) {
            case MORTAL -> QI_CONDENSATION;
            case QI_CONDENSATION -> FOUNDATION_ESTABLISHMENT;
            case FOUNDATION_ESTABLISHMENT -> CORE_FORMATION;
            case CORE_FORMATION -> NASCENT_SOUL;
            case NASCENT_SOUL -> SPIRIT_SEVERING;
            case SPIRIT_SEVERING -> ASCENSION;
            case ASCENSION -> ASCENSION;
        };
    }

    public Realm getPrevious() {
        return switch (this) {
            case MORTAL -> MORTAL;
            case QI_CONDENSATION -> MORTAL;
            case FOUNDATION_ESTABLISHMENT -> QI_CONDENSATION;
            case CORE_FORMATION -> FOUNDATION_ESTABLISHMENT;
            case NASCENT_SOUL -> CORE_FORMATION;
            case SPIRIT_SEVERING -> NASCENT_SOUL;
            case ASCENSION -> SPIRIT_SEVERING;
        };
    }

    public boolean isCultivator() {
        return tier >= 1 && tier <= 6;
    }

    public static Realm fromId(String id) {
        return Arrays.stream(values())
                .filter(r -> r.id.equals(id.toLowerCase(Locale.ROOT)))
                .findFirst()
                .orElse(MORTAL);
    }

    public static Realm fromTier(int tier) {
        return Arrays.stream(values())
                .filter(r -> r.tier == tier)
                .findFirst()
                .orElse(MORTAL);
    }

    public ResourceLocation getIconTexture() {
        return new ResourceLocation(RenegadeImmortal.MODID,
                "textures/gui/realms/" + id + ".png");
    }

    public ResourceLocation getBackgroundTexture() {
        return new ResourceLocation(RenegadeImmortal.MODID,
                "textures/gui/realms/" + id + "_bg.png");
    }
}