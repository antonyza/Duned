package com.antonyza.duned.client;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.capabilities.ModCapabilities;
import com.antonyza.duned.thirst.ThirstData;
import com.antonyza.duned.util.GuiUtils;
import com.antonyza.duned.util.StillsuitUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public class StillsuitScreen extends Screen {
    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/screen/stillsuit_gui.png");
    private final int imageWidth = 176;
    private final int imageHeight = 176;
    private int leftPos, topPos;

    private final Screen parentScreen;

    public StillsuitScreen(Screen parent) {
        super(Component.translatable("screen.duned.stillsuit_diagnostic.title"));
        this.parentScreen = parent;
    }

    @Override
    protected void init() {
        super.init();
        this.leftPos = (this.width - imageWidth) / 2;
        this.topPos = (this.height - imageHeight) / 2;

        // Back button
        this.addRenderableWidget(Button.builder(
                Component.literal("Back"),
                (button) -> this.onClose())
                .bounds(this.leftPos + 135, this.topPos + 150, 30, 15)
                .build()
        );
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        RenderSystem.setShaderTexture(0, BACKGROUND);

        guiGraphics.blit(BACKGROUND, this.leftPos, this.topPos, 0, 0, imageWidth, imageHeight, imageWidth, imageHeight);

        super.render(guiGraphics, mouseX, mouseY, partialTick);

        GuiUtils.drawCenteredStringWithLabel(guiGraphics, this.font, this.title, GuiUtils.TitleLabel, this.width / 2, this.topPos + 12, 0, 0, 0, 0, 0x000000);

        assert this.minecraft != null;
        Player player = this.minecraft.player;
        if (player != null) {
            if (!StillsuitUtils.isWearingAnyStillsuitArmor(player)){
                GuiUtils.drawCenteredStringWithLabel(guiGraphics, this.font, Component.translatable("screen.duned.stillsuit_diagnostic.error"), GuiUtils.TitleLabel, this.width / 2, this.topPos + 30, 0, 0, 0, 0, 0xB71C1C);
            }else {
                player.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(thirst -> {
                    if (thirst instanceof ThirstData thirstData) {
                        int thirstLevel = thirstData.getThirstLevel();
                        int sweatLevel = thirstData.getSweatLevel();

                        GuiUtils.drawCenteredStringWithLabel(guiGraphics, this.font, Component.translatable("screen.duned.stillsuit_diagnostic.body"), GuiUtils.TitleLabel, this.width / 2, this.topPos + 30, 0, 0, 0, 0, 0x000000);
                        GuiUtils.drawCenteredThirstAndSweatBars(guiGraphics, thirstLevel, sweatLevel, this.width / 2, this.topPos + 45);
                        GuiUtils.drawCenteredStringWithLabel(guiGraphics, this.font, Component.translatable("screen.duned.stillsuit_diagnostic.stillsuit_water"), GuiUtils.TitleLabel, this.width / 2, this.topPos + 120, 0, 0, 0, 0, 0x000000);
                    }
                });
            }
        }
    }

    @Override
    public void onClose() {
        if (this.parentScreen != null){
            assert this.minecraft != null;
            this.minecraft.setScreen(this.parentScreen);
        }else{
            super.onClose();
        }
    }
    @Override
    public boolean isPauseScreen(){
        return false;
    }
}
