package com.antonyza.duned.features.stillsuit.client.renderer;

import com.antonyza.duned.features.boilingpot.BoilingPotFluid;
import com.antonyza.duned.features.boilingpot.block.BoilingPotBlock;
import com.antonyza.duned.features.stillsuit.client.StillsuitTooltipData;
import com.antonyza.duned.features.stillsuit.item.StillsuitUpgradeItem;
import com.antonyza.duned.features.general.client.GuiUtils;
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
    private final int tankWidth = 106;

    private final int waterStored;
    private final int capacity;
    private final int tierOrdinal;

    public StillsuitTooltipRenderer(StillsuitTooltipData data) {
        this.waterStored = data.waterStored();
        this.capacity = data.capacity();
        this.tierOrdinal = data.tierOrdinal();
    }

    @Override
    public int getHeight(){
        return 14;
    }

    @Override
    public int getWidth(@NotNull Font font){
        int totalWidth = this.tankWidth;

        Component firstLetter = getTierFirstLetter();
        if (!firstLetter.equals(Component.empty())){
            totalWidth += font.width(firstLetter);
        }

        return totalWidth;
    }

    @Override
    public void renderImage(@NotNull Font font, int x, int y, @NotNull GuiGraphics guiGraphics){
        int height = getHeight() - 5;
        int drawY = y + 2;

        // water bar
        float fillPercentage = capacity > 0 ? (float)waterStored / (float)capacity : 0;
        int fillWidth = (int)(tankWidth * fillPercentage);

        guiGraphics.fill(x, drawY, x + tankWidth, drawY + height, 0x55222222);
        if (fillWidth > 0){
            TextureAtlasSprite waterSprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(ResourceLocation.withDefaultNamespace("block/water_still"));

            GuiUtils.setHexColor(guiGraphics, BoilingPotFluid.PURIFIED_WATER.getHexColor());
            guiGraphics.enableScissor(x, drawY, x + fillWidth, drawY + height);

            for (int dx = 0; dx < fillWidth; dx += 16){
                guiGraphics.blit(x + dx, drawY, 0, 16, 16, waterSprite);
            }

            guiGraphics.disableScissor();
            guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
        guiGraphics.renderOutline(x - 1, drawY - 1, tankWidth + 1, height + 2, 0xFF444444);

        // text
        GuiUtils.drawCenteredStringNoShadow(guiGraphics, font, Component.literal(waterStored + "/" + capacity + " mB").withStyle(ChatFormatting.DARK_GRAY), x + tankWidth / 2, drawY + height / 2 + 1, 0xFFFFFF);

        // upgrade tier
        Component firstLetter = getTierFirstLetter();
        if (!firstLetter.equals(Component.empty())){
            int textY = drawY + (height - font.lineHeight) / 2 + 1;
            guiGraphics.drawString(font, firstLetter, x + tankWidth, textY, 0xFFFFFF);
        }
    }

    private Component getTierFirstLetter(){
        var tier = StillsuitUpgradeItem.Tier.NONE;
        if (this.tierOrdinal >= 0 && this.tierOrdinal < StillsuitUpgradeItem.Tier.values().length){
            tier = StillsuitUpgradeItem.Tier.values()[this.tierOrdinal];
        }
        if (tier == StillsuitUpgradeItem.Tier.NONE || tier == StillsuitUpgradeItem.Tier.SINGLE) return Component.empty();

        String translatedName = Component.translatable(tier.translationKey).getString();
        String initial = !translatedName.isEmpty() ? translatedName.substring(0, 1).toUpperCase() : "";
        return Component.literal(" (" + initial + ")").withStyle(tier.color);
    }
}
