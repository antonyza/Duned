package com.antonyza.duned.features.stillsuit.client.screen.StillsuitDiagnostic;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

import static com.antonyza.duned.features.stillsuit.client.screen.StillsuitDiagnostic.StillsuitDiagnosticScreen.Sprite.ARMOR_BUTTON;

public class StillsuitDiagnosticArmorButton extends ImageButton {
    private final Supplier<Boolean> isArmorOpen; // Live link to stillsuit screen's isArmorOpen

    public StillsuitDiagnosticArmorButton(int x, int y, Button.OnPress onPress, Supplier<Boolean> isArmorOpen) {
        super(x, y,
                ARMOR_BUTTON.width, ARMOR_BUTTON.height,
                ARMOR_BUTTON.u, ARMOR_BUTTON.v,
                ARMOR_BUTTON.height,
                StillsuitDiagnosticScreen.TEXTURE,
                StillsuitDiagnosticScreen.TEXTURE_WIDTH, StillsuitDiagnosticScreen.TEXTURE_HEIGHT,
                onPress,
                Component.translatable("screen.duned.stillsuit_diagnostic.view_armor")
        );

        this.isArmorOpen = isArmorOpen;
    }

    @Override
    public void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        // Position anchor through stillsuit screen

        int yOffset = this.yTexStart;
        if (this.isHoveredOrFocused() || isArmorOpen.get()) {
            yOffset += ARMOR_BUTTON.height;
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
