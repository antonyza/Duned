package com.antonyza.duned.features.transmutation.item;

import com.antonyza.duned.features.transmutation.ModStrands;
import com.antonyza.duned.features.transmutation.SpiceWeavingStrand;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class SpiceMassItem extends Item {
    public static final String STRANDS_KEY = "Strands";

    public SpiceMassItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltipComponents, @NotNull TooltipFlag isAdvanced) {
        if (!hasStrands(stack)) {
            tooltipComponents.add(Component.translatable("tooltip.duned.spice_mass.unbound").withStyle(ChatFormatting.GRAY));
            return;
        }

        tooltipComponents.add(Component.translatable("tooltip.duned.spice_mass.bound").withStyle(ChatFormatting.GOLD));
        tooltipComponents.add(Component.empty());
        tooltipComponents.add(Component.translatable("tooltip.duned.spice_mass.strands").append(":").withStyle(ChatFormatting.GRAY));
        for (SpiceWeavingStrand strand : getStrands(stack)) {
            tooltipComponents.add(Component.translatable(strand.getDescriptionId())
                    .withStyle(Style.EMPTY.withColor(strand.getHexColor())));
        }

        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
    }

    public static ItemStack addStrand(ItemStack originalStack, @Nullable SpiceWeavingStrand strand) {
        ItemStack result = originalStack.copy();
        result.setCount(1);
        if (strand == null) return result;

        CompoundTag tag = result.getOrCreateTag();
        ListTag list = tag.contains(STRANDS_KEY, Tag.TAG_LIST) ? tag.getList(STRANDS_KEY, Tag.TAG_STRING) : new ListTag();
        String strandName = strand.getSerializedName();

        // Prevent duplicate strands
        boolean exists = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.getString(i).equalsIgnoreCase(strandName)) {
                exists = true;
                break;
            }
        }

        if (!exists) {
            list.add(StringTag.valueOf(strandName));
        }

        tag.put(STRANDS_KEY, list);
        return result;
    }


    public static List<SpiceWeavingStrand> getStrands(ItemStack stack) {
        List<SpiceWeavingStrand> strands = new ArrayList<>();
        if (!stack.hasTag() || !(stack.getItem() instanceof SpiceMassItem)) return strands;

        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(STRANDS_KEY, Tag.TAG_LIST)) {
            ListTag list = tag.getList(STRANDS_KEY, Tag.TAG_STRING);
            for (int i = 0; i < list.size(); i++) {
                SpiceWeavingStrand strand = ModStrands.getByName(list.getString(i));
                if (strand != null) {
                    strands.add(strand);
                }
            }
        }
        return strands;
    }

    public static boolean hasStrands(ItemStack stack) {
        if (!stack.hasTag() || !(stack.getItem() instanceof SpiceMassItem)) return false;

        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(STRANDS_KEY, Tag.TAG_LIST)) {
            ListTag list = tag.getList(STRANDS_KEY, Tag.TAG_STRING);
            for (int i = 0; i < list.size(); i++) {
                SpiceWeavingStrand strand = ModStrands.getByName(list.getString(i));
                if (strand != null) {
                    return true;
                }
            }
        }

        return false;
    }

    public static boolean hasStrand(ItemStack stack, SpiceWeavingStrand strandToCheck) {
        if (strandToCheck == null || stack.isEmpty() || !(stack.getItem() instanceof SpiceMassItem)) {
            return false;
        }

        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(STRANDS_KEY, Tag.TAG_LIST)) {
            return false;
        }

        String targetId = strandToCheck.getSerializedName(); // e.g. "duned:wood"
        ListTag list = tag.getList(STRANDS_KEY, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            String storedName = list.getString(i);

            // direct string match ("duned:wood" == "duned:wood")
            if (storedName.equalsIgnoreCase(targetId)) {
                return true;
            }

            // fallback: handles un-namespaced strings (e.g. "wood" matching "duned:wood")
            SpiceWeavingStrand strand = ModStrands.getByName(storedName);
            if (strand == strandToCheck) { // Reference equality (==)
                return true;
            }
        }

        return false;
    }


    public static boolean isBounded(ItemStack stack) {
        if (!(stack.getItem() instanceof SpiceMassItem)) return false;
        return hasStrands(stack);
    }

    public static boolean isUnbounded(ItemStack stack) {
        if (!(stack.getItem() instanceof SpiceMassItem)) return false;
        return !hasStrands(stack);
    }
}
