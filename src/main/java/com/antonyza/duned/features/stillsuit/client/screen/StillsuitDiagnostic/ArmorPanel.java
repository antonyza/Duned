package com.antonyza.duned.features.stillsuit.client.screen.StillsuitDiagnostic;

import com.antonyza.duned.features.stillsuit.item.StillsuitAttachmentItem;
import com.antonyza.duned.features.stillsuit.item.StillsuitUpgradeItem;
import com.antonyza.duned.features.stillsuit.StillsuitItem;
import com.antonyza.duned.features.stillsuit.StillsuitPlayer;
import com.antonyza.duned.features.general.client.GuiUtils;
import com.antonyza.duned.features.stillsuit.StillsuitUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static com.antonyza.duned.features.stillsuit.client.screen.StillsuitDiagnostic.StillsuitDiagnosticScreen.drawSprite;

public class ArmorPanel {
    private final StillsuitDiagnosticScreen parent;
    private int leftPos, topPos;

    private List<StillsuitItem> activeStillsuits = new ArrayList<>(4); // updated every tick
    private int highlightedIndex = 0;


    // armor tabs
    private static final Map<EquipmentSlot, String> TAB_TO_NAME = Util.make(new EnumMap<>(EquipmentSlot.class), map -> {
        map.put(EquipmentSlot.HEAD, "tooltip.duned.stillsuit_attachment.helmet");
        map.put(EquipmentSlot.CHEST, "tooltip.duned.stillsuit_attachment.chestplate");
        map.put(EquipmentSlot.LEGS, "tooltip.duned.stillsuit_attachment.leggings");
        map.put(EquipmentSlot.FEET, "tooltip.duned.stillsuit_attachment.boots");
    });
    private static final int[] TAB_X = new int[4];
    private static int TAB_Y;
    private static int TAB_HIGHLIGHTED_Y;

    // upgrades
    private static final Map<StillsuitUpgradeItem.Type, Integer> UPGRADE_TO_INDEX = Util.make(new EnumMap<>(StillsuitUpgradeItem.Type.class), map -> {
        map.put(StillsuitUpgradeItem.Type.RETENTION_PERCENTAGE, 0);
        map.put(StillsuitUpgradeItem.Type.TIME_REDUCTION, 1);
        map.put(StillsuitUpgradeItem.Type.WATER_CAPACITY, 2);
        map.put(StillsuitUpgradeItem.Type.BONUS_QUENCH_PERCENTAGE, 3);
    });
    private static final int[] UPGRADES_X = new int[4];
    private static int UPGRADES_Y;
    private static final int UPGRADES_OFFSET = 22;

    // attachments
    private static final int[] ATTACHMENTS_X = new int[4];
    private static int ATTACHMENTS_Y;
    private static final int ATTACHMENTS_OFFSET = 22;

    public ArmorPanel(StillsuitDiagnosticScreen parent){
        this.parent = parent;
    }

    public void init(int leftPos, int topPos){
        this.leftPos = leftPos;
        this.topPos = topPos;

        TAB_X[0] = this.leftPos + 3;
        TAB_X[1] = this.leftPos + StillsuitDiagnosticScreen.Sprite.ARMOR_TAB.width + 4; // 1 pixel offset between each
        TAB_X[2] = this.leftPos + 2*StillsuitDiagnosticScreen.Sprite.ARMOR_TAB.width + 5;
        TAB_X[3] = this.leftPos + 3*StillsuitDiagnosticScreen.Sprite.ARMOR_TAB.width + 6;
        TAB_Y = this.topPos - StillsuitDiagnosticScreen.Sprite.ARMOR_TAB.height;
        TAB_HIGHLIGHTED_Y = this.topPos - StillsuitDiagnosticScreen.Sprite.ARMOR_TAB_HIGHLIGHTED.height + 3;

        UPGRADES_X[0] = this.leftPos + 9;
        UPGRADES_X[1] = this.leftPos + UPGRADES_OFFSET + 9;
        UPGRADES_X[2] = this.leftPos + 2*UPGRADES_OFFSET + 9;
        UPGRADES_X[3] = this.leftPos + 3*UPGRADES_OFFSET + 9;
        UPGRADES_Y = this.topPos + 98;

        ATTACHMENTS_X[0] = this.leftPos + ATTACHMENTS_OFFSET + 9;
        ATTACHMENTS_X[1] = this.leftPos + 2*ATTACHMENTS_OFFSET + 9;
        ATTACHMENTS_Y = this.topPos + 145;
    }

    public void onOpen(){
        updateActiveStillsuits();
    }

