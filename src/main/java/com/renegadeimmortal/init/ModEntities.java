package com.renegadeimmortal.init;

import com.renegadeimmortal.RenegadeImmortal;
import com.renegadeimmortal.entity.SpiritBeastEntity;
import com.renegadeimmortal.entity.FlyingSwordEntity;
import com.renegadeimmortal.entity.TribulationLightningEntity;
import com.renegadeimmortal.entity.HeartDemonEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, RenegadeImmortal.MODID);

    // ===== SPIRIT BEASTS =====
    public static final RegistryObject<EntityType<SpiritBeastEntity>> SPIRIT_BEAST = register("spirit_beast",
            () -> EntityType.Builder.<SpiritBeastEntity>of(SpiritBeastEntity::new, MobCategory.CREATURE)
                    .sized(1.5f, 1.2f)
                    .clientTrackingRange(10)
                    .updateInterval(3)
                    .build(new ResourceLocation(RenegadeImmortal.MODID, "spirit_beast").toString()));

    public static final RegistryObject<EntityType<SpiritBeastEntity>> ANCIENT_BEAST = register("ancient_beast",
            () -> EntityType.Builder.<SpiritBeastEntity>of(SpiritBeastEntity::new, MobCategory.CREATURE)
                    .sized(3.0f, 2.5f)
                    .clientTrackingRange(15)
                    .updateInterval(3)
                    .build(new ResourceLocation(RenegadeImmortal.MODID, "ancient_beast").toString()));

    // ===== FLYING SWORD =====
    public static final RegistryObject<EntityType<FlyingSwordEntity>> FLYING_SWORD = register("flying_sword",
            () -> EntityType.Builder.<FlyingSwordEntity>of(FlyingSwordEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(new ResourceLocation(RenegadeImmortal.MODID, "flying_sword").toString()));

    // ===== TRIBULATION =====
    public static final RegistryObject<EntityType<TribulationLightningEntity>> TRIBULATION_LIGHTNING = register("tribulation_lightning",
            () -> EntityType.Builder.<TribulationLightningEntity>of(TribulationLightningEntity::new, MobCategory.MISC)
                    .sized(1.0f, 1.0f)
                    .clientTrackingRange(20)
                    .updateInterval(1)
                    .build(new ResourceLocation(RenegadeImmortal.MODID, "tribulation_lightning").toString()));

    // ===== HEART DEMON =====
    public static final RegistryObject<EntityType<HeartDemonEntity>> HEART_DEMON = register("heart_demon",
            () -> EntityType.Builder.<HeartDemonEntity>of(HeartDemonEntity::new, MobCategory.MONSTER)
                    .sized(2.0f, 2.5f)
                    .clientTrackingRange(10)
                    .updateInterval(2)
                    .build(new ResourceLocation(RenegadeImmortal.MODID, "heart_demon").toString()));

    private static <T extends net.minecraft.world.entity.Entity> RegistryObject<EntityType<T>> register(String name, Supplier<EntityType<T>> supplier) {
        return ENTITY_TYPES.register(name, supplier);
    }

    public static void registerRenderers() {
        // GeckoLib renderers registered via @AutoRegister or manually in client setup
    }
}