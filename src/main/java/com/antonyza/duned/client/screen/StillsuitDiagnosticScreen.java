package com.antonyza.duned.client.screen;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.capabilities.ModCapabilities;
import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.network.StillsuitActionPacket;
import com.antonyza.duned.network.ModMessages;
import com.antonyza.duned.stillsuit.StillsuitPlayer;
import com.antonyza.duned.thirst.StillsuitProcess;
import com.antonyza.duned.thirst.ThirstData;
import com.antonyza.duned.util.GeneralUtils;
import com.antonyza.duned.util.GuiUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

public class StillsuitDiagnosticScreen extends Screen {

    // TEXTURES
    public static ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/screen/stillsuit_diagnostic.png");
    public static int TEXTURE_WIDTH = 512;
    public static int TEXTURE_HEIGHT = 512;
    public enum Sprite {
        MAIN_GUI(0, 0, 176, 176),
        STATS_GUI(176, 0, 100, 176),
        STATS_BUTTON(276, 0, 16, 16),
        MAIN_BUTTON(276, 32, 10, 10),
        FILTER(18, 176, 9, 7),
        FILTER_SWEAT_PIPE(0, 176, 9, 21),
        FILTER_WATER_PIPE(9, 176, 9, 21),
        DRINK_WATER_PIPE(27, 176, 8, 55),
        WATER_TANK_OVERLAY(35, 176, 86, 9);


