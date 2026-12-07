package com.renegadeimmortal.init;

import com.renegadeimmortal.RenegadeImmortal;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModSoundEvents {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, RenegadeImmortal.MODID);

    // ===== CULTIVATION SOUNDS =====
    public static final RegistryObject<SoundEvent> BREAKTHROUGH_SUCCESS = register("breakthrough_success");
    public static final RegistryObject<SoundEvent> BREAKTHROUGH_FAILURE = register("breakthrough_failure");
    public static final RegistryObject<SoundEvent> MEDITATION_START = register("meditation_start");
    public static final RegistryObject<SoundEvent> MEDITATION_LOOP = register("meditation_loop");
    public static final RegistryObject<SoundEvent> MEDITATION_END = register("meditation_end");
    public static final RegistryObject<SoundEvent> ENLIGHTENMENT = register("enlightenment");
    public static final RegistryObject<SoundEvent> HEART_DEMON_RISE = register("heart_demon_rise");
    public static final RegistryObject<SoundEvent> TRIBULATION_START = register("tribulation_start");
    public static final RegistryObject<SoundEvent> TRIBULATION_LIGHTNING = register("tribulation_lightning");
    public static final RegistryObject<SoundEvent> TRIBULATION_END = register("tribulation_end");
    public static final RegistryObject<SoundEvent> ASCENSION = register("ascension");

    // ===== SPELL SOUNDS =====
    public static final RegistryObject<SoundEvent> RESTRICTION_CAST = register("restriction_cast");
    public static final RegistryObject<SoundEvent> RESTRICTION_ACTIVATE = register("restriction_activate");
    public static final RegistryObject<SoundEvent> CALL_WIND_CAST = register("call_wind_cast");
    public static final RegistryObject<SoundEvent> CALL_WIND_LOOP = register("call_wind_loop");
    public static final RegistryObject<SoundEvent> SUMMON_RAIN_CAST = register("summon_rain_cast");
    public static final RegistryObject<SoundEvent> SUMMON_RAIN_LOOP = register("summon_rain_loop");
    public static final RegistryObject<SoundEvent> FINGER_OF_DEATH_CAST = register("finger_of_death_cast");
    public static final RegistryObject<SoundEvent> FINGER_OF_DEATH_IMPACT = register("finger_of_death_impact");
    public static final RegistryObject<SoundEvent> KARMA_CAST = register("karma_cast");
    public static final RegistryObject<SoundEvent> KARMA_RESOLVE = register("karma_resolve");
    public static final RegistryObject<SoundEvent> TIME_STOP_CAST = register("time_stop_cast");
    public static final RegistryObject<SoundEvent> TIME_STOP_LOOP = register("time_stop_loop");
    public static final RegistryObject<SoundEvent> TIME_STOP_END = register("time_stop_end");

    // ===== ENTITY SOUNDS =====
    public static final RegistryObject<SoundEvent> SPIRIT_BEAST_AMBIENT = register("spirit_beast_ambient");
    public static final RegistryObject<SoundEvent> SPIRIT_BEAST_HURT = register("spirit_beast_hurt");
    public static final RegistryObject<SoundEvent> SPIRIT_BEAST_DEATH = register("spirit_beast_death");
    public static final RegistryObject<SoundEvent> FLYING_SWORD_SWOOSH = register("flying_sword_swoosh");
    public static final RegistryObject<SoundEvent> FLYING_SWORD_IMPACT = register("flying_sword_impact");

    // ===== ITEM SOUNDS =====
    public static final RegistryObject<SoundEvent> SPIRIT_STONE_USE = register("spirit_stone_use");
    public static final RegistryObject<SoundEvent> SCROLL_LEARN = register("scroll_learn");
    public static final RegistryObject<SoundEvent> ARTIFACT_REFINE = register("artifact_refine");
    public static final RegistryObject<SoundEvent> ARTIFACT_UPGRADE = register("artifact_upgrade");
    public static final RegistryObject<SoundEvent> FORMATION_PLACE = register("formation_place");
    public static final RegistryObject<SoundEvent> FORMATION_ACTIVATE = register("formation_activate");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(RenegadeImmortal.MODID, name)));
    }
}