package com.renegadeimmortal.init;

import com.renegadeimmortal.RenegadeImmortal;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModAttributes {
    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(Registries.ATTRIBUTE, RenegadeImmortal.MODID);

    // ===== CULTIVATION ATTRIBUTES =====
    public static final RegistryObject<Attribute> MAX_QI = register("max_qi",
            () -> new RangedAttribute("attribute.renegadeimmortal.max_qi", 100.0, 0.0, 10000000.0)
                    .setSyncable(true));

    public static final RegistryObject<Attribute> QI_REGEN_RATE = register("qi_regen_rate",
            () -> new RangedAttribute("attribute.renegadeimmortal.qi_regen_rate", 0.1, 0.0, 1000.0)
                    .setSyncable(true));

    public static final RegistryObject<Attribute> COMPREHENSION = register("comprehension",
            () -> new RangedAttribute("attribute.renegadeimmortal.comprehension", 0.0, 0.0, 100000.0)
                    .setSyncable(true));

    public static final RegistryObject<Attribute> HEART_DEMON_RESISTANCE = register("heart_demon_resistance",
            () -> new RangedAttribute("attribute.renegadeimmortal.heart_demon_resistance", 0.0, 0.0, 1.0)
                    .setSyncable(true));

    public static final RegistryObject<Attribute> TRIBULATION_RESISTANCE = register("tribulation_resistance",
            () -> new RangedAttribute("attribute.renegadeimmortal.tribulation_resistance", 0.0, 0.0, 1.0)
                    .setSyncable(true));

    public static final RegistryObject<Attribute> KARMA = register("karma",
            () -> new RangedAttribute("attribute.renegadeimmortal.karma", 0.0, -10000.0, 10000.0)
                    .setSyncable(true));

    public static final RegistryObject<Attribute> FATE_THREADS = register("fate_threads",
            () -> new RangedAttribute("attribute.renegadeimmortal.fate_threads", 0.0, 0.0, 1000.0)
                    .setSyncable(true));

    public static final RegistryObject<Attribute> SOUL_POWER = register("soul_power",
            () -> new RangedAttribute("attribute.renegadeimmortal.soul_power", 0.0, 0.0, 1000000.0)
                    .setSyncable(true));

    public static final RegistryObject<Attribute> DAO_COMPREHENSION = register("dao_comprehension",
            () -> new RangedAttribute("attribute.renegadeimmortal.dao_comprehension", 0.0, 0.0, 10000.0)
                    .setSyncable(true));

    // ===== SPELL ATTRIBUTES =====
    public static final RegistryObject<Attribute> SPELL_POWER = register("spell_power",
            () -> new RangedAttribute("attribute.renegadeimmortal.spell_power", 1.0, 0.1, 10.0)
                    .setSyncable(true));

    public static final RegistryObject<Attribute> SPELL_COOLDOWN_REDUCTION = register("spell_cooldown_reduction",
            () -> new RangedAttribute("attribute.renegadeimmortal.spell_cooldown_reduction", 0.0, 0.0, 0.9)
                    .setSyncable(true));

    public static final RegistryObject<Attribute> QI_COST_REDUCTION = register("qi_cost_reduction",
            () -> new RangedAttribute("attribute.renegadeimmortal.qi_cost_reduction", 0.0, 0.0, 0.9)
                    .setSyncable(true));

    // ===== ARTIFACT ATTRIBUTES =====
    public static final RegistryObject<Attribute> ARTIFACT_DAMAGE_BONUS = register("artifact_damage_bonus",
            () -> new RangedAttribute("attribute.renegadeimmortal.artifact_damage_bonus", 0.0, 0.0, 1000.0)
                    .setSyncable(true));

    public static final RegistryObject<Attribute> ARTIFACT_DURABILITY_BONUS = register("artifact_durability_bonus",
            () -> new RangedAttribute("attribute.renegadeimmortal.artifact_durability_bonus", 0.0, 0.0, 10.0)
                    .setSyncable(true));

    public static final RegistryObject<Attribute> ARTIFACT_SPIRIT_SYNC = register("artifact_spirit_sync",
            () -> new RangedAttribute("attribute.renegadeimmortal.artifact_spirit_sync", 0.0, 0.0, 1.0)
                    .setSyncable(true));

    private static RegistryObject<Attribute> register(String name, java.util.function.Supplier<Attribute> supplier) {
        return ATTRIBUTES.register(name, supplier);
    }
}