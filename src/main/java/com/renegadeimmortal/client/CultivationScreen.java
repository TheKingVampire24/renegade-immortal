package com.renegadeimmortal.client;

import com.renegadeimmortal.RenegadeImmortal;
import com.renegadeimmortal.cultivation.Realm;
import com.renegadeimmortal.cultivation.Stage;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CultivationScreen extends Screen {
    private static final ResourceLocation BG_TEXTURE = new ResourceLocation(
            RenegadeImmortal.MODID, "textures/gui/cultivation_screen.png");

    public CultivationScreen() {
        super(Component.translatable("screen.renegadeimmortal.cultivation"));
    }

    @Override
    protected void init() {
        super.init();
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);

        int x = (width - 256) / 2;
        int y = (height - 256) / 2;
        guiGraphics.blit(BG_TEXTURE, x, y, 0, 0, 256, 256);

        var data = ClientCultivationData.getInstance();
        Realm realm = data.getRealm();
        Stage stage = data.getStage();

        String title = data.getCultivationTitle();
        guiGraphics.drawString(font, title, x + 128 - font.width(title) / 2, y + 20, realm.color.getColor());

        int barX = x + 28;
        int barY = y + 50;
        int barWidth = 200;
        int barHeight = 16;
        drawProgressBar(guiGraphics, barX, barY, barWidth, barHeight, data.getQiPercent(), realm.color.getColor());

        String qiText = String.format("Qi: %,d / %,d", data.getCurrentQi(), data.getMaxQi());
        guiGraphics.drawString(font, qiText, barX + barWidth / 2 - font.width(qiText) / 2, barY + barHeight + 4, 0xFFFFFFFF);

        int statsY = y + 80;
        guiGraphics.drawString(font, Component.translatable("cultivation.renegadeimmortal.comprehension", data.getComprehension()).getString(), x + 28, statsY, 0xFFAAAAAA);
        guiGraphics.drawString(font, Component.translatable("cultivation.renegadeimmortal.heart_demon", data.getHeartDemonLevel()).getString(), x + 28, statsY + 16, 0xFFAAAAAA);
        guiGraphics.drawString(font, Component.translatable("cultivation.renegadeimmortal.karma", data.getKarma()).getString(), x + 28, statsY + 32, 0xFFAAAAAA);
        guiGraphics.drawString(font, Component.translatable("cultivation.renegadeimmortal.tribulations", data.getTribulationCount()).getString(), x + 28, statsY + 48, 0xFFAAAAAA);

        int techY = y + 160;
        guiGraphics.drawString(font, Component.translatable("cultivation.renegadeimmortal.techniques").getString(), x + 28, techY, 0xFFFFFFFF);

        int i = 0;
        for (var entry : data.getTechniqueLevels().entrySet()) {
            String techName = Component.translatable("spell.renegadeimmortal." + entry.getKey() + ".name").getString();
            String techText = String.format("%s: Lv.%d", techName, entry.getValue());
            guiGraphics.drawString(font, techText, x + 40, techY + 16 + i * 12, 0xFFCCCCCC);
            i++;
            if (i > 8) break;
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    private void drawProgressBar(GuiGraphics guiGraphics, int x, int y, int width, int height, double progress, int color) {
        guiGraphics.fill(x, y, x + width, y + height, 0xFF333333);
        int fillWidth = (int) (width * progress);
        guiGraphics.fill(x, y, x + fillWidth, y + height, color | 0xFF000000);
        guiGraphics.fill(x - 1, y - 1, x + width + 1, y, 0xFF000000);
        guiGraphics.fill(x - 1, y + height, x + width + 1, y + height + 1, 0xFF000000);
        guiGraphics.fill(x - 1, y, x, y + height, 0xFF000000);
        guiGraphics.fill(x + width, y, x + width + 1, y + height, 0xFF000000);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}