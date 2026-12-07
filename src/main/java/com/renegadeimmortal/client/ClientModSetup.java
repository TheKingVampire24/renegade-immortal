package com.renegadeimmortal.client;

import com.renegadeimmortal.RenegadeImmortal;
import com.renegadeimmortal.client.renderer.FlyingSwordRenderer;
import com.renegadeimmortal.client.renderer.SpiritBeastRenderer;
import com.renegadeimmortal.init.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = RenegadeImmortal.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModSetup {
    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.SPIRIT_BEAST.get(), context -> new SpiritBeastRenderer(context));
        event.registerEntityRenderer(ModEntities.ANCIENT_BEAST.get(), context -> new SpiritBeastRenderer(context));
        event.registerEntityRenderer(ModEntities.FLYING_SWORD.get(), context -> new FlyingSwordRenderer(context));
    }
}
