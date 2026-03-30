package com.antonyza.duned.item.custom;

import com.antonyza.duned.DunedMod;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class StillsuitAttachmentItem extends Item {
    public enum Attachment {
        STILLTUBE(ArmorSlot.HEAD, SlotPosition.TOP, "stilltube", "tooltip.duned.stillsuit_attachment.stilltube.name", "tooltip.duned.stillsuit_attachment.stilltube.desc", ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "item/empty_slot_stilltube")),
        STILLHOOD(ArmorSlot.HEAD, SlotPosition.BOTTOM, "stillhood", "tooltip.duned.stillsuit_attachment.stillhood.name", "tooltip.duned.stillsuit_attachment.stillhood.desc", ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "item/empty_slot_stillhood")),

        HEATSINK(ArmorSlot.CHEST, SlotPosition.TOP, "heatsink", "tooltip.duned.stillsuit_attachment.heatsink.name", "tooltip.duned.stillsuit_attachment.heatsink.desc", ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "item/empty_slot_heatsink")),
        WATER_FILTER(ArmorSlot.CHEST, SlotPosition.BOTTOM, "water_filter", "tooltip.duned.stillsuit_attachment.water_filter.name", "tooltip.duned.stillsuit_attachment.water_filter.desc", ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "item/empty_slot_water_filter"));

        

        public enum SlotPosition {
            TOP,
            BOTTOM;
        }

        private enum ArmorSlot {
            HEAD(EquipmentSlot.HEAD, "tooltip.duned.stillsuit_attachment.helmet"),
            CHEST(EquipmentSlot.CHEST, "tooltip.duned.stillsuit_attachment.chestplate"),
            LEGS(EquipmentSlot.LEGS, "tooltip.duned.stillsuit_attachment.leggings"),
            FEET(EquipmentSlot.FEET, "tooltip.duned.stillsuit_attachment.boots"),;

            private final EquipmentSlot slot;
            private final String nameKey;
            ArmorSlot(EquipmentSlot slot, String nameKey) {
                this.nameKey = nameKey;
                this.slot = slot;
            }

            MutableComponent getName(){
                return Component.translatable(nameKey);
            }
        }
        private final ArmorSlot armorSlot;
        public final SlotPosition slotPos;
        public final String nbtKey;
        public final String nameKey; // translation key
        public final String descriptionKey;
        public final ResourceLocation emptyTexture;
        Attachment(ArmorSlot armorSlot, SlotPosition slotPos, String nbtKey, String nameKey, String descriptionKey, ResourceLocation emptyTexture) {
            this.armorSlot = armorSlot;
            this.slotPos = slotPos;
            this.nbtKey = nbtKey;
            this.nameKey = nameKey;
            this.descriptionKey = descriptionKey;
            this.emptyTexture = emptyTexture;
        }

        MutableComponent getName(){
            return Component.translatable(nameKey);
        }

        MutableComponent getDescription(){
            return Component.translatable(descriptionKey);
        }

        public EquipmentSlot getSlot(){
            return armorSlot.slot;
        }
    }


    public final Attachment attachment;
    public StillsuitAttachmentItem(Properties properties, @NotNull Attachment attachment) {
        super(properties);
        this.attachment = attachment;
    }


    public static boolean isAttachmentItem(ItemStack stack){
        return !stack.isEmpty() && stack.getItem() instanceof StillsuitAttachmentItem;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltipComponents, @NotNull TooltipFlag isAdvanced) {
        tooltipComponents.add(attachment.getName().withStyle(Style.EMPTY.withColor(0xa3988d)));

        tooltipComponents.add(Component.empty());

        tooltipComponents.add(Component.literal("♦ ").withStyle(Style.EMPTY.withColor(0xb6aea6)).append(Component.translatable("tooltip.duned.stillsuit_attachment.desc").withStyle(Style.EMPTY.withColor(0xb6aea6))));
        appendMultipleLines(tooltipComponents, attachment.getDescription().withStyle(Style.EMPTY.withColor(0x675548)), 1);

        tooltipComponents.add(Component.empty());

        tooltipComponents.add(Component.translatable("item.minecraft.smithing_template.applies_to").withStyle(Style.EMPTY.withColor(0xb6aea6)));
        tooltipComponents.add(Component.literal(" ").append(attachment.armorSlot.getName().withStyle(Style.EMPTY.withColor(0x675548))));

        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
    }

    // breaks a text into multiple lines based on the \n seperator (indetation is amount of spaces at the start of each line)
    private void appendMultipleLines(@NotNull List<Component> tooltipComponents, MutableComponent text, int indetation) {
        Style style = text.getStyle();
        String string = text.getString();

        String[] lines = string.split("\n|\\\\n");
        if (indetation < 0) indetation = 0;
        for (String line : lines) {
            tooltipComponents.add(Component.literal(" ".repeat(indetation)).append(Component.literal(line).withStyle(style)));
        }
    }
}
