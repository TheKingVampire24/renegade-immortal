package com.renegadeimmortal.spell;

import com.renegadeimmortal.RenegadeImmortal;
import com.renegadeimmortal.spell.spells.*;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class SpellRegistry {
    private static final Map<String, Spell> SPELLS = new HashMap<>();

    public static void register(Spell spell) {
        SPELLS.put(spell.id, spell);
    }

    public static Optional<Spell> getSpell(String id) {
        return Optional.ofNullable(SPELLS.get(id));
    }

    public static Spell getSpellOrThrow(String id) {
        return SPELLS.get(id);
    }

    public static Iterable<Spell> getAllSpells() {
        return SPELLS.values();
    }

    public static Iterable<Spell> getSpellsByCategory(SpellCategory category) {
        return SPELLS.values().stream()
                .filter(s -> s.category == category)
                .toList();
    }

    public static void init() {
        // ===== RESTRICTION SPELLS =====
        register(new RestrictionSpell());
        register(new RestrictionCollapseSpell());
        register(new RestrictionSealSpell());
        register(new RestrictionArraySpell());

        // ===== WIND SPELLS =====
        register(new CallWindSpell());
        register(new WindBladeSpell());
        register(new WindWalkSpell());
        register(new TornadoSpell());

        // ===== WATER SPELLS =====
        register(new SummonRainSpell());
        register(new WaterPrisonSpell());
        register(new IceLanceSpell());
        register(new HealingRainSpell());

        // ===== DEATH SPELLS =====
        register(new FingerOfDeathSpell());
        register(new SoulExtractionSpell());
        register(new LifeDrainSpell());
        register(new DeathAuraSpell());

        // ===== KARMA SPELLS =====
        register(new KarmaSpell());
        register(new CauseEffectSpell());
        register(new FateSeveringSpell());
        register(new KarmaReflectionSpell());

        // ===== TIME SPELLS =====
        register(new TimeStopSpell());
        register(new TimeRewindSpell());
        register(new TimeAccelerationSpell());
        register(new TemporalLoopSpell());

        // ===== SWORD SPELLS =====
        register(new SwordQiSpell());
        register(new FlyingSwordSpell());
        register(new SwordFormationSpell());
        register(new OneSwordSpell());

        // ===== FORMATION SPELLS =====
        register(new SpiritGatheringArraySpell());
        register(new DefensiveArraySpell());
        register(new TrappingArraySpell());
        register(new TeleportationArraySpell());

        // ===== SOUL SPELLS =====
        register(new SoulSearchSpell());
        register(new SoulDevourSpell());
        register(new PossessionSpell());
        register(new SoulFlameSpell());

        // ===== BODY REFINEMENT =====
        register(new IronBodySpell());
        register(new RegenerationSpell());
        register(new BerserkSpell());
        register(new DiamondBodySpell());

        // ===== DIVINATION =====
        register(new DangerSenseSpell());
        register(new FateReadingSpell());
        register(new ScryingSpell());
        register(new HeavenEyeSpell());
    }

    public static ResourceLocation getSpellTexture(String spellId) {
        return new ResourceLocation(RenegadeImmortal.MODID, "textures/spell/" + spellId + ".png");
    }
}