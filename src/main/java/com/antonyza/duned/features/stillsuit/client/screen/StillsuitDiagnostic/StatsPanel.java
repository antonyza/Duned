package com.antonyza.duned.features.stillsuit.client.screen.StillsuitDiagnostic;

import com.antonyza.duned.registry.ModCapabilities;
import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.features.stillsuit.StillsuitPlayer;
import com.antonyza.duned.features.stillsuit.StillsuitProcess;
import com.antonyza.duned.features.thirst.ThirstData;
import com.antonyza.duned.features.general.client.GuiUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

import static com.antonyza.duned.features.stillsuit.client.screen.StillsuitDiagnostic.StillsuitDiagnosticScreen.drawSprite;

public class StatsPanel{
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
        drawSprite(guiGraphics, StillsuitDiagnosticScreen.Sprite.STATS_GUI, this.leftPos, this.topPos);

        Player player = parent.getMinecraft().player;
        if (player == null || !StillsuitPlayer.of(player).isWearingAnyStillsuitArmor()) {
            return;
        }

        StillsuitPlayer sPlayer = StillsuitPlayer.of(player);
        player.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(thirst -> {
            if (thirst instanceof ThirstData thirstData) {
                // STATS
                int middleX = this.leftPos + StillsuitDiagnosticScreen.Sprite.STATS_GUI.width / 2;
                GuiUtils.drawCenteredStringWithLabel(guiGraphics, parent.getFont(), Component.translatable("screen.duned.stillsuit_diagnostic.stats"), GuiUtils.Label.TITLE_LABEL, middleX, this.topPos + 12, 0, 0, 0, 0, 0x000000);

                StillsuitPlayer.Stats totalStats = sPlayer.getTotalStats();

                int retentionPercentage = totalStats.retentionPercentage();
                Component retentionText = Component.literal(retentionPercentage + "%").withStyle(ChatFormatting.AQUA);
                GuiUtils.drawCenteredScaledString(guiGraphics, parent.getFont(), Component.literal("Retention Percentage:").withStyle(ChatFormatting.BLACK), middleX, this.topPos + 27,0.8f, 0x000000);
                GuiUtils.drawCenteredStringNoShadow(guiGraphics, parent.getFont(), retentionText, middleX, this.topPos + 27 + parent.getFont().lineHeight, 0x000000);
                int bonusQuench = totalStats.bonusQuenchPercentage();
                if (bonusQuench > 0) {
                    Component quenchText =Component.literal("(+" + bonusQuench + "% Quench)").withStyle(ChatFormatting.BLUE);
                    GuiUtils.drawScaledString(guiGraphics, parent.getFont(), quenchText, middleX + parent.getFont().width(retentionText)/2 + 1, this.topPos + 25 + parent.getFont().lineHeight,0.5f, 0x000000);
                }

                int defaultRetentionTime = DunedConfig.SWEAT_PROCESS_TIME.get();
                int retentionTimeReduction = totalStats.timeReduction();
                int retentionTime = defaultRetentionTime - retentionTimeReduction;
                GuiUtils.drawCenteredScaledString(guiGraphics, parent.getFont(), Component.literal("Retention Time:").withStyle(ChatFormatting.BLACK), middleX, this.topPos + 45,0.8f, 0x000000);
                GuiUtils.drawCenteredStringNoShadow(guiGraphics, parent.getFont(), Component.literal(retentionTime + "s (from " + defaultRetentionTime + "s)").withStyle(ChatFormatting.YELLOW), middleX, this.topPos + 45 + parent.getFont().lineHeight, 0x000000);


                int waterStored = totalStats.waterStored();
                int capacity = totalStats.capacity();
                GuiUtils.drawCenteredScaledString(guiGraphics, parent.getFont(), Component.literal("Water Stored:").withStyle(ChatFormatting.BLACK), middleX, this.topPos + 63,0.8f, 0x000000);
                GuiUtils.drawCenteredStringNoShadow(guiGraphics, parent.getFont(), Component.literal(waterStored + "/" + capacity + " mB").withStyle(ChatFormatting.DARK_AQUA), middleX, this.topPos + 63 + parent.getFont().lineHeight, 0x000000);


                // SWEAT (RETENTION) PROCESS
                GuiUtils.drawCenteredLinesWithLabel(guiGraphics, parent.getFont(), Component.literal("Retention\nProcess"), GuiUtils.Label.TITLE_LABEL, middleX, this.topPos + 93, 0, 0, 0, 0, 0x000000);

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
                GuiUtils.drawCenteredScaledString(guiGraphics, parent.getFont(), Component.literal("Status:").withStyle(ChatFormatting.BLACK), middleX, this.topPos + 114,1.0f, 0x000000);
                GuiUtils.drawCenteredStringNoShadow(guiGraphics, parent.getFont(), processStatus, middleX, this.topPos + 114 + parent.getFont().lineHeight, 0x000000);

                if (sweatProcessStatus != StillsuitProcess.Status.INACTIVE) {
                    int sweatProcessTicks = thirstData.getStillsuitProcess().getSweatProcessTicks(); // IN TICKS
                    int totalSweatProcessTicks = DunedConfig.SWEAT_PROCESS_TIME.get() * 20 - retentionTimeReduction * 20; // IN TICKS
                    if (totalSweatProcessTicks == 0) totalSweatProcessTicks = 1;
                    int progress = (int) ((float)sweatProcessTicks / (float)totalSweatProcessTicks * 100);
                    GuiUtils.drawCenteredScaledString(guiGraphics, parent.getFont(), Component.literal("Progress:").withStyle(ChatFormatting.BLACK), middleX, this.topPos + 133,1.0f, 0x000000);
                    GuiUtils.drawCenteredStringNoShadow(guiGraphics, parent.getFont(), Component.literal((int)((float)sweatProcessTicks/20.0f) + "s/" + (int)((float)totalSweatProcessTicks/20.0f) + "s" + " (" + progress + "%)").withStyle(ChatFormatting.YELLOW), middleX, this.topPos + 133 + parent.getFont().lineHeight, 0x000000);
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
                GuiUtils.drawCenteredScaledString(guiGraphics, parent.getFont(), Component.literal("Sweat Evaporation:").withStyle(ChatFormatting.BLACK), middleX, this.topPos + 158,0.9f, 0x000000);
                GuiUtils.drawCenteredScaledString(guiGraphics, parent.getFont(), evaporationStatus, middleX, this.topPos + 158 + parent.getFont().lineHeight, 0.9f, 0x000000);


            }
        });
    }
}
