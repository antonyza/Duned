package com.antonyza.duned.item.custom;

import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.item.ModItems;
import com.antonyza.duned.util.GeneralUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

public class SpiceMelange extends Item {
    public static final int COLOR_FRESH = 0xE85FFF;
    public static final int COLOR_OXIDIZED = 0xb45a40;

    public SpiceMelange(Properties properties) {
        super(properties);
    }


    @Override
    public void onCraftedBy(ItemStack stack, Level level, Player player){
        initFreshSpiceTag(stack, level);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected){
        if (level.isClientSide) return;
        initFreshSpiceTag(stack, level); // Ensure tag exists for fresh spice

        if (!isOxidized(stack)){
            if (getTicksToOxidation(stack, level) <= 0){
                oxidize(stack, entity, slotId);
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents, TooltipFlag isAdvanced){
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
        if (isOxidized(stack)) return;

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

        // Mod name not displaying for some reason when in inventory (with nbt)
        if (hasNBT(stack)){
            GeneralUtils.addModNameToTooltip(tooltipComponents, tooltipComponents.size());
        }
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
        if (stack.isEmpty() || isOxidized(stack)){
            return 0;
        }
        if (level == null || !hasNBT(stack)){
            return DunedConfig.SPICE_OXIDATION_DAYS.get() * 24000; // For inventory display default
        }

        long creationDayTicks = stack.getTag().getLong("creationDay") * 24000L; // In ticks
        long currentDayTicks = level.getDayTime();
        long ageTicks = currentDayTicks - creationDayTicks;
        long maxAgeTicks = DunedConfig.SPICE_OXIDATION_DAYS.get() * 24000L;

        return Math.max(0, maxAgeTicks - ageTicks);
    }

    public static boolean isOxidized(ItemStack stack){
        return stack.getItem() == ModItems.SPICE_MELANGE_OXIDIZED.get();
    }




    private void initFreshSpiceTag(ItemStack stack, Level level){
        if (isOxidized(stack) || hasNBT(stack)) return;

        CompoundTag tag = stack.getOrCreateTag();
        tag.putLong("creationDay", getCurrentDay(level));
    }

    private static boolean hasNBT(ItemStack stack){
        return stack.hasTag() && stack.getTag() != null && stack.getTag().contains("creationDay");
    }

    private long getCurrentDay(Level level){
        if (level == null) return 0;
        return level.getDayTime() / 24000L; // In game time
    }
}
