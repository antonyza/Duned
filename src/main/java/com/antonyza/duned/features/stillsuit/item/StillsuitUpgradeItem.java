package com.antonyza.duned.features.stillsuit.item;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.stillsuit.StillsuitUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class StillsuitUpgradeItem extends Item {
    public enum Type{
        RETENTION_PERCENTAGE("tooltip.duned.stillsuit_upgrade.retention_percentage", "retention_percentage", "%", ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "item/empty_slot_percentage"), ChatFormatting.AQUA),
        TIME_REDUCTION("tooltip.duned.stillsuit_upgrade.time_reduction", "time_reduction", "s", ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "item/empty_slot_time_reduction"), ChatFormatting.YELLOW),
        WATER_CAPACITY("tooltip.duned.stillsuit_upgrade.water_capacity", "water_capacity", "mL", ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "item/empty_slot_capacity"), ChatFormatting.DARK_AQUA),
        BONUS_QUENCH_PERCENTAGE("tooltip.duned.stillsuit_upgrade.bonus_quench_percentage", "bonus_water", "%", ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "item/empty_slot_bonus_quench_percentage"), ChatFormatting.BLUE),
        TEMPLATE("tooltip.duned.stillsuit_upgrade.template", "", "", ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "item/empty_slot_stillsuit_upgrade"), ChatFormatting.GRAY);

        public final String translationKey;
        public final String nbtKey;
        public final String unit;
        public final ResourceLocation emptyTexture;
        public final ChatFormatting color;
        Type(String translationKey, String nbtKey, String unit, ResourceLocation emptyTexture, ChatFormatting color) {
            this.translationKey = translationKey;
            this.nbtKey = nbtKey;
            this.unit = unit;
            this.emptyTexture = emptyTexture;
            this.color = color;
        }
    }

    public enum Tier{
        NONE("", ChatFormatting.WHITE), // used for template only and when an upgrade isnt installed
        SINGLE("", ChatFormatting.BLUE), // used for single tier upgrades (bonus quench percentage)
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

    public static boolean isUpgradeItem(@NotNull ItemStack stack){
        return !stack.isEmpty() && stack.getItem() instanceof StillsuitUpgradeItem upgradeItem && upgradeItem.type != Type.TEMPLATE;
    }

    public boolean isBetterThan(@NotNull Tier otherTier){
        return this.tier.ordinal() > otherTier.ordinal();
    }


    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltipComponents, @NotNull TooltipFlag isAdvanced) {
        tooltipComponents.add(Component.translatable(this.type.translationKey).withStyle(this.type.color));
        if (this.tier != Tier.NONE && this.tier != Tier.SINGLE) {
            tooltipComponents.add(Component.empty());
            tooltipComponents.add(Component.translatable("tooltip.duned.stillsuit_upgrade.tier").append(Component.literal(":")).withStyle(ChatFormatting.GRAY));

            // upgrade value
            int upgradeValue = StillsuitUtils.getUpgradeValue(this.type, this.tier);
            MutableComponent tierText = Component.literal(" ").append(Component.translatable(this.tier.translationKey)); // name
            String sign = this.type == Type.TIME_REDUCTION ? "-" : "+"; // sign
            tierText.append(Component.literal(" (" + sign + upgradeValue + this.type.unit + ")")); // value
            tooltipComponents.add(tierText.withStyle(this.tier.color));
        }else if (this.tier == Tier.SINGLE){
            tooltipComponents.add(Component.empty());
            tooltipComponents.add(Component.translatable("tooltip.duned.stillsuit_upgrade.tier.single").append(Component.literal(":")).withStyle(ChatFormatting.GRAY));

            int upgradeValue = StillsuitUtils.getUpgradeValue(this.type, this.tier);
            tooltipComponents.add(Component.literal(" +" + upgradeValue + this.type.unit + " ").append(Component.translatable("tooltip.duned.stillsuit_upgrade.quench.desc1")).withStyle(this.tier.color));
            tooltipComponents.add(Component.literal(" ").append(Component.translatable("tooltip.duned.stillsuit_upgrade.quench.desc2")).withStyle(this.tier.color));
        }

        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
    }
}
