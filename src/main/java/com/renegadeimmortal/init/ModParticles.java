package com.renegadeimmortal.init;

import com.renegadeimmortal.RenegadeImmortal;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, RenegadeImmortal.MODID);

    // ===== CULTIVATION PARTICLES =====
    public static final RegistryObject<SimpleParticleType> QI_PARTICLE = register("qi_particle", true);
    public static final RegistryObject<SimpleParticleType> SPIRITUAL_ENERGY_PARTICLE = register("spiritual_energy_particle", true);
    public static final RegistryObject<SimpleParticleType> BREAKTHROUGH_PARTICLE = register("breakthrough_particle", true);
    public static final RegistryObject<SimpleParticleType> ENLIGHTENMENT_PARTICLE = register("enlightenment_particle", true);
    public static final RegistryObject<SimpleParticleType> HEART_DEMON_PARTICLE = register("heart_demon_particle", true);
    public static final RegistryObject<SimpleParticleType> TRIBULATION_PARTICLE = register("tribulation_particle", true);

    // ===== SPELL PARTICLES =====
    public static final RegistryObject<SimpleParticleType> RESTRICTION_PARTICLE = register("restriction_particle", true);
    public static final RegistryObject<SimpleParticleType> WIND_BLADE_PARTICLE = register("wind_blade_particle", true);
    public static final RegistryObject<SimpleParticleType> RAIN_DROP_PARTICLE = register("rain_drop_particle", true);
    public static final RegistryObject<SimpleParticleType> DEATH_FINGER_PARTICLE = register("death_finger_particle", true);
    public static final RegistryObject<SimpleParticleType> KARMA_THREAD_PARTICLE = register("karma_thread_particle", true);
    public static final RegistryObject<SimpleParticleType> TIME_STOP_PARTICLE = register("time_stop_particle", true);
    public static final RegistryObject<SimpleParticleType> SWORD_QI_PARTICLE = register("sword_qi_particle", true);
    public static final RegistryObject<SimpleParticleType> FORMATION_GLOW_PARTICLE = register("formation_glow_particle", true);

    // ===== ENTITY PARTICLES =====
    public static final RegistryObject<SimpleParticleType> SPIRIT_BEAST_AURA = register("spirit_beast_aura", true);
    public static final RegistryObject<SimpleParticleType> FLYING_SWORD_TRAIL = register("flying_sword_trail", true);
    public static final RegistryObject<SimpleParticleType> NASCENT_SOUL_GLOW = register("nascent_soul_glow", true);

    private static RegistryObject<SimpleParticleType> register(String name, boolean overrideLimiter) {
        return PARTICLES.register(name, () -> new SimpleParticleType(overrideLimiter));
    }

    public static void registerClientParticles() {
        // Client-side particle registration
    }
}