package com.antonyza.duned.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class StillsuitUpgradeItem extends Item {
    public enum Type{
        RETENTION_PERCENTAGE("tooltip.duned.stillsuit_upgrade.retention_percentage", "retention_percentage", ChatFormatting.AQUA),
        TIME_REDUCTION("tooltip.duned.stillsuit_upgrade.time_reduction", "time_reduction", ChatFormatting.YELLOW),
        WATER_CAPACITY("tooltip.duned.stillsuit_upgrade.water_capacity", "water_capacity", ChatFormatting.DARK_AQUA),
        TEMPLATE("tooltip.duned.stillsuit_upgrade.template", "", ChatFormatting.GRAY);

        public final String translationKey;
        public final String nbtKey;
        public final ChatFormatting color;
        Type(String translationKey, String nbtKey, ChatFormatting color) {
            this.translationKey = translationKey;
            this.nbtKey = nbtKey;
            this.color = color;
        }
    }

    public enum Tier{
        NONE("", ChatFormatting.WHITE),
        IRON("tooltip.duned.stillsuit_upgrade.tier.iron", ChatFormatting.WHITE),
        GOLD("tooltip.duned.stillsuit_upgrade.tier.gold", ChatFormatting.GOLD),
        DIAMOND("tooltip.duned.stillsuit_upgrade.tier.diamond", ChatFormatting.AQUA),
        NETHERITE("tooltip.duned.stillsuit_upgrade.tier.netherite", ChatFormatting.DARK_GRAY);


        public final String translationKey;
        public final ChatFormatting color;
        Tier(String translationKey, ChatFormatting color){
            this.translationKey = translationKey;
            this.color = color;
        }
    }

    public final Type type;
    public final Tier tier;

    public StillsuitUpgradeItem(Properties properties, @NotNull Type type, @NotNull Tier tier) {
        super(properties);
        this.type = type;
        this.tier = tier;
    }

    public static boolean isUpgradeItem(ItemStack stack){
        return !stack.isEmpty() && stack.getItem() instanceof StillsuitUpgradeItem upgradeItem && upgradeItem.type != Type.TEMPLATE;
    }

    // Tier difference between items upgrade1 and upgrade2
    // Returns positive integer if upgrade1 is a higher tier than upgrade2, 0 if same tier, negative else
    // Returns -1000 if either item is not an upgrade item
    public static int tierDifference(ItemStack upgrade1, ItemStack upgrade2){
        if (!isUpgradeItem(upgrade1) || !isUpgradeItem(upgrade2)) return -1000;

        StillsuitUpgradeItem item1 = (StillsuitUpgradeItem) upgrade1.getItem();
        StillsuitUpgradeItem item2 = (StillsuitUpgradeItem) upgrade2.getItem();
        return item1.tier.ordinal() - item2.tier.ordinal();
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltipComponents, @NotNull TooltipFlag isAdvanced) {
        tooltipComponents.add(Component.translatable(this.type.translationKey).withStyle(this.type.color));
        if (this.tier != Tier.NONE) {
            tooltipComponents.add(Component.empty());
            tooltipComponents.add(Component.translatable("tooltip.duned.stillsuit_upgrade.tier").append(Component.literal(":")).withStyle(ChatFormatting.GRAY));
            tooltipComponents.add(Component.literal(" ").append(Component.translatable(this.tier.translationKey).withStyle(this.tier.color)));
        }

        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
    }
}
