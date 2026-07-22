package com.antonyza.duned.features.stillsuit.client.screen;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.stillsuit.block.StillsuitUpgraderBlock;
import com.antonyza.duned.features.stillsuit.item.StillsuitAttachmentItem;
import com.antonyza.duned.features.stillsuit.item.StillsuitUpgradeItem;
import com.antonyza.duned.features.stillsuit.menu.StillsuitUpgraderMenu;
import com.antonyza.duned.features.stillsuit.StillsuitItem;
import com.antonyza.duned.features.general.client.GuiUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CyclingSlotBackground;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class StillsuitUpgraderScreen extends AbstractContainerScreen<StillsuitUpgraderMenu> {
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/screen/stillsuit_upgrader.png");
    public static final int TEXTURE_WIDTH = 256;
    public static final int TEXTURE_HEIGHT = 256;
    public enum Sprite {
        MAIN_GUI(0, 0, 220, 186),
        UPGRADES_GUI(0, 186, 134, 69),
        PROGRESS_HAMMER(220, 0, 14, 14),
        ERROR_HAMMER(234, 0, 14, 14),
        ONE_SPICE(134, 239, 6, 17),
        TWO_SPICE(134, 221, 6, 17),
        THREE_SPICE(134, 203, 6, 17),
        FOUR_SPICE(134, 186, 6, 16);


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

        // spice bars
        BlockState state = this.menu.getBlockEntity().getBlockState();
        if (state.hasProperty(StillsuitUpgraderBlock.SPICE_LEVEL)) {
            int spiceLevel = state.getValue(StillsuitUpgraderBlock.SPICE_LEVEL);
            renderSpiceBars(guiGraphics, spiceLevel);

            if (mouseX >= this.leftPos + 207 && mouseX <= this.leftPos + 212
                    && mouseY >= this.topPos + 22 && mouseY <= this.topPos + 91){
                guiGraphics.renderTooltip(this.font, Component.literal(spiceLevel + " / 4 Spice added"), mouseX, mouseY);
            }
        }

        // menu
        if (this.menu.hasStillsuitInserted()){
            drawSprite(guiGraphics, Sprite.UPGRADES_GUI, this.leftPos + 48, this.topPos + 23);

            // UPGRADES/ATTACHMENTS TEXT
            GuiUtils.drawCenteredStringWithLabel(guiGraphics, this.font, Component.translatable("tooltip.duned.stillsuit_upgrader.upgrades").withStyle(ChatFormatting.BLACK), GuiUtils.Label.DUNE_LABEL, this.leftPos + 70, this.topPos + 72, -1, -1, 0, 0, 0xFFFFFF);
            GuiUtils.drawCenteredStringWithLabel(guiGraphics, this.font, Component.translatable("tooltip.duned.stillsuit_upgrader.attachments").withStyle(ChatFormatting.BLACK), GuiUtils.Label.DUNE_LABEL, this.leftPos + 160, this.topPos + 72, -1, -1, 0, 0, 0xFFFFFF);


            // HAMMER
            StillsuitItem stillsuit = StillsuitItem.of(this.menu.getUpgraderSlotStack(0));
            ItemStack inserted = this.menu.getUpgraderSlotStack(1);
            MutableComponent tooltip = Component.empty();
            if (stillsuit.canUpgradeWith(inserted) || stillsuit.canAttachWith(inserted)){
                renderHammerProgress(guiGraphics, inserted, mouseX, mouseY);

                tooltip.append(Component.literal((int)(this.menu.getUpgradeProgress(inserted) * 100.0f) + "%").withStyle(ChatFormatting.YELLOW));
            }else if (!inserted.isEmpty()){
                drawSprite(guiGraphics, Sprite.ERROR_HAMMER, this.leftPos + 108, this.topPos + 57);

                if (StillsuitUpgradeItem.isUpgradeItem(inserted)) {
                    tooltip.append(Component.translatable("tooltip.duned.stillsuit_upgrader.error_higher_tier")).withStyle(ChatFormatting.RED);
                }else if (StillsuitAttachmentItem.isAttachmentItem(inserted)) {
                    if (stillsuit.hasAttachment(inserted)) {
                        tooltip.append(Component.translatable("tooltip.duned.stillsuit_upgrader.error_has_attachment")).withStyle(ChatFormatting.RED);
                    }else if (!stillsuit.isAttachmentSlotCompatible(inserted)) {
                        tooltip.append(Component.translatable("tooltip.duned.stillsuit_upgrader.error_incompatible_attachment")).withStyle(ChatFormatting.RED);
                    }else if (stillsuit.getAttachmentsCount() >= StillsuitItem.MAX_ATTACHMENTS){
                        tooltip.append(Component.translatable("tooltip.duned.stillsuit_upgrader.error_max_attachments")).withStyle(ChatFormatting.RED);
                    }else{
                        tooltip.append(Component.translatable("tooltip.duned.stillsuit_upgrader.error_not_valid_item")).withStyle(ChatFormatting.RED);
                    }
                }else{
                    tooltip.append(Component.translatable("tooltip.duned.stillsuit_upgrader.error_not_valid_item")).withStyle(ChatFormatting.DARK_RED);
                }
            }

            if (!tooltip.equals(Component.empty()) && mouseX >= this.leftPos + 108 && mouseX <= this.leftPos + 108 + Sprite.ERROR_HAMMER.width
                    && mouseY >= this.topPos + 57 && mouseY <= this.topPos + 57 + Sprite.ERROR_HAMMER.height){
                guiGraphics.renderTooltip(this.font,  tooltip, mouseX, mouseY);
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
        GuiUtils.drawCenteredStringWithLabel(guiGraphics, this.font, this.title, GuiUtils.Label.TITLE_LABEL, titleLabelX, titleLabelY, 0, 0, 0, 0, 0x000000);
        guiGraphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 4210752, false);
    }

    @Override
    protected void renderTooltip(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderTooltip(guiGraphics, mouseX, mouseY);

        // Add tooltip when slot 1 (upgrade slot) is empty
        if (this.menu.getCarried().isEmpty() && this.hoveredSlot != null && !this.hoveredSlot.hasItem()){
            if (this.hoveredSlot.index == this.menu.UPGRADER_START + 1 && this.hoveredSlot.isActive()){
                guiGraphics.renderTooltip(this.font, Component.translatable("tooltip.duned.insert_stillsuit_upgrade_or_attachment"), mouseX, mouseY);
            }
        }
    }

    private void renderHammerProgress(GuiGraphics guiGraphics, ItemStack upgradeOrAttachment, int mouseX, int mouseY){
        int upgradeTicks = this.menu.getData().get(0);
        int maxTicks = this.menu.getBlockEntity().getTotalUpgradeTicks(upgradeOrAttachment);
        if (maxTicks == 0) maxTicks = 1;
        float progress = (float)upgradeTicks / (float)maxTicks;
        if (progress > 0){
            int height = Sprite.PROGRESS_HAMMER.height;
            int pixels = (int) (progress * height);
            int offset = height - pixels;

            guiGraphics.blit(TEXTURE, this.leftPos + 108, this.topPos + 57 + offset,
                    Sprite.PROGRESS_HAMMER.u, Sprite.PROGRESS_HAMMER.v + offset,
                    Sprite.PROGRESS_HAMMER.width, pixels,
                    TEXTURE_WIDTH, TEXTURE_HEIGHT);
        }
    }


    private void renderSpiceBars(GuiGraphics guiGraphics, int amount) {
        if (amount <= 0) return;

        // first bar
        drawSprite(guiGraphics, Sprite.ONE_SPICE, leftPos + 207, topPos + 75);
        if (amount >= 2) drawSprite(guiGraphics, Sprite.TWO_SPICE, leftPos + 207, topPos + 57);
        if (amount >= 3) drawSprite(guiGraphics, Sprite.THREE_SPICE, leftPos + 207, topPos + 39);
        if (amount >= 4) drawSprite(guiGraphics, Sprite.FOUR_SPICE, leftPos + 207, topPos + 22);
    }
}
