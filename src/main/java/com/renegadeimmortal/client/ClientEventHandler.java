package com.renegadeimmortal.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.renegadeimmortal.RenegadeImmortal;
import com.renegadeimmortal.Config;
import com.renegadeimmortal.network.PacketHandler;
import com.renegadeimmortal.network.packets.MeditationPacket;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import org.lwjgl.glfw.GLFW;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = RenegadeImmortal.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientEventHandler {
    public static final KeyMapping MEDITATION_KEY = new KeyMapping(
            "key.renegadeimmortal.meditation",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_M,
            "key.categories.renegadeimmortal.cultivation"
    );

    public static final KeyMapping BREAKTHROUGH_KEY = new KeyMapping(
            "key.renegadeimmortal.breakthrough",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_B,
            "key.categories.renegadeimmortal.cultivation"
    );

    public static final KeyMapping CULTIVATION_MENU_KEY = new KeyMapping(
            "key.renegadeimmortal.cultivation_menu",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_K,
            "key.categories.renegadeimmortal.cultivation"
    );

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(MEDITATION_KEY);
        event.register(BREAKTHROUGH_KEY);
        event.register(CULTIVATION_MENU_KEY);
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        if (MEDITATION_KEY.consumeClick()) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null) {
                var data = ClientCultivationData.getInstance();
                boolean newMeditationState = !data.getRealm().equals(com.renegadeimmortal.cultivation.Realm.MORTAL);
                PacketHandler.sendToServer(new MeditationPacket(newMeditationState));
            }
        }

        if (BREAKTHROUGH_KEY.consumeClick()) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null) {
                PacketHandler.sendToServer(new com.renegadeimmortal.network.packets.BreakthroughPacket());
            }
        }

        if (CULTIVATION_MENU_KEY.consumeClick()) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null) {
                Minecraft.getInstance().setScreen(new CultivationScreen());
            }
        }
    }

    @SubscribeEvent
    public static void onRenderGuiOverlay(RenderGuiOverlayEvent.Post event) {
        if (!Config.CLIENT.showQiHud.get()) return;

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        var data = ClientCultivationData.getInstance();
        if (data.getRealm() == com.renegadeimmortal.cultivation.Realm.MORTAL) return;

        GuiGraphics guiGraphics = event.getGuiGraphics();
        int width = event.getWindow().getGuiScaledWidth();
        int height = event.getWindow().getGuiScaledHeight();

        renderQiBar(guiGraphics, width, height, data);
        renderCultivationTitle(guiGraphics, width, height, data);
    }

    private static void renderQiBar(GuiGraphics guiGraphics, int width, int height, ClientCultivationData data) {
        int barWidth = 200;
        int barHeight = 10;
        int x = width / 2 - barWidth / 2;
        int y = height - 40;

        guiGraphics.fill(x, y, x + barWidth, y + barHeight, 0x80000000);

        int fillWidth = (int) (barWidth * data.getQiPercent());
        int color = getRealmColor(data.getRealm());
        guiGraphics.fill(x, y, x + fillWidth, y + barHeight, color | 0xFF000000);

        guiGraphics.fill(x - 1, y - 1, x + barWidth + 1, y, 0xFF000000);
        guiGraphics.fill(x - 1, y + barHeight, x + barWidth + 1, y + barHeight + 1, 0xFF000000);
        guiGraphics.fill(x - 1, y, x, y + barHeight, 0xFF000000);
        guiGraphics.fill(x + barWidth, y, x + barWidth + 1, y + barHeight, 0xFF000000);

        String qiText = String.format("%,d / %,d", data.getCurrentQi(), data.getMaxQi());
        guiGraphics.drawString(Minecraft.getInstance().font, qiText, x + barWidth / 2 - Minecraft.getInstance().font.width(qiText) / 2, y - 12, 0xFFFFFFFF);
    }

    private static void renderCultivationTitle(GuiGraphics guiGraphics, int width, int height, ClientCultivationData data) {
        String title = data.getCultivationTitle();
        int x = width / 2 - Minecraft.getInstance().font.width(title) / 2;
        int y = height - 60;
        int color = getRealmColor(data.getRealm()) | 0xFF000000;

        guiGraphics.drawString(Minecraft.getInstance().font, title, x, y, color);
    }

    private static int getRealmColor(com.renegadeimmortal.cultivation.Realm realm) {
        return switch (realm) {
            case QI_CONDENSATION -> 0x00FF00;
            case FOUNDATION_ESTABLISHMENT -> 0x00FFFF;
            case CORE_FORMATION -> 0xFFD700;
            case NASCENT_SOUL -> 0xE6E6FA;
            case SPIRIT_SEVERING -> 0x800080;
            case ASCENSION -> 0xFFD700;
            default -> 0xFFFFFF;
        };
    }
}