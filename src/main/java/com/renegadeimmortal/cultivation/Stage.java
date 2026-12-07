package com.renegadeimmortal.cultivation;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public enum Stage {
    STAGE_1(1, "Initial", "Initial", ChatFormatting.WHITE),
    STAGE_2(2, "Early", "Early", ChatFormatting.GRAY),
    STAGE_3(3, "Middle", "Middle", ChatFormatting.DARK_GREEN),
    STAGE_4(4, "Late", "Late", ChatFormatting.GREEN),
    STAGE_5(5, "Peak", "Peak", ChatFormatting.AQUA),
    STAGE_6(6, "Pseudo-Next", "Pseudo-Next", ChatFormatting.GOLD),
    STAGE_7(7, "Half-Step", "Half-Step", ChatFormatting.YELLOW),
    STAGE_8(8, "Quasi", "Quasi", ChatFormatting.LIGHT_PURPLE),
    STAGE_9(9, "True", "True", ChatFormatting.DARK_PURPLE),
    STAGE_10(10, "Grand Completion", "Grand Completion", ChatFormatting.DARK_RED),
    STAGE_11(11, "Perfection", "Perfection", ChatFormatting.RED),
    STAGE_12(12, "Transcendent", "Transcendent", ChatFormatting.DARK_AQUA),
    STAGE_13(13, "Breakthrough Ready", "Breakthrough Ready", ChatFormatting.WHITE);

    public final int number;
    public final String englishSuffix;
    public final String chineseSuffix;
    public final ChatFormatting color;

    Stage(int number, String englishSuffix, String chineseSuffix, ChatFormatting color) {
        this.number = number;
        this.englishSuffix = englishSuffix;
        this.chineseSuffix = chineseSuffix;
        this.color = color;
    }

    public String getTranslationKey() {
        return "stage.renegadeimmortal." + name().toLowerCase();
    }

    public Component getDisplayName() {
        return Component.translatable(getTranslationKey()).withStyle(color);
    }

    public Component getShortName() {
        return Component.literal(chineseSuffix).withStyle(color);
    }

    public boolean isBreakthroughStage() {
        return this == STAGE_6 || this == STAGE_13;
    }

    public boolean isMajorMilestone() {
        return this == STAGE_4 || this == STAGE_5 || this == STAGE_10 || this == STAGE_11;
    }

    public static Stage fromNumber(int number) {
        for (Stage stage : values()) {
            if (stage.number == number) return stage;
        }
        return STAGE_1;
    }

    public Stage getNext() {
        if (number >= 13) return this;
        return fromNumber(number + 1);
    }

    public Stage getPrevious() {
        if (number <= 1) return this;
        return fromNumber(number - 1);
    }

    public double getStatMultiplier() {
        return 1.0 + (number - 1) * 0.15 + (number >= 10 ? 0.5 : 0) + (number >= 13 ? 1.0 : 0);
    }

    public double getBreakthroughDifficulty() {
        return Math.pow(1.5, number - 1) * (isBreakthroughStage() ? 3.0 : 1.0);
    }
}