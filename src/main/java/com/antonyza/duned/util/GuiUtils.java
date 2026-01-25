package com.antonyza.duned.util;

import com.antonyza.duned.DunedMod;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class GuiUtils {
    // Thirst and sweat bar icons
    public static final ResourceLocation FULL_THIRST = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/thirst/thirst_full.png");
    public static final ResourceLocation HALF_FULL_THIRST = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/thirst/thirst_half_full.png");
    public static final ResourceLocation EMPTY_DROPLET = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/thirst/thirst_empty.png");
    public static final ResourceLocation FULL_SWEAT = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/thirst/sweat_full.png");
    public static final ResourceLocation HALF_FULL_SWEAT = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/thirst/sweat_half_full.png");
    public static final ResourceLocation HALF_SWEAT_THIRST = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/thirst/halfthirst_halfsweat.png");

    public static final ResourceLocation NEGATIVE_FULL_THIRST = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/thirst/negative_thirst_full.png");
    public static final ResourceLocation NEGATIVE_HALF_FULL_THIRST = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/thirst/negative_thirst_half_full.png");
    public static final ResourceLocation NEGATIVE_THIRST_POSITIVE_THIRST = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/thirst/halfthirst_halfnegativethirst.png");
    public static final ResourceLocation HALF_SWEAT_NEGATIVE_THIRST = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/thirst/halfnegativethirst_halfsweat.png");


    // Labels
    public static class Label{
        public final ResourceLocation texture;
        public final int iconWidth;
        public final int iconHeight;
        public final int borderWidth;
        public final int borderHeight;

        private Label(ResourceLocation labelTexture, int iconWidth, int iconHeight, int borderWidth, int borderHeight) {
            this.texture = labelTexture;
            this.iconWidth = iconWidth;
            this.iconHeight = iconHeight;
            this.borderWidth = borderWidth;
            this.borderHeight = borderHeight;
        }
        private Label(ResourceLocation labelTexture) { // Default
            this(labelTexture, 16, 16, 2, 2);
        }
    }
    public static final Label TitleLabel = new Label(ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/screen/title_label.png"));




    public static void drawCenteredStringNoShadow(GuiGraphics guiGraphics, Font font, String string, int x, int y, int color) {
        Component text = Component.literal(string);
        int textWidth = font.width(text);
        int textHeight = font.lineHeight;
        guiGraphics.drawString(font, text, x - (textWidth / 2), y - (textHeight / 2), color, false);
    }
    public static void drawCenteredStringNoShadow(GuiGraphics guiGraphics, Font font, Component text, int x, int y, int color) {
        drawCenteredStringNoShadow(guiGraphics, font, text.getString(), x, y, color);
    }

    public static void drawStringWithLabel(GuiGraphics guiGraphics, Font font, Component text, Label label, int textX, int textY, int labelPaddingX, int labelPaddingY, int labelOffsetX, int labelOffsetY, int color){
        int textWidth = font.width(text);
        int textHeight = font.lineHeight;

        // Calculate where label should start based on text (surround text with label)
        // Width/Height = Border + Padding + Text + Padding + Border
        int padX = 2 + labelPaddingX;
        int padY = 1 + labelPaddingY;
        int labelWidth = textWidth + padX * 2 + label.borderWidth * 2;
        int labelHeight = textHeight + padY * 2 + label.borderHeight * 2;

        int offsetX = labelOffsetX;
        int offsetY = -1 + labelOffsetY;
        int labelX = textX - padX - label.borderWidth + offsetX;
        int labelY = textY - padY - label.borderHeight + offsetY;

        // Draw label
        guiGraphics.blitNineSliced(label.texture,
                labelX, labelY,
                labelWidth, labelHeight,
                label.borderWidth, label.borderHeight,
                label.iconWidth, label.iconHeight,
                0, 0);

        // Draw text inside
        guiGraphics.drawString(font, text, textX, textY, color, false);
    }
    public static void drawStringWithLabel(GuiGraphics guiGraphics, Font font, String string, Label label, int textX, int textY, int labelPaddingX, int labelPaddingY, int labelOffsetX, int labelOffsetY, int color){
        drawStringWithLabel(guiGraphics, font, Component.literal(string), label, textX, textY, labelPaddingX, labelPaddingY, labelOffsetX, labelOffsetY, color);
    }

    public static void drawCenteredStringWithLabel(GuiGraphics guiGraphics, Font font, Component text, Label label, int textX, int textY, int labelPaddingX, int labelPaddingY, int labelOffsetX, int labelOffsetY, int color) {
        int textWidth = font.width(text);
        int textHeight = font.lineHeight;
        drawStringWithLabel(guiGraphics, font, text, label, textX - (textWidth / 2), textY - (textHeight / 2), labelPaddingX, labelPaddingY, labelOffsetX, labelOffsetY, color);
    }
    public static void drawCenteredStringWithLabel(GuiGraphics guiGraphics, Font font, String string, Label label, int x, int y, int labelPaddingX, int labelPaddingY, int labelOffsetX, int labelOffsetY, int color) {
        drawCenteredStringWithLabel(guiGraphics, font, Component.literal(string), label, x, y, labelPaddingX, labelPaddingY, labelOffsetX, labelOffsetY, color);
    }




    // Draw thirst/sweat bars or both

    // Only thirst bar
    // drawInverse draws the bar in inverse (normal (false): EMPTY then WATER, inverse (true): WATER then EMPTY)
    public static void drawThirstBars(GuiGraphics guiGraphics, int thirstLevel, int x, int yPos, boolean drawEmpty, boolean drawInverse){
        drawBars(guiGraphics, thirstLevel, x, yPos, drawEmpty, drawInverse, FULL_THIRST, HALF_FULL_THIRST);
    }
    // Only sweat bar
    // drawInverse draws the bar in inverse (normal (false): EMPTY then SWEAT, inverse (true): SWEAT then EMPTY)
    public static void drawSweatBars(GuiGraphics guiGraphics, int sweatLevel, int x, int yPos, boolean drawEmpty, boolean drawInverse){
        drawBars(guiGraphics, sweatLevel, x, yPos, drawEmpty, drawInverse, FULL_SWEAT, HALF_FULL_SWEAT);
    }

    // drawEmpty draws empty droplets
    private static void drawBars(GuiGraphics guiGraphics, int sweatLevel, int x, int yPos, boolean drawEmpty, boolean drawInverse, ResourceLocation fullBar, ResourceLocation halfBar) {
        for (int i = 0; i < 10; i++) {
            int j;
            if (drawInverse) {
                j = 9 - i;
            }else{
                j = i;
            }
            int xPos = x - (j*8);

            if (sweatLevel > (i*2) + 1){
                guiGraphics.blit(fullBar, xPos, yPos, 0, 0, 9, 9, 9, 9);
            }else if (sweatLevel > (i*2)){
                guiGraphics.blit(halfBar, xPos, yPos, 0, 0, 9, 9, 9, 9);
            }else if (drawEmpty){
                guiGraphics.blit(EMPTY_DROPLET, xPos, yPos, 0, 0, 9, 9, 9, 9);
            }
        }
    }

    // Both (covering overlap on the same bar if it exists)
    public static void drawThirstAndSweatBars(GuiGraphics guiGraphics, int thirstLevel, int sweatLevel, int x, int yPos){
        drawThirstBars(guiGraphics, thirstLevel, x, yPos, true, false);
        drawSweatBars(guiGraphics, sweatLevel, x, yPos, false, true); // Empty droplets only from the first bar being drawn. Also inverse of water.
        if (thirstLevel + sweatLevel >= 20 && thirstLevel % 2 == 1 && sweatLevel % 2 == 1){ // Overlap happens only on half droplets
            int overlapBar = (int) (double)(thirstLevel / 2);

            int xPos = x - (overlapBar*8);
            guiGraphics.blit(HALF_SWEAT_THIRST, xPos, yPos, 0, 0, 9, 9, 9, 9);
        }
    }
    // Centered
    public static void drawCenteredThirstAndSweatBars(GuiGraphics guiGraphics, int thirstLevel, int sweatLevel, int x, int yPos){
        drawThirstAndSweatBars(guiGraphics,thirstLevel, sweatLevel, x + 32, yPos);
    }
}
