package com.antonyza.duned.features.stillsuit.client.screen.StillsuitDiagnostic;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import java.util.function.Supplier;

import static com.antonyza.duned.features.stillsuit.client.screen.StillsuitDiagnostic.StillsuitDiagnosticScreen.Sprite.STATS_BUTTON;

public class StillsuitDiagnosticStatsButton extends ImageButton {
    private final Supplier<Boolean> isStatsOpen; // Live link to stillsuit screen's isStatsOpen

    public StillsuitDiagnosticStatsButton(int x, int y, OnPress onPress, Supplier<Boolean> isStatsOpen) {
        super(x, y,
                STATS_BUTTON.width, STATS_BUTTON.height,
                STATS_BUTTON.u, STATS_BUTTON.v,
                STATS_BUTTON.height,
                StillsuitDiagnosticScreen.TEXTURE,
                StillsuitDiagnosticScreen.TEXTURE_WIDTH, StillsuitDiagnosticScreen.TEXTURE_HEIGHT,
                onPress,
                Component.translatable("screen.duned.stillsuit_diagnostic.view_stats")
        );

        this.isStatsOpen = isStatsOpen;
    }

    @Override
    public void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        // Position anchor through stillsuit screen

        int yOffset = this.yTexStart;
        if (this.isHoveredOrFocused() || isStatsOpen.get()) {
            yOffset += STATS_BUTTON.height;
        }
        guiGraphics.blit(StillsuitDiagnosticScreen.TEXTURE,
                this.getX(), this.getY(),
                this.xTexStart, yOffset,
                this.width, this.height,
                StillsuitDiagnosticScreen.TEXTURE_WIDTH, StillsuitDiagnosticScreen.TEXTURE_HEIGHT);

        if (this.isHoveredOrFocused()){
            guiGraphics.renderTooltip(Minecraft.getInstance().font, this.getMessage(), mouseX, mouseY);
        }
    }
}
