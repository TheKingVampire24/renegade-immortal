package com.renegadeimmortal;

import com.mojang.logging.LogUtils;
import com.renegadeimmortal.cultivation.CultivationSystem;
import com.renegadeimmortal.cultivation.Realm;
import com.renegadeimmortal.cultivation.Stage;
import com.renegadeimmortal.init.ModAttributes;
import com.renegadeimmortal.init.ModBlocks;
import com.renegadeimmortal.init.ModEntities;
import com.renegadeimmortal.init.ModItems;
import com.renegadeimmortal.init.ModMenus;
import com.renegadeimmortal.init.ModParticles;
import com.renegadeimmortal.init.ModSoundEvents;
import com.renegadeimmortal.network.PacketHandler;
import com.renegadeimmortal.util.CultivationUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;
import software.bernie.geckolib.GeckoLib;

@Mod(RenegadeImmortal.MODID)
public class RenegadeImmortal {
    public static final String MODID = "renegadeimmortal";
    public static final String NAME = "Renegade Immortal";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final RegistryObject<CreativeModeTab> CULTIVATION_TAB = CREATIVE_TABS.register("cultivation", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.renegadeimmortal.cultivation"))
            .icon(() -> new ItemStack(ModItems.SPIRIT_STONE.get()))
            .displayItems((parameters, output) -> {
                ModItems.ITEMS.getEntries().forEach(entry -> output.accept(entry.get()));
                ModBlocks.BLOCKS.getEntries().forEach(entry -> output.accept(entry.get()));
            })
            .build());

    public static final RegistryObject<CreativeModeTab> SPELLS_TAB = CREATIVE_TABS.register("spells", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.renegadeimmortal.spells"))
            .icon(() -> new ItemStack(ModItems.RESTRICTION_SCROLL.get()))
            .withTabsBefore(new ResourceLocation(MODID, "cultivation"))
            .displayItems((parameters, output) -> {
            })
            .build());

    public RenegadeImmortal() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        IEventBus forgeEventBus = MinecraftForge.EVENT_BUS;

        ModItems.ITEMS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        ModParticles.PARTICLES.register(modEventBus);
        ModSoundEvents.SOUND_EVENTS.register(modEventBus);
        ModAttributes.ATTRIBUTES.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);

        GeckoLib.initialize();

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::clientSetup);
        modEventBus.addListener(this::addCreative);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.COMMON_SPEC);

        PacketHandler.register();

        CultivationSystem.init();

        forgeEventBus.register(this);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            CultivationUtil.registerSyncedData();
        });
        LOGGER.info("{} common setup complete", NAME);
    }

    private void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ModEntities.registerRenderers();
            ModParticles.registerClientParticles();
        });
        LOGGER.info("{} client setup complete", NAME);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
    }

    @SubscribeEvent
    public void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        event.put(ModEntities.SPIRIT_BEAST.get(), com.renegadeimmortal.entity.SpiritBeastEntity.createAttributes().build());
        event.put(ModEntities.ANCIENT_BEAST.get(), com.renegadeimmortal.entity.SpiritBeastEntity.createAttributes().build());
        event.put(ModEntities.HEART_DEMON.get(), com.renegadeimmortal.entity.HeartDemonEntity.createAttributes().build());
    }
}