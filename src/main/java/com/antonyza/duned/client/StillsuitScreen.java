package com.antonyza.duned.client;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.capabilities.ModCapabilities;
import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.network.StillsuitDrinkPacket;
import com.antonyza.duned.network.ModMessages;
import com.antonyza.duned.network.StillsuitScreenViewPacket;
import com.antonyza.duned.thirst.ThirstData;
import com.antonyza.duned.util.GeneralUtils;
import com.antonyza.duned.util.GuiUtils;
import com.antonyza.duned.util.StillsuitUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

public class StillsuitScreen extends Screen {
    private static final ResourceLocation DIAGNOSTICS_BACKGROUND = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/screen/stillsuit_diagnostics_gui.png");
    private static final int diagnosticsBackgroundWidth = 176;
    private static final int diagnosticsBackgroundHeight = 176;

    private static final ResourceLocation STATS_BACKGROUND = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/screen/stillsuit_stats_gui.png");
    private final int statsBackgroundWidth = 100;
    private final int statsBackgroundHeight = 176;

    private static final ResourceLocation PIPES = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/screen/pipes_sprite.png");
    private static final int pipeWidth = 9;
    private static final int pipeHeight = 21;
    private static final int longPipeWidth = 8;
    private static final int longPipeHeight = 55;
    private static final int filterWidth = 9;
    private static final int filterHeight = 7;
    private static final int waterTankWidth = 86;
    private static final int waterTankHeight = 9;
    private static final int spriteWidth = 121;
    private static final int spriteHeight = 55;

    private int leftPos, topPos;

    private final Screen parentScreen;
    private Button backButton;
    private Button drinkButton;
    private Button statsButton;

    private final StatsPanel statsPanel = new StatsPanel(this);
    private boolean isStatsOpen = false;

    private boolean sendingPackets = false;

    public StillsuitScreen(Screen parent) {
        super(Component.translatable("screen.duned.stillsuit_diagnostic.title"));
        this.parentScreen = parent;
    }

