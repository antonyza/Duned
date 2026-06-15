package com.antonyza.duned.features.stillsuit.client.screen.StillsuitDiagnostic;

import com.antonyza.duned.config.DunedClientConfig;
import com.antonyza.duned.features.stillsuit.StillsuitPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

import static com.antonyza.duned.features.stillsuit.client.screen.StillsuitDiagnostic.StillsuitDiagnosticScreen.Sprite.MAIN_BUTTON;


public class StillsuitDiagnosticButton extends ImageButton {
    public StillsuitDiagnosticButton(int x, int y){
        super(x, y,
                MAIN_BUTTON.width, MAIN_BUTTON.height,
                MAIN_BUTTON.u, MAIN_BUTTON.v,
                MAIN_BUTTON.height,
                StillsuitDiagnosticScreen.TEXTURE,
                StillsuitDiagnosticScreen.TEXTURE_WIDTH, StillsuitDiagnosticScreen.TEXTURE_HEIGHT,
                (button) -> {
                    Screen current = Minecraft.getInstance().screen;
                    Minecraft.getInstance().setScreen(new StillsuitDiagnosticScreen(current));
                },
                Component.translatable("screen.duned.stillsuit_diagnostic.title")
        );
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        // Render button only when wearing at least one stillsuit armor piece
        Player player = Minecraft.getInstance().player;
        boolean hasStillsuit = player != null && StillsuitPlayer.of(player).isWearingAnyStillsuitArmor();
        this.active = hasStillsuit;
        this.visible = hasStillsuit;

        super.render(guiGraphics, mouseX, mouseY, partialTicks);
    }

    @Override
    public void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        // Anchor position in inventory in case of opening recipe book, curios etc...
        if (Minecraft.getInstance().screen instanceof InventoryScreen inventoryScreen){
            int guiLeft = inventoryScreen.getGuiLeft();
            int guiTop = inventoryScreen.getGuiTop();

            this.setX(guiLeft + 28 + DunedClientConfig.STILLSUIT_BUTTON_X_OFFSET.get());
            this.setY(guiTop + 66 + DunedClientConfig.STILLSUIT_BUTTON_Y_OFFSET.get());
        }

        super.renderWidget(guiGraphics, mouseX, mouseY, partialTicks);

        if (this.isHoveredOrFocused()){
            guiGraphics.renderTooltip(Minecraft.getInstance().font, this.getMessage(), mouseX, mouseY);
        }
    }
}
