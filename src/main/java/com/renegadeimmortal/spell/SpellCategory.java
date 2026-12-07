package com.renegadeimmortal.spell;

import net.minecraft.ChatFormatting;

public enum SpellCategory {
    RESTRICTION("restriction", "Restriction", "Restriction", ChatFormatting.DARK_PURPLE, "Sealing, binding, and space manipulation"),
    WIND("wind", "Wind", "Wind", ChatFormatting.GREEN, "Wind manipulation, movement, cutting"),
    WATER("water", "Water", "Water", ChatFormatting.BLUE, "Water manipulation, healing, ice"),
    DEATH("death", "Death", "Death", ChatFormatting.DARK_RED, "Life drain, soul damage, necromancy"),
    KARMA("karma", "Karma", "Karma", ChatFormatting.GOLD, "Cause and effect, fate manipulation"),
    TIME("time", "Time", "Time", ChatFormatting.WHITE, "Time dilation, reversal, aging"),
    SWORD("sword", "Sword", "Sword", ChatFormatting.AQUA, "Sword qi, flying swords, sword formations"),
    FORMATION("formation", "Formation", "Formation", ChatFormatting.YELLOW, "Array deployment, traps, enhancement"),
    SOUL("soul", "Soul", "Soul", ChatFormatting.LIGHT_PURPLE, "Soul attacks, possession, soul search"),
    BODY("body", "Body Refinement", "Body Refinement", ChatFormatting.RED, "Physical enhancement, regeneration"),
    DIVINATION("divination", "Divination", "Divination", ChatFormatting.DARK_AQUA, "Fate reading, danger sense, scrying");

    public final String id;
    public final String englishName;
    public final String chineseName;
    public final ChatFormatting color;
    public final String description;

    SpellCategory(String id, String englishName, String chineseName, ChatFormatting color, String description) {
        this.id = id;
        this.englishName = englishName;
        this.chineseName = chineseName;
        this.color = color;
        this.description = description;
    }

    public static SpellCategory fromId(String id) {
        for (SpellCategory cat : values()) {
            if (cat.id.equalsIgnoreCase(id)) return cat;
        }
        return RESTRICTION;
    }
}