    public void onClose(){}

    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick){
        // BACKGROUND
        drawSprite(guiGraphics, StillsuitDiagnosticScreen.Sprite.ARMOR_GUI, this.leftPos, this.topPos);

        if (this.activeStillsuits.isEmpty()) return;


        // draw only active armor tabs dynamically (worn stillsuit armor pieces only)
        int index = 0;
        for (StillsuitItem stillsuit : this.activeStillsuits){
            drawTab(guiGraphics, index, stillsuit.stack);
            index++;
        }



        // draw armor stats for highlighted armor
        StillsuitItem stillsuit = this.activeStillsuits.get(highlightedIndex);
        EquipmentSlot slot = LivingEntity.getEquipmentSlotForItem(stillsuit.stack);
        int middleX = this.leftPos + StillsuitDiagnosticScreen.Sprite.ARMOR_GUI.width / 2;

        // title
        String translationKey = TAB_TO_NAME.getOrDefault(slot, "tooltip.duned.stillsuit_attachment.unknown_slot");
        Component title = Component.translatable(translationKey);
        GuiUtils.drawCenteredStringWithLabel(guiGraphics, parent.getFont(), title, GuiUtils.Label.TITLE_LABEL, middleX, this.topPos + 12, 0, 0, 0, 0, 0x000000);

        // stillsuit stats
        int retentionPercentage = stillsuit.getRetentionPercentage();
        Component retentionText = Component.literal(retentionPercentage + "%").withStyle(ChatFormatting.AQUA);
        GuiUtils.drawCenteredScaledString(guiGraphics, parent.getFont(), Component.literal("Retention Percentage:").withStyle(ChatFormatting.BLACK), middleX, this.topPos + 27,0.8f, 0x000000);
        GuiUtils.drawCenteredStringNoShadow(guiGraphics, parent.getFont(), retentionText, middleX, this.topPos + 27 + parent.getFont().lineHeight, 0x000000);
        int bonusQuench = stillsuit.getBonusQuenchPercentage();
        if (bonusQuench > 0) {
            Component quenchText =Component.literal("(+" + bonusQuench + "% Quench)").withStyle(ChatFormatting.BLUE);
            GuiUtils.drawScaledString(guiGraphics, parent.getFont(), quenchText, middleX + parent.getFont().width(retentionText)/2 + 1, this.topPos + 25 + parent.getFont().lineHeight,0.5f, 0x000000);
        }

        int retentionTimeReduction = stillsuit.getTimeReduction();
        GuiUtils.drawCenteredScaledString(guiGraphics, parent.getFont(), Component.literal("Retention Time:").withStyle(ChatFormatting.BLACK), middleX, this.topPos + 45,0.8f, 0x000000);
        GuiUtils.drawCenteredStringNoShadow(guiGraphics, parent.getFont(), Component.literal("-" + retentionTimeReduction + "s").withStyle(ChatFormatting.YELLOW), middleX, this.topPos + 45 + parent.getFont().lineHeight, 0x000000);


        int waterStored = stillsuit.getWaterStored();
        int capacity = stillsuit.getCapacity();
        GuiUtils.drawCenteredScaledString(guiGraphics, parent.getFont(), Component.literal("Water Stored:").withStyle(ChatFormatting.BLACK), middleX, this.topPos + 63,0.8f, 0x000000);
        GuiUtils.drawCenteredStringNoShadow(guiGraphics, parent.getFont(), Component.literal(waterStored + "/" + capacity + " mB").withStyle(ChatFormatting.DARK_AQUA), middleX, this.topPos + 63 + parent.getFont().lineHeight, 0x000000);



        // upgrades (with empty icons)
        Component upgradesTitle = Component.translatable("screen.duned.stillsuit_diagnostic.upgrades");
        GuiUtils.drawCenteredStringWithLabel(guiGraphics, parent.getFont(), upgradesTitle, GuiUtils.Label.TITLE_LABEL, middleX, this.topPos + 88, 0, 0, 0, 0, 0x000000);

        for (StillsuitUpgradeItem.Type upgradeType : StillsuitUpgradeItem.Type.values()){
            drawUpgrade(guiGraphics, stillsuit, upgradeType, mouseX, mouseY);
        }



        // attachments (without empty icons)
        Component attachmentsTitle = Component.translatable("screen.duned.stillsuit_diagnostic.attachments");
        GuiUtils.drawCenteredStringWithLabel(guiGraphics, parent.getFont(), attachmentsTitle, GuiUtils.Label.TITLE_LABEL, middleX, this.topPos + 134, 0, 0, 0, 0, 0x000000);

        index = 0;
        for (StillsuitAttachmentItem.Attachment attachment : stillsuit.getAppliedAttachments()){
            drawAttachment(guiGraphics, attachment, index, mouseX, mouseY);
            index++;
        }
    }

    private void drawTab(@NotNull GuiGraphics guiGraphics, int tabIndex, @NotNull ItemStack armorStack){
        if (tabIndex < 0 || tabIndex > 3) return;

        int tabX = TAB_X[tabIndex];
        int tabY;

        // background
        if (tabIndex == this.highlightedIndex){
            tabY = TAB_HIGHLIGHTED_Y;
            drawSprite(guiGraphics, StillsuitDiagnosticScreen.Sprite.ARMOR_TAB_HIGHLIGHTED, TAB_X[tabIndex], tabY);
        }else{
            tabY = TAB_Y;
            drawSprite(guiGraphics, StillsuitDiagnosticScreen.Sprite.ARMOR_TAB, TAB_X[tabIndex], tabY);
        }

        // item icon
        guiGraphics.renderItem(armorStack, tabX + 3, tabY + 4);
    }

    private void drawUpgrade(@NotNull GuiGraphics guiGraphics, @NotNull StillsuitItem stillsuit, @NotNull StillsuitUpgradeItem.Type upgradeType, int mouseX, int mouseY){
        if (upgradeType == StillsuitUpgradeItem.Type.TEMPLATE) return;

        int x = UPGRADES_X[UPGRADE_TO_INDEX.getOrDefault(upgradeType, 0)];
        int y = UPGRADES_Y;
        boolean isHovered = mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16;

        if (stillsuit.hasUpgradeType(upgradeType)) { // draw the stack itself
            StillsuitUpgradeItem.Tier tier = stillsuit.getUpgradeTier(upgradeType);
            ItemStack upgradeStack = StillsuitUtils.createUpgradeStack(upgradeType, tier);

            guiGraphics.renderItem(upgradeStack, x, y);

            // and its tooltip
            if (isHovered) {
                guiGraphics.renderTooltip(parent.getFont(), upgradeStack, mouseX, mouseY);
            }
        } else { // draw empty slot
            // fix context path (e.g. "textures/item/empty_slot_percentage.png")
            ResourceLocation rawLoc = upgradeType.emptyTexture;
            ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(
                    rawLoc.getNamespace(),
                    "textures/" + rawLoc.getPath() + ".png"
            );
            guiGraphics.blit(texture, x, y, 0, 0, 16, 16, 16, 16);
        }
    }

    private void drawAttachment(@NotNull GuiGraphics guiGraphics, @NotNull StillsuitAttachmentItem.Attachment attachment, int index, int mouseX, int mouseY){
        if (index < 0 || index > 1) return;

        int x = ATTACHMENTS_X[index];
        int y = ATTACHMENTS_Y;
        boolean isHovered = mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16;

        // item
        ItemStack attachmentStack = StillsuitUtils.createAttachmentStack(attachment);
        guiGraphics.renderItem(attachmentStack, x, y);

        // tooltip
        if (isHovered) {
            guiGraphics.renderTooltip(parent.getFont(), attachmentStack, mouseX, mouseY);
        }
    }

    // for switching armor tabs
    public boolean mouseClicked(double mouseX, double mouseY, int button){
        if (button != 0) return false; // allow left click only (0)

        for (int i = 0; i < this.activeStillsuits.size(); i++){
            int tabX = TAB_X[i];
            int tabY = (i == this.highlightedIndex) ? TAB_HIGHLIGHTED_Y : TAB_Y;

            if (mouseX >= tabX && mouseX < tabX + StillsuitDiagnosticScreen.Sprite.ARMOR_TAB.width &&
                    mouseY >= tabY && mouseY < tabY + StillsuitDiagnosticScreen.Sprite.ARMOR_TAB.height) {

                if (this.highlightedIndex != i) {
                    this.highlightedIndex = i;

                    // click sound
                    Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                }
                return true;
            }
        }
        return false;
    }


    public void updateActiveStillsuits(){
        Player player = parent.getMinecraft().player;
        if (player == null) return;

        int oldSize = this.activeStillsuits.size();
        this.activeStillsuits = StillsuitPlayer.of(player).getEquippedStillsuitArmor();
        int newSize = this.activeStillsuits.size();

        // reset highlighted index if size changed (added/removed stillsuit)
        if (oldSize != newSize) this.highlightedIndex = 0;
    }


    public void tick() {
        updateActiveStillsuits();
    }
}