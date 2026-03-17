package com.antonyza.duned.item.custom;

import com.antonyza.duned.DunedMod;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.SmithingTemplateItem;

import java.util.List;

public class StillsuitSmithingTemplateItem extends SmithingTemplateItem {
    private static final ChatFormatting TITLE_FORMAT = ChatFormatting.GRAY;
    private static final ChatFormatting DESCRIPTION_FORMAT = ChatFormatting.BLUE;

    private static final Component STILLSUIT_UPGRADE_APPLIES_TO = Component.translatable("item.duned.stillsuit_smithing_template.applies_to").withStyle(DESCRIPTION_FORMAT);
    private static final Component STILLSUIT_UPGRADE_INGREDIENTS = Component.translatable("item.duned.stillsuit_smithing_template.ingredients").withStyle(DESCRIPTION_FORMAT);
    private static final Component STILLSUIT_UPGRADE_DESCRIPTION = Component.translatable("item.duned.stillsuit_smithing_template.description").withStyle(TITLE_FORMAT);
    private static final Component STILLSUIT_UPGRADE_BASE_SLOT_DESCRIPTION = Component.translatable("item.duned.stillsuit_smithing_template.base_slot_description");
    private static final Component STILLSUIT_UPGRADE_ADDITIONS_SLOT_DESCRIPTION = Component.translatable("item.duned.stillsuit_smithing_template.additions_slot_description");

    private static final List<ResourceLocation> EMPTY_ARMOR_SLOTS = List.of(
            ResourceLocation.withDefaultNamespace("item/empty_armor_slot_helmet"),
            ResourceLocation.withDefaultNamespace("item/empty_armor_slot_chestplate"),
            ResourceLocation.withDefaultNamespace("item/empty_armor_slot_leggings"),
            ResourceLocation.withDefaultNamespace("item/empty_armor_slot_boots")
    );

    private static final List<ResourceLocation> EMPTY_ADDITIONS_SLOT = List.of(
            ResourceLocation.withDefaultNamespace("item/empty_slot_redstone_dust")
    );

    public StillsuitSmithingTemplateItem() {
        super(STILLSUIT_UPGRADE_APPLIES_TO, STILLSUIT_UPGRADE_INGREDIENTS, STILLSUIT_UPGRADE_DESCRIPTION, STILLSUIT_UPGRADE_BASE_SLOT_DESCRIPTION, STILLSUIT_UPGRADE_ADDITIONS_SLOT_DESCRIPTION, EMPTY_ARMOR_SLOTS, EMPTY_ADDITIONS_SLOT);
    }
}
