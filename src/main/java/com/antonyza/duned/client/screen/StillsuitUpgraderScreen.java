package com.antonyza.duned.client.screen;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.menu.StillsuitUpgraderMenu;
import com.antonyza.duned.util.GuiUtils;
import com.antonyza.duned.util.StillsuitUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CyclingSlotBackground;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class StillsuitUpgraderScreen extends AbstractContainerScreen<StillsuitUpgraderMenu> {
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/screen/stillsuit_upgrader.png");
    public static final int TEXTURE_WIDTH = 256;
    public static final int TEXTURE_HEIGHT = 256;
    public enum Sprite {
        MAIN_GUI(0, 0, 220, 186),
        UPGRADES_GUI(0, 186, 134, 69),
        PROGRESS_HAMMER(220, 0, 16, 16);


        public final int u, v, width, height;
        Sprite(int u, int v, int width, int height) {
            this.u = u;
            this.v = v;
            this.width = width;
            this.height = height;
        }
    }
    public static void drawSprite(GuiGraphics guiGraphics, StillsuitUpgraderScreen.Sprite sprite, int x, int y){
        guiGraphics.blit(TEXTURE, x, y, sprite.u, sprite.v, sprite.width, sprite.height, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }

    private static final List<ResourceLocation> ARMOR_ICONS = List.of(
            InventoryMenu.EMPTY_ARMOR_SLOT_HELMET,
            InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE,
            InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS,
            InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS
    );
    private final CyclingSlotBackground cyclingArmorIcon;



    public StillsuitUpgraderScreen(StillsuitUpgraderMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);

        this.imageWidth = Sprite.MAIN_GUI.width;
        this.imageHeight = Sprite.MAIN_GUI.height;

        this.titleLabelX = this.imageWidth / 2 + 5;
        this.titleLabelY = 12;

        this.inventoryLabelX = 35;
        this.inventoryLabelY = 92;

        cyclingArmorIcon = new CyclingSlotBackground(menu.UPGRADER_START);
    }


    @Override
    protected void init(){
        super.init();

        this.leftPos =  (width - imageWidth) / 2 - 5;
        this.topPos = (height - imageHeight) / 2 - 10;
    }

    @Override
    public void containerTick(){
        super.containerTick();
        this.cyclingArmorIcon.tick(ARMOR_ICONS);
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY){
        drawSprite(guiGraphics, Sprite.MAIN_GUI, this.leftPos, this.topPos);

        this.cyclingArmorIcon.render(this.menu, guiGraphics, partialTick, this.leftPos, this.topPos); // renders if slot is empty

        if (this.menu.hasStillsuitInserted()){
            drawSprite(guiGraphics, Sprite.UPGRADES_GUI, this.leftPos + 48, this.topPos + 23);

            // PROGRESS HAMMER
            int upgradeTicks = this.menu.getData().get(0);
            int maxTicks = DunedConfig.STILLSUIT_UPGRADER_TIME.get() * 20;
            if (maxTicks == 0) maxTicks = 1;
            float progress = (float)upgradeTicks / (float)maxTicks;
            if (progress > 0){
                int height = Sprite.PROGRESS_HAMMER.height;
                int pixels = (int) (progress * height);
                int offset = height - pixels;

                guiGraphics.blit(TEXTURE, this.leftPos + 107, this.topPos + 56 + offset,
                        Sprite.PROGRESS_HAMMER.u, Sprite.PROGRESS_HAMMER.v + offset,
                        Sprite.PROGRESS_HAMMER.width, pixels,
                        TEXTURE_WIDTH, TEXTURE_HEIGHT);
            }
        }else{
            GuiUtils.drawCenteredStringNoShadow(guiGraphics, this.font, Component.translatable("screen.duned.stillsuit_upgrader.insert_stillsuit").withStyle(ChatFormatting.BLACK), this.leftPos + 116, this.topPos + 70, 0xFFFFFF);
        }
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick){
        renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        GuiUtils.drawCenteredStringWithLabel(guiGraphics, this.font, this.title, GuiUtils.TitleLabel, titleLabelX, titleLabelY, 0, 0, 0, 0, 0x000000);
        guiGraphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 4210752, false);
    }

    @Override
    protected void renderTooltip(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderTooltip(guiGraphics, mouseX, mouseY);

        // Add tooltip when slot 1 (upgrade slot) is empty
        if (this.menu.getCarried().isEmpty() && this.hoveredSlot != null && !this.hoveredSlot.hasItem()){
            if (this.hoveredSlot.index == this.menu.UPGRADER_START + 1 && this.hoveredSlot.isActive()){
                guiGraphics.renderTooltip(this.font, Component.translatable("tooltip.duned.insert_stillsuit_upgrade"), mouseX, mouseY);
            }
        }
    }
}
