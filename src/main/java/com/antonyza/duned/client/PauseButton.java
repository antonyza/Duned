package com.antonyza.duned.client;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.config.DunedClientConfig;
import com.antonyza.duned.util.StillsuitUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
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

public class PauseButton extends ImageButton {
    private static final ResourceLocation BUTTON_TEXTURE = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/screen/pause_button.png");
    private static final int BUTTON_WIDTH = 13;
    private static final int BUTTON_HEIGHT = 13;

    private final Supplier<Boolean> isPaused; // Live link pause state

    public PauseButton(int x, int y, OnPress onPress, Supplier<Boolean> isPaused) {
        super(x, y,
                BUTTON_WIDTH, BUTTON_HEIGHT,
                0, 0,
                BUTTON_HEIGHT,
                BUTTON_TEXTURE,
                2*BUTTON_WIDTH, 3* BUTTON_HEIGHT,
                onPress,
                Component.translatable("screen.duned.pause")
        );

        this.isPaused = isPaused;
    }

    @Override
    public void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        // Position anchor through constructor

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, BUTTON_TEXTURE);
        RenderSystem.enableDepthTest();

        int xOffset = this.xTexStart;
        int yOffset = this.yTexStart;
        if (this.isActive()){
            if (isPaused.get()) {
                xOffset += BUTTON_WIDTH;
            }
            if (this.isHoveredOrFocused()) {
                yOffset += BUTTON_HEIGHT;
            }
        }else{ // Force inactive texture
            xOffset += BUTTON_WIDTH;
            yOffset += 2*BUTTON_HEIGHT;
        }



        guiGraphics.blit(BUTTON_TEXTURE,
                this.getX(), this.getY(),
                xOffset, yOffset,
                this.width, this.height,
                2*BUTTON_WIDTH, 3* BUTTON_HEIGHT);

        if (this.isHoveredOrFocused()){
            if (!this.isActive()){
                guiGraphics.renderTooltip(Minecraft.getInstance().font, Component.translatable("screen.duned.inactive").withStyle(ChatFormatting.DARK_RED), mouseX, mouseY);
            }else if (isPaused.get()) {
                guiGraphics.renderTooltip(Minecraft.getInstance().font, Component.translatable("screen.duned.unpause"), mouseX, mouseY);
            }else{
                guiGraphics.renderTooltip(Minecraft.getInstance().font, Component.translatable("screen.duned.pause"), mouseX, mouseY);
            }

        }
    }
}
