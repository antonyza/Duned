package com.antonyza.duned.client;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.config.DunedClientConfig;
import com.antonyza.duned.util.StillsuitUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class StillsuitStatsButton extends ImageButton {
    private static final ResourceLocation BUTTON_TEXTURE = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/screen/stats_button.png");
    private static final int BUTTON_WIDTH = 16;
    private static final int BUTTON_HEIGHT = 16;

    private final Supplier<Boolean> isStatsOpen; // Live link to stillsuit screen's isStatsOpen

    public StillsuitStatsButton(int x, int y, OnPress onPress, Supplier<Boolean> isStatsOpen) {
        super(x, y,
                BUTTON_WIDTH, BUTTON_HEIGHT,
                0, 0,
                BUTTON_HEIGHT,
                BUTTON_TEXTURE,
                BUTTON_WIDTH, 2* BUTTON_HEIGHT,
                onPress,
                Component.translatable("screen.duned.stillsuit_diagnostic.stats")
        );

        this.isStatsOpen = isStatsOpen;
    }

    @Override
    public void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        // Position anchor through stillsuit screen

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, BUTTON_TEXTURE);
        RenderSystem.enableDepthTest();

        int yOffset = this.yTexStart;
        if (this.isHoveredOrFocused() || isStatsOpen.get()) {
            yOffset += BUTTON_HEIGHT;
        }
        guiGraphics.blit(BUTTON_TEXTURE,
                this.getX(), this.getY(),
                this.xTexStart, yOffset,
                this.width, this.height,
                BUTTON_WIDTH, 2* BUTTON_HEIGHT);

        if (this.isHoveredOrFocused()){
            guiGraphics.renderTooltip(Minecraft.getInstance().font, this.getMessage(), mouseX, mouseY);
        }
    }
}
