package com.antonyza.duned.util;

import ca.weblite.objc.Client;
import com.antonyza.duned.DunedMod;
import com.antonyza.duned.config.DunedClientConfig;
import com.antonyza.duned.event.ClientModEvents;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

import java.awt.*;
import java.util.List;

public class GuiUtils {
    // Thirst and sweat bar assets
    public static final ResourceLocation FULL_THIRST = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/thirst/thirst_full.png");
    public static final ResourceLocation HALF_FULL_THIRST = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/thirst/thirst_half_full.png");
    public static final ResourceLocation EMPTY_DROPLET = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/thirst/thirst_empty.png");
    public static final ResourceLocation FULL_SWEAT = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/thirst/sweat_full.png");
    public static final ResourceLocation HALF_FULL_SWEAT = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/thirst/sweat_half_full.png");
    public static final ResourceLocation HALF_SWEAT_THIRST = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/thirst/halfthirst_halfsweat.png");

    public static final ResourceLocation SWEAT_EVAPORATION_STEAM = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/thirst/sweat_evaporation_steam.png");

    public static final ResourceLocation NEGATIVE_FULL_THIRST = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/thirst/negative_thirst_full.png");
    public static final ResourceLocation NEGATIVE_HALF_FULL_THIRST = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/thirst/negative_thirst_half_full.png");
    public static final ResourceLocation NEGATIVE_THIRST_POSITIVE_THIRST = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/thirst/halfthirst_halfnegativethirst.png");
    public static final ResourceLocation HALF_SWEAT_NEGATIVE_THIRST = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/thirst/halfnegativethirst_halfsweat.png");


    // Sprites
    public enum Sprites {
        // STILLSUIT DIAGNOSTICS
        STILLSUIT_DIAGNOSTICS_GUI(0, 0, 176, 176);




        public final int u;
        public final int v;
        public final int width;
        public final int height;

        Sprites(int u, int v, int width, int height){
            this.u = u;
            this.v = v;
            this.width = width;
            this.height = height;
        }
    }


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





    public static void drawScaledString(GuiGraphics guiGraphics, Font font, Component text, int x, int y, float scale, int color) {
        guiGraphics.pose().pushPose();

        guiGraphics.pose().translate(x, y, 0);
        guiGraphics.pose().scale(scale, scale, 1.0f);

        guiGraphics.drawString(font, text, 0, 0, color, false);

        guiGraphics.pose().popPose();
    }
    public static void drawScaledString(GuiGraphics guiGraphics, Font font, String string, int x, int y, float scale, int color) {
        drawScaledString(guiGraphics, font, Component.literal(string), x, y, scale, color);
    }

    public static void drawCenteredScaledString(GuiGraphics guiGraphics, Font font, Component text, int x, int y, float scale, int color) {
        guiGraphics.pose().pushPose();

        guiGraphics.pose().translate(x, y, 0);
        guiGraphics.pose().scale(scale, scale, 1.0f);

        int textWidth = font.width(text);
        int xOffset = -textWidth / 2;
        int yOffset = -font.lineHeight / 2;

        guiGraphics.drawString(font, text, xOffset, yOffset, color, false);

        guiGraphics.pose().popPose();
    }
    public static void drawCenteredScaledString(GuiGraphics guiGraphics, Font font, String string, int x, int y, float scale, int color) {
        drawCenteredScaledString(guiGraphics, font, Component.literal(string), x, y, scale, color);
    }


