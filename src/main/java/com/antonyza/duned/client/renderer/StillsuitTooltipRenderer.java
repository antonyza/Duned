package com.antonyza.duned.client.renderer;

import com.antonyza.duned.block.BoilingPotBlock;
import com.antonyza.duned.client.StillsuitTooltipData;
import com.antonyza.duned.util.GuiUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import org.jetbrains.annotations.NotNull;

public class StillsuitTooltipRenderer implements ClientTooltipComponent {
    private final int waterStored;
    private final int capacity;
    private final int tooltipWidth;

    public StillsuitTooltipRenderer(StillsuitTooltipData data) {
        this.waterStored = data.waterStored();
        this.capacity = data.capacity();
        this.tooltipWidth = data.tooltipWidth();
    }

    @Override
    public int getHeight(){
        return 14;
    }

    @Override
    public int getWidth(@NotNull Font font){
        return this.tooltipWidth;
    }

    @Override
    public void renderImage(@NotNull Font font, int x, int y, @NotNull GuiGraphics guiGraphics){
        int height = getHeight() - 5;
        int drawY = y + 2;

        // water bar
        float fillPercentage = capacity > 0 ? (float)waterStored / (float)capacity : 0;
        int fillWidth = (int)(tooltipWidth * fillPercentage);

        guiGraphics.fill(x, drawY, x + tooltipWidth, drawY + height, 0x55222222);
        if (fillWidth > 0){
            TextureAtlasSprite waterSprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(ResourceLocation.withDefaultNamespace("block/water_still"));

            GuiUtils.setHexColor(guiGraphics, BoilingPotBlock.BOILED_WATER_COLOR);
            guiGraphics.enableScissor(x, drawY, x + fillWidth, drawY + height);

            for (int dx = 0; dx < fillWidth; dx += 16){
                guiGraphics.blit(x + dx, drawY, 0, 16, 16, waterSprite);
            }

            guiGraphics.disableScissor();
            guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
        guiGraphics.renderOutline(x - 1, drawY - 1, tooltipWidth + 1, height + 2, 0xFF444444);

        // text
        GuiUtils.drawCenteredStringNoShadow(guiGraphics, font, Component.literal(waterStored + "/" + capacity + " mB").withStyle(ChatFormatting.DARK_GRAY), x + tooltipWidth / 2, drawY + height / 2 + 1, 0xFFFFFF);
    }
}