    @Override
    protected void init() {
        this.clearWidgets();
        super.init();

        this.leftPos = (this.width - diagnosticsBackgroundWidth) / 2;
        this.topPos = (this.height - diagnosticsBackgroundHeight) / 2;

        // Stats panel
        if (isStatsOpen){
            this.statsPanel.init(this.leftPos - statsBackgroundWidth / 2 - 1, this.topPos);
            this.leftPos += this.statsBackgroundWidth / 2 + 1; // recalculate
            // total 2 pixels padding
        }

        // Stats button
        statsButton = Button.builder(Component.translatable("screen.duned.stillsuit_diagnostic.stats"), (button) -> toggleStatsPanel())
                .bounds(this.leftPos + 15, this.topPos + 150, 30, 15)
                .build();
        this.addRenderableWidget(statsButton);

        // Back button
        backButton = Button.builder(Component.translatable("screen.duned.stillsuit_diagnostic.back"), (button) -> this.onClose())
                .bounds(this.leftPos + diagnosticsBackgroundWidth - 45, this.topPos + 150, 30, 15)
                .build();
        this.addRenderableWidget(backButton);

        // Drink button
        drinkButton = Button.builder(Component.translatable("screen.duned.stillsuit_diagnostic.drink"), (button) -> ModMessages.sendToServer(new StillsuitDrinkPacket()))
                .bounds(this.leftPos + diagnosticsBackgroundWidth / 2 - 15, this.topPos + 130, 30, 15)
                .build();
        this.addRenderableWidget(drinkButton);

        // Start sending packets to client for stillsuit data when open only (once during initial init)
        if (!sendingPackets) {
            sendingPackets = true;
            ModMessages.sendToServer(new StillsuitScreenViewPacket(true));
        }
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // BACKGROUND
        this.renderBackground(guiGraphics);
        RenderSystem.setShaderTexture(0, DIAGNOSTICS_BACKGROUND);
        guiGraphics.blit(DIAGNOSTICS_BACKGROUND, this.leftPos, this.topPos, 0, 0, diagnosticsBackgroundWidth, diagnosticsBackgroundHeight, diagnosticsBackgroundWidth, diagnosticsBackgroundHeight);


        int middleX = this.leftPos + diagnosticsBackgroundWidth / 2;
        // TITLE
        GuiUtils.drawCenteredStringWithLabel(guiGraphics, this.font, this.title, GuiUtils.TitleLabel, middleX, this.topPos + 12, 0, 0, 0, 0, 0x000000);

        // ENSURE THAT PLAYER IS WEARING STILLSUIT ARMOR
        assert this.minecraft != null;
        Player player = this.minecraft.player;
        if (player == null || !StillsuitUtils.isWearingAnyStillsuitArmor(player)) {
            GuiUtils.drawCenteredStringWithLabel(guiGraphics, this.font, Component.translatable("screen.duned.stillsuit_diagnostic.error"), GuiUtils.TitleLabel, middleX, this.topPos + 30, 0, 0, 0, 0, 0xB71C1C);
            guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
            return;
        }

        // WEARING
        player.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(thirst -> {
            if (thirst instanceof ThirstData thirstData) {
                int thirstLevel = thirstData.getThirstLevel();
                int sweatLevel = thirstData.getSweatLevel();
                int capacity = StillsuitUtils.getTotalCapacity(player);
                int waterStored = StillsuitUtils.getTotalWaterStored(player);

                // LABELS
                GuiUtils.drawCenteredStringWithLabel(guiGraphics, this.font, Component.translatable("screen.duned.stillsuit_diagnostic.body"), GuiUtils.TitleLabel, middleX, this.topPos + 30, 0, 0, 0, 0, 0x000000);
                GuiUtils.drawCenteredThirstAndSweatBars(guiGraphics, thirstLevel, sweatLevel, middleX, this.topPos + 45);
                GuiUtils.drawCenteredStringWithLabel(guiGraphics, this.font, Component.translatable("screen.duned.stillsuit_diagnostic.stillsuit_water"), GuiUtils.TitleLabel, middleX, this.topPos + 121, 0, 0, 0, 0, 0x000000);

                // STILLSUIT WATER TANK WITH TOOLTIP
                drawStillsuitWaterTank(guiGraphics, waterStored, capacity, mouseX, mouseY);

                // LAYER TANK ON TOP FOR CORRECT RENDERING
                final int waterTankX = leftPos + 45;
                final int waterTankY = topPos + 97;
                guiGraphics.blit(PIPES,
                        waterTankX, waterTankY,
                        2*pipeWidth + filterWidth + longPipeWidth, 0,
                        waterTankWidth, waterTankHeight,
                        spriteWidth, spriteHeight);




                // BODY SWEAT TO STILLSUIT WATER PROCESS + TOOLTIP
                int total = (DunedConfig.SWEAT_PROCESS_TIME.get() - StillsuitUtils.getTotalTimeReduction(player)) * 20; // convert to ticks
                int current = thirstData.getStillsuitProcess().getSweatProcessTicks(); // IN TICKS
                float progress = (float)current / (float)total * 100;
                progress = GeneralUtils.capInside(0, progress, 100); // 0 - 100 %

                drawSweatToWaterProcess(guiGraphics, progress, mouseX, mouseY);


                // STILLSUIT WATER TO BODY WATER
                boolean drinking = thirstData.getStillsuitProcess().drinking;
                if (drinking) {
                    total = DunedConfig.STILLSUIT_DRINK_TIME.get() * 20;
                    current = thirstData.getStillsuitProcess().getDrinkingTicks(); // IN TICKS
                    progress = (float) current / (float) total * 100;
                    progress = GeneralUtils.capInside(0, progress, 100); // 0 - 100 %

                    drawStillsuitToBodyWater(guiGraphics, progress);
                }




                // DRINK BUTTON
                if (drinkButton != null) {
                    drinkButton.active = (waterStored >= 500 && thirstLevel < 20 && !drinking);
                    if (drinkButton.isHovered() && !drinkButton.isActive()) {
                        if (waterStored < 500) {
                            guiGraphics.renderTooltip(this.font, Component.translatable("screen.duned.stillsuit_diagnostic.drink_error1").withStyle(ChatFormatting.RED), mouseX, mouseY);
                        } else if (thirstLevel >= 20) {
                            guiGraphics.renderTooltip(this.font, Component.translatable("screen.duned.stillsuit_diagnostic.drink_error2").withStyle(ChatFormatting.RED), mouseX, mouseY);
                        }else if (drinking) {
                            guiGraphics.renderTooltip(this.font, Component.translatable("screen.duned.stillsuit_diagnostic.drinking").withStyle(ChatFormatting.GREEN), mouseX, mouseY);
                        }
                    }
                }

                // STATS PANEL
                if (isStatsOpen) statsPanel.render(guiGraphics, mouseX, mouseY, partialTick);
            }
        });
        guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    // bullshit code
    private void drawStillsuitWaterTank(GuiGraphics guiGraphics, int waterStored, int capacity, int mouseX, int mouseY) {
        final int fluidX = leftPos + 45;
        final int fluidY = topPos + 97;

        float fillRatio = (float)waterStored / (float)capacity; // 0.0-1.0
        fillRatio = GeneralUtils.capInside(0.0f, fillRatio, 1.0f);
        int filledWidth = (int) (waterTankWidth * fillRatio);
        if (filledWidth <= 0) return;

        assert this.minecraft != null;
        IClientFluidTypeExtensions fluidProps = IClientFluidTypeExtensions.of(Fluids.WATER);
        TextureAtlasSprite sprite = this.minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(fluidProps.getStillTexture());

        // Use POSITION_TEX shader
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);

        // Set a more aqua-ish water color
        GuiUtils.setHexColor(guiGraphics, 0x84e2ff);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        // Draw with Tesselator
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuilder();
        Matrix4f matrix = guiGraphics.pose().last().pose();

        // Use POSITION_TEX format
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);