    public static void drawCenteredStringNoShadow(GuiGraphics guiGraphics, Font font, Component text, int x, int y, int color) {
        int textWidth = font.width(text);
        int textHeight = font.lineHeight;
        guiGraphics.drawString(font, text, x - (textWidth / 2), y - (textHeight / 2), color, false);
    }
    public static void drawCenteredStringNoShadow(GuiGraphics guiGraphics, Font font, String string, int x, int y, int color) {
        drawCenteredStringNoShadow(guiGraphics, font, Component.literal(string), x, y, color);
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


    public static void drawLinesWithLabel(GuiGraphics guiGraphics, Font font, Component text, Label label, int textX, int textY, int labelPaddingX, int labelPaddingY, int labelOffsetX, int labelOffsetY, int color){
        List<FormattedCharSequence> lines = font.split(text, 10000); // 10000 is an arbitrary "infinite" width

        int maxWidth = 0;
        for (FormattedCharSequence line : lines) {
            int lineWidth = font.width(line);
            if (lineWidth > maxWidth) {
                maxWidth = lineWidth;
            }
        }
        int totalTextHeight = lines.size() * font.lineHeight;

        int padX = 2 + labelPaddingX;
        int padY = 1 + labelPaddingY;
        int labelWidth = maxWidth + padX * 2 + label.borderWidth * 2; // Width is based on the widest line
        int labelHeight = totalTextHeight + padY * 2 + label.borderHeight * 2; // Height is based on total lines

        int offsetX = labelOffsetX;
        int offsetY = -1 + labelOffsetY;
        int labelX = textX - padX - label.borderWidth + offsetX;
        int labelY = textY - padY - label.borderHeight + offsetY;

        guiGraphics.blitNineSliced(label.texture,
                labelX, labelY,
                labelWidth, labelHeight,
                label.borderWidth, label.borderHeight,
                label.iconWidth, label.iconHeight,
                0, 0);

        // Loop through lines
        int currentY = textY;
        for (FormattedCharSequence line : lines) {
            guiGraphics.drawString(font, line, textX, currentY, color, false);
            currentY += font.lineHeight;
        }
    }
    public static void drawLinesWithLabel(GuiGraphics guiGraphics, Font font, String string, Label label, int textX, int textY, int labelPaddingX, int labelPaddingY, int labelOffsetX, int labelOffsetY, int color) {
        drawLinesWithLabel(guiGraphics, font, Component.literal(string), label, textX, textY, labelPaddingX, labelPaddingY, labelOffsetX, labelOffsetY, color);
    }

    public static void drawCenteredLinesWithLabel(GuiGraphics guiGraphics, Font font, Component text, Label label, int x, int y, int labelPaddingX, int labelPaddingY, int labelOffsetX, int labelOffsetY, int color) {
        List<FormattedCharSequence> lines = font.split(text, 10000);

        int maxWidth = 0;
        for (FormattedCharSequence line : lines) {
            int w = font.width(line);
            if (w > maxWidth) maxWidth = w;
        }
        int totalTextHeight = lines.size() * font.lineHeight;

        int padX = 2 + labelPaddingX;
        int padY = 1 + labelPaddingY;
        int labelWidth = maxWidth + padX * 2 + label.borderWidth * 2;
        int labelHeight = totalTextHeight + padY * 2 + label.borderHeight * 2;
        int labelX = x - (labelWidth / 2) + labelOffsetX;
        int labelY = y - (labelHeight / 2) + labelOffsetY;

        guiGraphics.blitNineSliced(label.texture, labelX, labelY, labelWidth, labelHeight, label.borderWidth, label.borderHeight, label.iconWidth, label.iconHeight, 0, 0);

        int currentY = y - (totalTextHeight / 2) + 1;
        for (FormattedCharSequence line : lines) {
            int lineWidth = font.width(line);
            int lineX = x - (lineWidth / 2);

            guiGraphics.drawString(font, line, lineX, currentY, color, false);
            currentY += font.lineHeight;
        }
    }
    public static void drawCenteredLinesWithLabel(GuiGraphics guiGraphics, Font font, String string, Label label, int x, int y, int labelPaddingX, int labelPaddingY, int labelOffsetX, int labelOffsetY, int color) {
        drawCenteredLinesWithLabel(guiGraphics, font, Component.literal(string), label, x, y, labelPaddingX, labelPaddingY, labelOffsetX, labelOffsetY, color);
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

    // drawEmpty draws the empty (gray) droplets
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

        // Overlapping bars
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




    // COLORS

    // Set color in GuiGraphics based on the hex code
    public static void setHexColor(GuiGraphics guiGraphics, int hexCode){
        float red = ((hexCode >> 16) & 0xFF) / 255.0f;
        float green = ((hexCode >> 8) & 0xFF) / 255.0f;
        float blue = (hexCode & 0xFF) / 255.0f;
        float alpha = 1.0f;

        // Apply the color
        guiGraphics.setColor(red, green, blue, alpha);
    }
    public static void setHexColorWithAlpha(GuiGraphics guiGraphics, int hexCode){
        float red = ((hexCode >> 16) & 0xFF) / 255.0f;
        float green = ((hexCode >> 8) & 0xFF) / 255.0f;
        float blue = (hexCode & 0xFF) / 255.0f;
        float alpha = ((hexCode >> 24) & 0xFF) / 255.0f;

        // Apply the color
        guiGraphics.setColor(red, green, blue, alpha);
    }

    // Interpolate start color to end color based on progress 0.0 - 1.0
    public static int interpolateColor(int startHex, int endHex, float progress){
        progress = GeneralUtils.capInside(0.0f, progress, 1.0f);

        // Extract ARGB (Alpha, Red, Green, Blue)
        int a1 = (startHex >> 24) & 0xFF;
        int r1 = (startHex >> 16) & 0xFF;
        int g1 = (startHex >> 8) & 0xFF;
        int b1 = startHex & 0xFF;

        int a2 = (endHex >> 24) & 0xFF;
        int r2 = (endHex >> 16) & 0xFF;
        int g2 = (endHex >> 8) & 0xFF;
        int b2 = endHex & 0xFF;

        if (a1 == 0 && a2 == 0){ // If alpha not provided, assume opaque
            a1 = 255;
            a2 = 255;
        }

        // Mix
        int a = (int) (a1 + (a2 - a1) * progress);
        int r = (int) (r1 + (r2 - r1) * progress);
        int g = (int) (g1 + (g2 - g1) * progress);
        int b = (int) (b1 + (b2 - b1) * progress);

        // Re-pack into a single integer
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    // Smoothly set color from startHex to endHex based on progress.
    public static void setInterpolatedColor(GuiGraphics guiGraphics, int startHex, int endHex, float progress){
        int color = interpolateColor(startHex, endHex, progress);
        float r = ((color >> 16) & 0xFF) / 255.0f;
        float g = ((color >> 8) & 0xFF)  / 255.0f;
        float b = (color & 0xFF)         / 255.0f;
        float a = ((color >> 24) & 0xFF) / 255.0f;

        guiGraphics.setColor(r, g, b, a);
    }

    public static Style interpolateColorStyles(int startHex, int endHex, float progress){
        int color = interpolateColor(startHex, endHex, progress);
        return Style.EMPTY.withColor(TextColor.fromRgb(color));
    }
}
