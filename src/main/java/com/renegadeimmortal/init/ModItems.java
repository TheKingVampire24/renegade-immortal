package com.renegadeimmortal.init;

import com.renegadeimmortal.RenegadeImmortal;
import com.renegadeimmortal.item.CultivationScrollItem;
import com.renegadeimmortal.item.SpellScrollItem;
import com.renegadeimmortal.item.SpiritStoneItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, RenegadeImmortal.MODID);

    // ===== SPIRIT STONES =====
    public static final RegistryObject<Item> SPIRIT_STONE = register("spirit_stone",
            () -> new SpiritStoneItem(new Item.Properties().stacksTo(64), 100));
    public static final RegistryObject<Item> MID_GRADE_SPIRIT_STONE = register("mid_grade_spirit_stone",
            () -> new SpiritStoneItem(new Item.Properties().stacksTo(64), 1000));
    public static final RegistryObject<Item> HIGH_GRADE_SPIRIT_STONE = register("high_grade_spirit_stone",
            () -> new SpiritStoneItem(new Item.Properties().stacksTo(64), 10000));
    public static final RegistryObject<Item> EXTREME_GRADE_SPIRIT_STONE = register("extreme_grade_spirit_stone",
            () -> new SpiritStoneItem(new Item.Properties().stacksTo(64), 100000));

    // ===== CULTIVATION RESOURCES =====
    public static final RegistryObject<Item> QI_ESSENCE = register("qi_essence",
            () -> new Item(new Item.Properties().stacksTo(64).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> SPIRITUAL_ENERGY = register("spiritual_energy",
            () -> new Item(new Item.Properties().stacksTo(64).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> DAO_FRAGMENT = register("dao_fragment",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> HEAVENLY_TRIBULATION_ESSENCE = register("heavenly_tribulation_essence",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));

    // ===== ARTIFACT MATERIALS =====
    public static final RegistryObject<Item> REFINED_IRON = register("refined_iron",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> SPIRITUAL_WOOD = register("spiritual_wood",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> SOUL_STEEL = register("soul_steel",
            () -> new Item(new Item.Properties().stacksTo(64).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> CHAOS_METAL = register("chaos_metal",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> VOID_CRYSTAL = register("void_crystal",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));

    // ===== BEAST MATERIALS =====
    public static final RegistryObject<Item> BEAST_CORE = register("beast_core",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> SPIRIT_BEAST_CORE = register("spirit_beast_core",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> ANCIENT_BEAST_CORE = register("ancient_beast_core",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));

    // ===== SPELL SCROLLS =====
    public static final RegistryObject<Item> RESTRICTION_SCROLL = register("restriction_scroll",
            () -> new SpellScrollItem("restriction", new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> CALL_WIND_SCROLL = register("call_wind_scroll",
            () -> new SpellScrollItem("call_wind", new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> SUMMON_RAIN_SCROLL = register("summon_rain_scroll",
            () -> new SpellScrollItem("summon_rain", new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> FINGER_OF_DEATH_SCROLL = register("finger_of_death_scroll",
            () -> new SpellScrollItem("finger_of_death", new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> KARMA_SCROLL = register("karma_scroll",
            () -> new SpellScrollItem("karma", new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> TIME_STOP_SCROLL = register("time_stop_scroll",
            () -> new SpellScrollItem("time_stop", new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final java.util.Map<String, RegistryObject<Item>> SPELL_SCROLLS = new java.util.HashMap<>();

    static {
        SPELL_SCROLLS.put("restriction", RESTRICTION_SCROLL);
        SPELL_SCROLLS.put("call_wind", CALL_WIND_SCROLL);
        SPELL_SCROLLS.put("summon_rain", SUMMON_RAIN_SCROLL);
        SPELL_SCROLLS.put("finger_of_death", FINGER_OF_DEATH_SCROLL);
        SPELL_SCROLLS.put("karma", KARMA_SCROLL);
        SPELL_SCROLLS.put("time_stop", TIME_STOP_SCROLL);
    }

    // ===== CULTIVATION SCROLLS =====
    public static final RegistryObject<Item> QI_CONDENSATION_MANUAL = register("qi_condensation_manual",
            () -> new CultivationScrollItem(1, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> FOUNDATION_ESTABLISHMENT_MANUAL = register("foundation_establishment_manual",
            () -> new CultivationScrollItem(2, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> CORE_FORMATION_MANUAL = register("core_formation_manual",
            () -> new CultivationScrollItem(3, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> NASCENT_SOUL_MANUAL = register("nascent_soul_manual",
            () -> new CultivationScrollItem(4, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> SPIRIT_SEVERING_MANUAL = register("spirit_severing_manual",
            () -> new CultivationScrollItem(5, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    // ===== FORMATION ITEMS =====
    public static final RegistryObject<Item> FORMATION_FLAG = register("formation_flag",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> SPIRIT_GATHERING_FLAG = register("spirit_gathering_flag",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> DEFENSIVE_ARRAY_FLAG = register("defensive_array_flag",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> TRAPPING_ARRAY_FLAG = register("trapping_array_flag",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> TELEPORTATION_ARRAY_FLAG = register("teleportation_array_flag",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));

    // ===== CONSUMABLES =====
    public static final RegistryObject<Item> QI_RECOVERY_PILL = register("qi_recovery_pill",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON).food(ModFoods.QI_RECOVERY)));
    public static final RegistryObject<Item> BREAKTHROUGH_PILL = register("breakthrough_pill",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.RARE).food(ModFoods.BREAKTHROUGH)));
    public static final RegistryObject<Item> HEART_DEMON_PILL = register("heart_demon_pill",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.RARE).food(ModFoods.HEART_DEMON)));
    public static final RegistryObject<Item> KARMA_CLEANSING_PILL = register("karma_cleansing_pill",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC).food(ModFoods.KARMA_CLEANSING)));

    // ===== TOOLS/WEAPONS =====
    public static final RegistryObject<Item> FLYING_SWORD_BASE = register("flying_sword_base",
            () -> new SwordItem(ModToolTiers.FLYING_SWORD, 3, -2.4f, new Item.Properties().rarity(Rarity.RARE)));

    private static RegistryObject<Item> register(String name, Supplier<Item> supplier) {
        return ITEMS.register(name, supplier);
    }
}