        public final int u, v, width, height;
        Sprite(int u, int v, int width, int height) {
            this.u = u;
            this.v = v;
            this.width = width;
            this.height = height;
        }
    }
    public static void drawSprite(GuiGraphics guiGraphics, Sprite sprite, int x, int y){
        guiGraphics.blit(TEXTURE, x, y, sprite.u, sprite.v, sprite.width, sprite.height, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }
    public static void drawSpritePartialVertical(GuiGraphics guiGraphics, Sprite sprite, int x, int y, float fillRatio, boolean fillFromBottom){
        int filledHeight = (int) (sprite.height * fillRatio);
        if (filledHeight <= 0) return;

        if (fillFromBottom){
            int yOffset = sprite.height - filledHeight;
            guiGraphics.blit(TEXTURE, x, y + yOffset, sprite.u, sprite.v + yOffset, sprite.width, filledHeight, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        }else{
            guiGraphics.blit(TEXTURE, x, y, sprite.u, sprite.v, sprite.width, filledHeight, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        }
    }







    private int leftPos, topPos;

    private final Screen parentScreen;
    private Button backButton;
    private Button drinkButton;
    private PauseButton pauseButton;
    private StillsuitDiagnosticStatsButton statsButton;

    private final StatsPanel statsPanel = new StatsPanel(this);
    private boolean isStatsOpen = false;

    private boolean sendingPackets = false;

    public StillsuitDiagnosticScreen(Screen parent) {
        super(Component.translatable("screen.duned.stillsuit_diagnostic.title"));
        this.parentScreen = parent;
    }

    @Override
    protected void init() {
        this.clearWidgets();
        super.init();

        // stop any item usage when opening from keybind
        assert this.minecraft != null;
        assert this.minecraft.player != null;
        if (this.minecraft.player.isUsingItem()){
            assert this.minecraft.gameMode != null;
            this.minecraft.gameMode.releaseUsingItem(this.minecraft.player);
        }
        this.minecraft.options.keyUse.setDown(false);
        this.minecraft.options.keyAttack.setDown(false);


        this.leftPos = (this.width - Sprite.MAIN_GUI.width) / 2;
        this.topPos = (this.height - Sprite.MAIN_GUI.height) / 2;

        // Stats panel
        if (isStatsOpen){
            this.statsPanel.init(this.leftPos - Sprite.STATS_GUI.width / 2 - 1, this.topPos);
            this.leftPos += Sprite.STATS_GUI.width / 2 + 1; // recalculate
            // total 2 pixels padding
        }

        // Stats button
        statsButton = new StillsuitDiagnosticStatsButton(this.leftPos + 3, this.topPos + 157, (button) -> toggleStatsPanel(), () -> this.isStatsOpen);
        this.addRenderableWidget(statsButton);

        // Back button
        backButton = Button.builder(Component.translatable("screen.duned.stillsuit_diagnostic.back"), (button) -> this.onClose())
                .bounds(this.leftPos + Sprite.MAIN_GUI.width - 45, this.topPos + 150, 30, 15)
                .build();
        this.addRenderableWidget(backButton);

        // Drink button
        drinkButton = Button.builder(Component.translatable("screen.duned.stillsuit_diagnostic.drink"), (button) -> {
            ModMessages.sendToServer(new StillsuitActionPacket(StillsuitActionPacket.Action.DRINK, true));
            button.setFocused(false);
            this.setFocused(null);
                })
                .bounds(this.leftPos + Sprite.MAIN_GUI.width / 2 - 15, this.topPos + 130, 30, 15)
                .build();
        this.addRenderableWidget(drinkButton);

        // Pause button
        pauseButton = new PauseButton(this.leftPos + 15, this.topPos + 69, (button) -> {
            assert this.minecraft != null;
            Player player = this.minecraft.player;
            if (player == null) return;

            player.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(thirst -> {
                if (thirst instanceof ThirstData thirstData){
                    StillsuitProcess stillsuitProcess = thirstData.getStillsuitProcess();

                    boolean isPaused = (stillsuitProcess.getSweatProcessStatus() == StillsuitProcess.Status.PAUSED);
                    ModMessages.sendToServer(new StillsuitActionPacket(StillsuitActionPacket.Action.PAUSE, !isPaused)); // reverse pause
                }
            });
        }, () -> {
            assert this.minecraft != null;
            Player player = this.minecraft.player;
            if (player == null) return false;

            return player.getCapability(ModCapabilities.PLAYER_THIRST).map(thirst -> {
                if (thirst instanceof ThirstData thirstData){
                    return thirstData.getStillsuitProcess().getSweatProcessStatus() == StillsuitProcess.Status.PAUSED;
                }
                return false;
            }).orElse(false);
        });
        this.addRenderableWidget(pauseButton);



        // Start sending packets to client for stillsuit data when open only (once during initial init)
        if (!sendingPackets) {
            sendingPackets = true;
            ModMessages.sendToServer(new StillsuitActionPacket(StillsuitActionPacket.Action.VIEW_SCREEN, true));
        }
    }









    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // BACKGROUND
        this.renderBackground(guiGraphics);
        drawSprite(guiGraphics, Sprite.MAIN_GUI, this.leftPos, this.topPos);


        // TITLE
        int middleX = this.leftPos + Sprite.MAIN_GUI.width / 2;
        GuiUtils.drawCenteredStringWithLabel(guiGraphics, this.font, this.title, GuiUtils.Label.TITLE_LABEL, middleX, this.topPos + 12, 0, 0, 0, 0, 0x000000);


        // ENSURE THAT PLAYER IS WEARING STILLSUIT ARMOR
        assert this.minecraft != null;
        Player player = this.minecraft.player;
        if (player == null || !StillsuitPlayer.of(player).isWearingAnyStillsuitArmor()) {
            GuiUtils.drawCenteredStringWithLabel(guiGraphics, this.font, Component.translatable("screen.duned.stillsuit_diagnostic.error"), GuiUtils.Label.TITLE_LABEL, middleX, this.topPos + 30, 0, 0, 0, 0, 0xB71C1C);
            guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
            return;
        }

        // WEARING
        StillsuitPlayer sPlayer = StillsuitPlayer.of(player);
        player.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(thirst -> {
            if (thirst instanceof ThirstData thirstData) {
                int thirstLevel = thirstData.getThirstLevel();
                int sweatLevel = thirstData.getSweatLevel();

                StillsuitPlayer.Stats totalStats = sPlayer.getTotalStats();
                int capacity = totalStats.capacity();
                int waterStored = totalStats.waterStored();

                // LABELS
                GuiUtils.drawCenteredStringWithLabel(guiGraphics, this.font, Component.translatable("screen.duned.stillsuit_diagnostic.body"), GuiUtils.Label.TITLE_LABEL, middleX, this.topPos + 30, 0, 0, 0, 0, 0x000000);
                GuiUtils.drawCenteredThirstAndSweatBars(guiGraphics, thirstLevel, sweatLevel, middleX, this.topPos + 45);
                GuiUtils.drawCenteredStringWithLabel(guiGraphics, this.font, Component.translatable("screen.duned.stillsuit_diagnostic.stillsuit_water"), GuiUtils.Label.TITLE_LABEL, middleX, this.topPos + 121, 0, 0, 0, 0, 0x000000);

                // STILLSUIT WATER WITH TOOLTIP
                if (waterStored > 0) {
                    drawStillsuitWaterTank(guiGraphics, waterStored, capacity, mouseX, mouseY);

                    // LAYER TANK ON TOP FOR CORRECT RENDERING
                    final int waterTankX = leftPos + 45;
                    final int waterTankY = topPos + 97;
                    drawSprite(guiGraphics, Sprite.WATER_TANK_OVERLAY, waterTankX, waterTankY);
                }

                // BODY SWEAT TO STILLSUIT WATER PROCESS + TOOLTIP
                StillsuitProcess.Status sweatProcessStatus = thirstData.getStillsuitProcess().getSweatProcessStatus();
                if (sweatProcessStatus != StillsuitProcess.Status.INACTIVE) { // Show when not inactive
                    int total = (DunedConfig.SWEAT_PROCESS_TIME.get() - totalStats.timeReduction()) * 20; // convert to ticks
                    if (total == 0) total = 1;
                    int current = thirstData.getStillsuitProcess().getSweatProcessTicks(); // IN TICKS
                    float progress = (float) current / (float) total * 100;
                    progress = GeneralUtils.clamp(0, progress, 100); // 0 - 100 %

                    drawSweatToWaterProcess(guiGraphics, progress, mouseX, mouseY);
                }


                // STILLSUIT WATER TO BODY WATER
                boolean drinking = thirstData.getStillsuitProcess().isDrinking();
                if (drinking) {
                    int total = DunedConfig.STILLSUIT_DRINK_TIME.get() * 20; // IN TICKS
                    if (total == 0) total = 1;
                    int current = thirstData.getStillsuitProcess().getDrinkingTicks(); // IN TICKS
                    float progress = (float) current / (float) total * 100;
                    progress = GeneralUtils.clamp(0, progress, 100); // 0 - 100 %

                    drawStillsuitToBodyWater(guiGraphics, progress);
                }




                // DRINK BUTTON
                if (drinkButton != null) {
                    drinkButton.active = (thirstData.getStillsuitProcess().canDrink(player) && !drinking);
                    if (drinkButton.isHovered() && !drinkButton.isActive()) {
                        if (drinking){
                            guiGraphics.renderTooltip(this.font, Component.translatable("screen.duned.stillsuit_diagnostic.drinking").withStyle(ChatFormatting.GREEN), mouseX, mouseY);
                        }else if (waterStored < 500) {
                            guiGraphics.renderTooltip(this.font, Component.translatable("screen.duned.stillsuit_diagnostic.drink_error1").withStyle(ChatFormatting.DARK_RED), mouseX, mouseY);
                        }else if (thirstLevel >= 20) {
                            guiGraphics.renderTooltip(this.font, Component.translatable("screen.duned.stillsuit_diagnostic.drink_error2").withStyle(ChatFormatting.DARK_RED), mouseX, mouseY);
                        }
                    }

                    if (drinkButton.isFocused()) { // Remove focus after clicking
                        drinkButton.setFocused(false);
                    }
                }

                // PAUSE BUTTON
                if (pauseButton != null) {
                    pauseButton.active = (sweatProcessStatus != StillsuitProcess.Status.INACTIVE);
                    if (pauseButton.isFocused()) { // Remove focus after clicking
                        pauseButton.setFocused(false);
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
        fillRatio = GeneralUtils.clamp(0.0f, fillRatio, 1.0f);
        int filledWidth = (int) (Sprite.WATER_TANK_OVERLAY.width * fillRatio);
        if (filledWidth <= 0) return;

        assert this.minecraft != null;
        IClientFluidTypeExtensions fluidProps = IClientFluidTypeExtensions.of(Fluids.WATER);
        TextureAtlasSprite sprite = this.minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(fluidProps.getStillTexture());

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);

        GuiUtils.setHexColor(guiGraphics, 0x84e2ff);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuilder();
        Matrix4f matrix = guiGraphics.pose().last().pose();

        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);

        int xOffset = 0;
        while (xOffset < filledWidth) {
            int segWidth = Math.min(16, filledWidth - xOffset);

            int yOffset = 0;
            while (yOffset < Sprite.WATER_TANK_OVERLAY.height) {
                int segHeight = Math.min(16, Sprite.WATER_TANK_OVERLAY.height - yOffset);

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
            mouseY >= fluidY && mouseY <= fluidY + Sprite.WATER_TANK_OVERLAY.height) {

            Component tooltip = Component.literal(waterStored + "/" + capacity + " mB").withStyle(ChatFormatting.DARK_AQUA);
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

            // SWEAT PIPE
            drawSpritePartialVertical(guiGraphics, Sprite.FILTER_SWEAT_PIPE, sweatPipeX, sweatPipeY, localProgress, false);

        }else if (progress <= 20) { // 10-20% TRANSITION TO FILTER (+ FULL SWEAT PIPE)
            float localProgress = (progress - 10) / 10.0f;

            // FULL SWEAT PIPE
            drawSprite(guiGraphics, Sprite.FILTER_SWEAT_PIPE, sweatPipeX, sweatPipeY);

            // FILTER (WHITE TO YELLOW)
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            GuiUtils.setInterpolatedColor(guiGraphics, 0xFFFFFF, 0xF8FF77, localProgress);

            drawSprite(guiGraphics, Sprite.FILTER, filterX, filterY);

            guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
            RenderSystem.disableBlend();

        }else if (progress <= 80){ // 20-80% FILTER (+ FULL SWEAT PIPE)
            float localProgress = (progress - 20) / 60.0f;

            // FULL SWEAT PIPE
            drawSprite(guiGraphics, Sprite.FILTER_SWEAT_PIPE, sweatPipeX, sweatPipeY);

            // FILTER (YELLOW TO BLUE)
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            GuiUtils.setInterpolatedColor(guiGraphics, 0xF8FF77, 0x8DCBDC, localProgress);

            drawSprite(guiGraphics, Sprite.FILTER, filterX, filterY);

            guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
            RenderSystem.disableBlend();

        }else if (progress <= 90){ // 80-90% WATER PIPE (+ FILTER - FULL SWEAT PIPE)
            float localProgress = (progress - 80) / 10.0f;

            // "REMOVE" SWEAT PIPE SMOOTHLY
            drawSpritePartialVertical(guiGraphics, Sprite.FILTER_SWEAT_PIPE, sweatPipeX, sweatPipeY, 1.0F - localProgress, true);

            // FILTER
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            GuiUtils.setHexColor(guiGraphics, 0x8DCBDC);

            drawSprite(guiGraphics, Sprite.FILTER, filterX, filterY);

            guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
            RenderSystem.disableBlend();

            // WATER PIPE
            drawSpritePartialVertical(guiGraphics, Sprite.FILTER_WATER_PIPE, waterPipeX, waterPipeY, localProgress, false);

        }else{ // 90-100 // "REMOVE" WATER PIPE AND FILTER SMOOTHLY
            float localProgress = (progress - 90) / 10.0f;

            // WATER PIPE
            drawSpritePartialVertical(guiGraphics, Sprite.FILTER_WATER_PIPE, waterPipeX, waterPipeY, 1.0f - localProgress, true);


            // FILTER (BLUE TO WHITE)
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            GuiUtils.setInterpolatedColor(guiGraphics, 0x8DCBDC, 0xFFFFFF, localProgress);

            drawSprite(guiGraphics, Sprite.FILTER, filterX, filterY);

            guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
            RenderSystem.disableBlend();
        }

        // FILTER TOOLTIP
        if (mouseX >= filterX - 2 && mouseX <= filterX - 2 + Sprite.FILTER.width + 4 &&
                mouseY >= filterY - 2 && mouseY <= filterY - 2 + Sprite.FILTER.height + 4) {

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
        int drinkWaterPipeX = leftPos + 132;
        int drinkWaterPipeY = topPos + 48;

        if (progress <= 50){ // 0-50% MAKE IT FULL
            float localProgress = progress / 50.0f;

            drawSpritePartialVertical(guiGraphics, Sprite.DRINK_WATER_PIPE, drinkWaterPipeX, drinkWaterPipeY, localProgress, true);
        }else{ // 50-100% START REMOVING
            float localProgress = (progress - 50) / 50.0f;

            drawSpritePartialVertical(guiGraphics, Sprite.DRINK_WATER_PIPE, drinkWaterPipeX, drinkWaterPipeY, 1.0f - localProgress, false);
        }
    }










    @Override
    public void onClose() {
        ModMessages.sendToServer(new StillsuitActionPacket(StillsuitActionPacket.Action.VIEW_SCREEN, false)); // Stop sending packets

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
    public static class StatsPanel{
        private final StillsuitDiagnosticScreen parent;
        private int leftPos, topPos;

        public StatsPanel(StillsuitDiagnosticScreen parent){
            this.parent = parent;
        }

        public void init(int leftPos, int topPos){
            this.leftPos = leftPos;
            this.topPos = topPos;
        }

        public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick){
            // BACKGROUND
            drawSprite(guiGraphics, Sprite.STATS_GUI, this.leftPos, this.topPos);

            assert parent.minecraft != null;
            Player player = parent.minecraft.player;
            if (player == null || !StillsuitPlayer.of(player).isWearingAnyStillsuitArmor()) {
                return;
            }

            StillsuitPlayer sPlayer = StillsuitPlayer.of(player);
            player.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(thirst -> {
                if (thirst instanceof ThirstData thirstData) {
                    // STATS
                    int middleX = this.leftPos + Sprite.STATS_GUI.width / 2;
                    GuiUtils.drawCenteredStringWithLabel(guiGraphics, parent.font, Component.translatable("screen.duned.stillsuit_diagnostic.stats"), GuiUtils.Label.TITLE_LABEL, middleX, this.topPos + 12, 0, 0, 0, 0, 0x000000);

                    StillsuitPlayer.Stats totalStats = sPlayer.getTotalStats();

                    int retentionPercentage = totalStats.retentionPercentage();
                    Component retentionText = Component.literal(retentionPercentage + "%").withStyle(ChatFormatting.AQUA);
                    GuiUtils.drawCenteredScaledString(guiGraphics, parent.font, Component.literal("Retention Percentage:").withStyle(ChatFormatting.BLACK), middleX, this.topPos + 27,0.8f, 0x000000);
                    GuiUtils.drawCenteredStringNoShadow(guiGraphics, parent.font, retentionText, middleX, this.topPos + 27 + parent.font.lineHeight, 0x000000);
                    int bonusQuench = totalStats.bonusQuenchPercentage();
                    if (bonusQuench > 0) {
                        Component quenchText =Component.literal("(+" + bonusQuench + "% Quench)").withStyle(ChatFormatting.BLUE);
                        GuiUtils.drawScaledString(guiGraphics, parent.font, quenchText, middleX + parent.font.width(retentionText)/2 + 1, this.topPos + 25 + parent.font.lineHeight,0.5f, 0x000000);
                    }

                    int defaultRetentionTime = DunedConfig.SWEAT_PROCESS_TIME.get();
                    int retentionTimeReduction = totalStats.timeReduction();
                    int retentionTime = defaultRetentionTime - retentionTimeReduction;
                    GuiUtils.drawCenteredScaledString(guiGraphics, parent.font, Component.literal("Retention Time:").withStyle(ChatFormatting.BLACK), middleX, this.topPos + 45,0.8f, 0x000000);
                    GuiUtils.drawCenteredStringNoShadow(guiGraphics, parent.font, Component.literal(retentionTime + "s (from " + defaultRetentionTime + "s)").withStyle(ChatFormatting.YELLOW), middleX, this.topPos + 45 + parent.font.lineHeight, 0x000000);


                    int waterStored = totalStats.waterStored();
                    int capacity = totalStats.capacity();
                    GuiUtils.drawCenteredScaledString(guiGraphics, parent.font, Component.literal("Water Stored:").withStyle(ChatFormatting.BLACK), middleX, this.topPos + 63,0.8f, 0x000000);
                    GuiUtils.drawCenteredStringNoShadow(guiGraphics, parent.font, Component.literal(waterStored + "/" + capacity + " mB").withStyle(ChatFormatting.DARK_AQUA), middleX, this.topPos + 63 + parent.font.lineHeight, 0x000000);


                    // SWEAT (RETENTION) PROCESS
                    GuiUtils.drawCenteredLinesWithLabel(guiGraphics, parent.font, Component.literal("Retention\nProcess"), GuiUtils.Label.TITLE_LABEL, middleX, this.topPos + 93, 0, 0, 0, 0, 0x000000);

                    StillsuitProcess.Status sweatProcessStatus = thirstData.getStillsuitProcess().getSweatProcessStatus();
                    Component processStatus;
                    if (sweatProcessStatus == StillsuitProcess.Status.ACTIVE) {
                        processStatus = Component.literal("PROCESSING").withStyle(ChatFormatting.GREEN);
                    }else if (sweatProcessStatus == StillsuitProcess.Status.PAUSED){
                        processStatus = Component.literal("PAUSED").withStyle(ChatFormatting.DARK_GRAY);
                    }else if (thirstData.getSweatLevel() <= 0){ // inactive from here on
                        processStatus = Component.literal("NO SWEAT FOUND").withStyle(ChatFormatting.DARK_RED);
                    }else if (sPlayer.isWaterTankFull()) {
                        processStatus = Component.literal("WATER TANK FULL").withStyle(ChatFormatting.DARK_RED);
                    }else{
                        processStatus = Component.literal("INACTIVE").withStyle(ChatFormatting.DARK_RED);
                    }
                    GuiUtils.drawCenteredScaledString(guiGraphics, parent.font, Component.literal("Status:").withStyle(ChatFormatting.BLACK), middleX, this.topPos + 114,1.0f, 0x000000);
                    GuiUtils.drawCenteredStringNoShadow(guiGraphics, parent.font, processStatus, middleX, this.topPos + 114 + parent.font.lineHeight, 0x000000);

                    if (sweatProcessStatus != StillsuitProcess.Status.INACTIVE) {
                        int sweatProcessTicks = thirstData.getStillsuitProcess().getSweatProcessTicks(); // IN TICKS
                        int totalSweatProcessTicks = DunedConfig.SWEAT_PROCESS_TIME.get() * 20 - retentionTimeReduction * 20; // IN TICKS
                        if (totalSweatProcessTicks == 0) totalSweatProcessTicks = 1;
                        int progress = (int) ((float)sweatProcessTicks / (float)totalSweatProcessTicks * 100);
                        GuiUtils.drawCenteredScaledString(guiGraphics, parent.font, Component.literal("Progress:").withStyle(ChatFormatting.BLACK), middleX, this.topPos + 133,1.0f, 0x000000);
                        GuiUtils.drawCenteredStringNoShadow(guiGraphics, parent.font, Component.literal((int)((float)sweatProcessTicks/20.0f) + "s/" + (int)((float)totalSweatProcessTicks/20.0f) + "s" + " (" + progress + "%)").withStyle(ChatFormatting.YELLOW), middleX, this.topPos + 133 + parent.font.lineHeight, 0x000000);
                    }


                    // SWEAT EVAPORATION
                    int sweatEvaporationTicks = thirstData.getSweatEvaporationTicks(); // IN TICKS
                    int defaultSweatEvaporationTicks = DunedConfig.SWEAT_EVAPORATION_TIME.get() * 20; // IN TICKS
                    if (defaultSweatEvaporationTicks == 0) defaultSweatEvaporationTicks = 1;
                    int progress = (int) ((float)sweatEvaporationTicks / (float)defaultSweatEvaporationTicks * 100);
                    Component evaporationStatus;
                    if (thirstData.willEvaporateSweat(player)){
                        evaporationStatus = Component.literal((int)((float)sweatEvaporationTicks/20.0f) + "s/" + (int)((float)defaultSweatEvaporationTicks/20.0f) + "s" + " (" + progress + "%)").withStyle(ChatFormatting.YELLOW);
                    }else{
                        evaporationStatus = Component.literal("NOT EVAPORATING").withStyle(ChatFormatting.GREEN);
                    }
                    GuiUtils.drawCenteredScaledString(guiGraphics, parent.font, Component.literal("Sweat Evaporation:").withStyle(ChatFormatting.BLACK), middleX, this.topPos + 158,0.9f, 0x000000);
                    GuiUtils.drawCenteredScaledString(guiGraphics, parent.font, evaporationStatus, middleX, this.topPos + 158 + parent.font.lineHeight, 0.9f, 0x000000);


                }
            });
        }
    }
}
