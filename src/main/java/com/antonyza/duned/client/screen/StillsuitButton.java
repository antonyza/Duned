package com.antonyza.duned.client.screen;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.config.DunedClientConfig;
import com.antonyza.duned.util.StillsuitUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public class StillsuitButton extends ImageButton {
    private static final ResourceLocation BUTTON_TEXTURE = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/screen/stillsuit_button.png");
    private static final int BUTTON_WIDTH = 10;
    private static final int BUTTON_HEIGHT = 10;

    public StillsuitButton(int x, int y){
        super(x, y,
                BUTTON_WIDTH, BUTTON_HEIGHT,
                0, 0,
                BUTTON_HEIGHT,
                BUTTON_TEXTURE,
                BUTTON_WIDTH, 2* BUTTON_HEIGHT,
                (button) -> {
                    Screen current = Minecraft.getInstance().screen;
                    Minecraft.getInstance().setScreen(new StillsuitScreen(current));
                },
                Component.translatable("screen.duned.stillsuit_diagnostic.title")
        );
    }

    @Override
    public void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        // Render button only when wearing at least one stillsuit armor piece
        Player player = Minecraft.getInstance().player;
        if (player != null && !StillsuitUtils.isWearingAnyStillsuitArmor(player)){
            this.active = false;
            return;
        }
        this.active = true;

        // Anchor position in inventory in case of opening recipe book, curios etc...
        if (Minecraft.getInstance().screen instanceof InventoryScreen inventoryScreen){
            int guiLeft = inventoryScreen.getGuiLeft();
            int guiTop = inventoryScreen.getGuiTop();

            this.setX(guiLeft + 28 + DunedClientConfig.STILLSUIT_BUTTON_X_OFFSET.get());
            this.setY(guiTop + 66 + DunedClientConfig.STILLSUIT_BUTTON_Y_OFFSET.get());
        }

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, BUTTON_TEXTURE);
        RenderSystem.enableDepthTest();

        int yOffset = this.yTexStart;
        if (this.isHoveredOrFocused()){
            yOffset += BUTTON_HEIGHT;
        }
        guiGraphics.blit(BUTTON_TEXTURE,
                this.getX(), this.getY(),
                this.xTexStart, yOffset,
                this.width, this.height,
                BUTTON_WIDTH, 2* BUTTON_HEIGHT);

        if (this.isHoveredOrFocused()){
            guiGraphics.renderTooltip(Minecraft.getInstance().font, this.getMessage(), mouseX, mouseY);
        }
    }
}
