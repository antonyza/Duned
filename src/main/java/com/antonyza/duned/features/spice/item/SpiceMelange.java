package com.antonyza.duned.features.spice.item;

import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;

public class SpiceMelange extends Item {

    public static final int DAYS_TO_OXIDIZE = 1;
    public static final int TICKS_TO_OXIDIZE = DAYS_TO_OXIDIZE * 24000;

    public SpiceMelange(Properties properties) {
        super(properties);
    }


    @Override
    public void onCraftedBy(@NotNull ItemStack stack, @NotNull Level level, @NotNull Player player){
        if (shouldOxidize(stack, player)) initFreshSpiceTag(stack, level);
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, Level level, @NotNull Entity entity, int slotId, boolean isSelected){
        if (level.isClientSide) return;

        // spice may not tick for creative players if true in config
        if (!shouldOxidize(stack, entity)) {
            removeFreshSpiceTag(stack);
            return;
        }

        // reinit if survival or if tag missing
        if (!hasNBT(stack) && !isOxidized(stack)){
            initFreshSpiceTag(stack, level);
        }

        // oxidize
        if (!isOxidized(stack)){
            if (getTicksToOxidation(stack, level) <= 0){
                oxidize(stack, entity, slotId);
            }
        }
    }


    // add tag when item entity spawns from mining
    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        Level level = entity.level();
        if (!level.isClientSide && !isOxidized(stack) && !hasNBT(stack)) {
            initFreshSpiceTag(stack, level);
        }
        return super.onEntityItemUpdate(stack, entity);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltipComponents, @NotNull TooltipFlag isAdvanced){
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
        if (isOxidized(stack) || !hasNBT(stack)) return;

        long ticksToOxidation = getTicksToOxidation(stack, level);
        Component time;
        if (ticksToOxidation >= 24000L){
            time = Component.literal(ticksToOxidation / 24000L + "d");
        }else if (ticksToOxidation >= 1000L){
            time = Component.literal(ticksToOxidation / 1000L + "h");
        }else{
            time = Component.literal(ticksToOxidation / 20L + "s");
        }

        tooltipComponents.add(Component.translatable("item.duned.spice_melange.tooltip")
                .append(time)
                .withStyle(ChatFormatting.LIGHT_PURPLE));
    }


    public static boolean shouldOxidize(ItemStack stack, Entity entity){
        if (isOxidized(stack)) return false;

        if (entity instanceof Player player){
            return DunedConfig.OXIDIZE_SPICE_IN_CREATIVE.get() || !player.getAbilities().instabuild;
        }
        return true; // for other entities
    }

    public static void oxidize(ItemStack freshStack, Entity entity, int slotId){
        if (freshStack.isEmpty() || slotId < 0) return;
        if (entity instanceof Player player){
            ItemStack oxidizedStack = new ItemStack(ModItems.SPICE_MELANGE_OXIDIZED.get());
            oxidizedStack.setCount(freshStack.getCount());

            player.getInventory().setItem(slotId, oxidizedStack);
            player.playNotifySound(SoundEvents.SAND_BREAK, player.getSoundSource(), 0.5F, 1.0F);
        }
    }

    public static long getTicksToOxidation(ItemStack stack, Level level){
        if (isOxidized(stack)){
            return 0;
        }
        if (level == null || !hasNBT(stack)){
            return TICKS_TO_OXIDIZE; // For inventory display default
        }

        assert stack.getTag() != null;
        long creationDayTicks = stack.getTag().getLong("creationDay") * 24000L; // In ticks
        long currentDayTicks = level.getDayTime();
        long ageTicks = currentDayTicks - creationDayTicks;

        return Math.max(0, TICKS_TO_OXIDIZE - ageTicks);
    }

    public static boolean isOxidized(@NotNull ItemStack stack){
        return stack.getItem() == ModItems.SPICE_MELANGE_OXIDIZED.get();
    }

    public static boolean isFresh(@NotNull ItemStack stack){
        return stack.getItem() == ModItems.SPICE_MELANGE_FRESH.get();
    }

    public static boolean hasNBT(ItemStack stack){
        return stack.hasTag() && stack.getTag() != null && stack.getTag().contains("creationDay");
    }



    public static void initFreshSpiceTag(ItemStack stack, Level level){
        if (isOxidized(stack)) return;

        CompoundTag tag = stack.getOrCreateTag();
        tag.putLong("creationDay", getCurrentDay(level));
    }
    public static void removeFreshSpiceTag(ItemStack stack){
        if (!hasNBT(stack)) return;

        CompoundTag tag = stack.getTag();
        assert tag != null;
        tag.remove("creationDay");
        if (tag.isEmpty()){
            stack.setTag(null);
        }
    }

    public static long getCurrentDay(Level level){
        if (level == null) return 0;
        return level.getDayTime() / 24000L; // In game time
    }
}