        int xOffset = 0;
        while (xOffset < filledWidth) {
            int segWidth = Math.min(16, filledWidth - xOffset);

            int yOffset = 0;
            while (yOffset < waterTankHeight) {
                int segHeight = Math.min(16, waterTankHeight - yOffset);

                float u0 = sprite.getU(0);
                float u1 = sprite.getU(segWidth);
                float v0 = sprite.getV(0);
                float v1 = sprite.getV(segHeight);

                float x1 = fluidX + xOffset;
                float x2 = fluidX + xOffset + segWidth;
                float y1 = fluidY + yOffset;
                float y2 = fluidY + yOffset + segHeight;

                buffer.vertex(matrix, x1, y2, 0).uv(u0, v1).endVertex();
                buffer.vertex(matrix, x2, y2, 0).uv(u1, v1).endVertex();
                buffer.vertex(matrix, x2, y1, 0).uv(u1, v0).endVertex();
                buffer.vertex(matrix, x1, y1, 0).uv(u0, v0).endVertex();

                yOffset += 16;
            }
            xOffset += 16;
        }

        tesselator.end();
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f); // Reset color
        RenderSystem.disableBlend();

        // FLUID TOOLTIP
        if (waterStored <= 0) return;
        if (mouseX >= fluidX && mouseX <= fluidX + filledWidth &&
            mouseY >= fluidY && mouseY <= fluidY + waterTankHeight) {

            Component tooltip = Component.literal(waterStored + "/" + capacity + " mB").withStyle(ChatFormatting.AQUA);
            guiGraphics.renderTooltip(this.font, tooltip, mouseX, mouseY);
        }
    }

    private void drawSweatToWaterProcess(GuiGraphics guiGraphics, float progress, int mouseX, int mouseY) {
        int sweatPipeX = leftPos + 35;
        int sweatPipeY = topPos + 48;
        int filterX = leftPos + 33;
        int filterY = topPos + 72;
        int waterPipeX = leftPos + 35;
        int waterPipeY = topPos + 82;

        if (progress <= 10) { // 0-10% SWEAT PIPE
            float localProgress = progress / 10.0f; // 0.0-1.0
            int filledHeight = (int) (pipeHeight * localProgress);
            if (filledHeight > 0) {
                guiGraphics.blit(PIPES,
                        sweatPipeX, sweatPipeY,
                        0, 0,
                        pipeWidth, filledHeight,
                        spriteWidth, spriteHeight);
            }
        }else if (progress <= 20) { // 10-20% TRANSITION TO FILTER (+ FULL SWEAT PIPE)
            float localProgress = (progress - 10) / 10.0f;

            // FULL SWEAT PIPE
            guiGraphics.blit(PIPES,
                    sweatPipeX, sweatPipeY,
                    0, 0,
                    pipeWidth, pipeHeight,
                    spriteWidth, spriteHeight);

            // FILTER (WHITE TO YELLOW)
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            GuiUtils.setInterpolatedColor(guiGraphics, 0xFFFFFF, 0xF8FF77, localProgress);

            guiGraphics.blit(PIPES,
                    filterX, filterY,
                    2*pipeWidth, 0,
                    filterWidth, filterHeight,
                    spriteWidth, spriteHeight);

            guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
            RenderSystem.disableBlend();

        }else if (progress <= 80){ // 20-80% FILTER (+ FULL SWEAT PIPE)
            float localProgress = (progress - 20) / 60.0f;

            // FULL SWEAT PIPE
            guiGraphics.blit(PIPES,
                    sweatPipeX, sweatPipeY,
                    0, 0,
                    pipeWidth, pipeHeight,
                    spriteWidth, spriteHeight);

            // FILTER (YELLOW TO BLUE)
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            GuiUtils.setInterpolatedColor(guiGraphics, 0xF8FF77, 0x8DCBDC, localProgress);

            guiGraphics.blit(PIPES,
                    filterX, filterY,
                    2*pipeWidth, 0,
                    filterWidth, filterHeight,
                    spriteWidth, spriteHeight);

            guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
            RenderSystem.disableBlend();
        }else if (progress <= 90){ // 80-90% WATER PIPE (+ FILTER - FULL SWEAT PIPE)
            float localProgress = (progress - 80) / 10.0f;

            // "REMOVE" SWEAT PIPE SMOOTHLY
            int sweatFilledHeight = (int) (pipeHeight * (1.0f - localProgress)); // reverse
            int sweatPipeOffset = pipeHeight - sweatFilledHeight;
            if (sweatFilledHeight > 0) {
                guiGraphics.blit(PIPES,
                        sweatPipeX, sweatPipeY + sweatPipeOffset,
                        0, sweatPipeOffset,
                        pipeWidth, sweatFilledHeight,
                        spriteWidth, spriteHeight);
            }

            // FILTER
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            GuiUtils.setHexColor(guiGraphics, 0x8DCBDC);

            guiGraphics.blit(PIPES,
                    filterX, filterY,
                    2*pipeWidth, 0,
                    filterWidth, filterHeight,
                    spriteWidth, spriteHeight);

            guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
            RenderSystem.disableBlend();

            // WATER PIPE
            int waterFilledHeight = (int) (pipeHeight * localProgress);
            if (waterFilledHeight > 0) {
                guiGraphics.blit(PIPES,
                        waterPipeX, waterPipeY,
                        pipeWidth, 0,
                        pipeWidth, waterFilledHeight,
                        spriteWidth, spriteHeight);
            }
        }else{ // 90-100 // "REMOVE" WATER PIPE AND FILTER SMOOTHLY
            // WATER PIPE
            float localProgress = (progress - 90) / 10.0f;
            int waterFilledHeight = (int) (pipeHeight * (1.0f - localProgress)); // reverse
            int waterPipeOffset = pipeHeight - waterFilledHeight;
            if (waterFilledHeight > 0) {
                guiGraphics.blit(PIPES,
                        waterPipeX, waterPipeY + waterPipeOffset,
                        pipeWidth, waterPipeOffset,
                        pipeWidth, waterFilledHeight,
                        spriteWidth, spriteHeight);
            }

            // FILTER (BLUE TO WHITE)
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            GuiUtils.setInterpolatedColor(guiGraphics, 0x8DCBDC, 0xFFFFFF, localProgress);

            guiGraphics.blit(PIPES,
                    filterX, filterY,
                    2*pipeWidth, 0,
                    filterWidth, filterHeight,
                    spriteWidth, spriteHeight);

            guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
            RenderSystem.disableBlend();
        }

        // FILTER TOOLTIP
        if (mouseX >= filterX - 2 && mouseX <= filterX - 2 + filterWidth + 4 &&
                mouseY >= filterY - 2 && mouseY <= filterY - 2 + filterHeight + 4) {

            if (progress == 0){
                Component tooltip = Component.literal("Inactive").withStyle(ChatFormatting.GRAY);
                guiGraphics.renderTooltip(this.font, tooltip, mouseX, mouseY);
                return;
            }

            Style style;
            if (progress <= 20){
                style = Style.EMPTY.withColor(TextColor.fromRgb(0xF8FF77));
            }else if (progress <= 80){
                style = GuiUtils.interpolateColorStyles(0xF8FF77, 0x8DCBDC, (progress - 20.0f) / 60.0f);
            }else{
                style = Style.EMPTY.withColor(TextColor.fromRgb(0x8DCBDC));
            }

            Component tooltip = Component.literal((int)progress + "%").withStyle(style);
            guiGraphics.renderTooltip(this.font, tooltip, mouseX, mouseY);
        }
    }

    private void drawStillsuitToBodyWater(GuiGraphics guiGraphics, float progress){
        int longWaterPipeX = leftPos + 132;
        int longWaterPipeY = topPos + 48;

        if (progress <= 50){ // 0-50% MAKE IT FULL
            float localProgress = progress / 50.0f;
            int waterFilledHeight = (int) (longPipeHeight * localProgress);
            int waterPipeOffset = longPipeHeight - waterFilledHeight;
            if (waterFilledHeight > 0) {
                guiGraphics.blit(PIPES,
                        longWaterPipeX, longWaterPipeY + waterPipeOffset,
                        2*pipeWidth + filterWidth, waterPipeOffset,
                        longPipeWidth, waterFilledHeight,
                        spriteWidth, spriteHeight);
            }
        }else{ // 50-100% START REMOVING
            float localProgress = (progress - 50) / 50.0f;
            int waterFilledHeight = (int) (longPipeHeight * (1.0f - localProgress));
            if (waterFilledHeight > 0) {
                guiGraphics.blit(PIPES,
                        longWaterPipeX, longWaterPipeY,
                        2*pipeWidth + filterWidth, 0,
                        longPipeWidth, waterFilledHeight,
                        spriteWidth, spriteHeight);
            }
        }
    }

    private void displayStats(GuiGraphics guiGraphics, int current, int total, int waterStored, int capacity) {
        GuiUtils.drawCenteredStringNoShadow(guiGraphics, this.font, "Stats:", this.width / 2, this.topPos + 135, 0x000000);
        GuiUtils.drawCenteredStringNoShadow(guiGraphics, this.font, "Process: " + current / 20 + "s / " + total / 20 + "s", this.width / 2, this.topPos + 145, 0x000000);
        GuiUtils.drawCenteredStringNoShadow(guiGraphics, this.font, "Capacity: " + waterStored + "mL / " + capacity + "mL", this.width / 2, this.topPos + 155, 0x000000);
    }


    @Override
    public void onClose() {
        ModMessages.sendToServer(new StillsuitScreenViewPacket(false)); // Stop sending packets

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








    // STATS PANEL
    private void toggleStatsPanel(){
        isStatsOpen = !isStatsOpen;
        this.init(); // restart with correct (leftPos) calculations
    }
    public class StatsPanel{
        private final StillsuitScreen parent;
        private int leftPos, topPos;

        public StatsPanel(StillsuitScreen parent){
            this.parent = parent;
        }

        public void init(int leftPos, int topPos){
            this.leftPos = leftPos;
            this.topPos = topPos;
        }

        public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick){
            // BACKGROUND
            RenderSystem.setShaderTexture(0, STATS_BACKGROUND);
            guiGraphics.blit(STATS_BACKGROUND, this.leftPos, this.topPos, 0, 0, statsBackgroundWidth, statsBackgroundHeight, statsBackgroundWidth, statsBackgroundHeight);

            // TITLE
            int middleX = this.leftPos + statsBackgroundWidth / 2;
            GuiUtils.drawCenteredStringWithLabel(guiGraphics, parent.font, Component.translatable("screen.duned.stillsuit_diagnostic.stats"), GuiUtils.TitleLabel, middleX, this.topPos + 12, 0, 0, 0, 0, 0x000000);

        }
    }
}
