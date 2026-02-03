package com.antonyza.duned.item.custom;

import com.antonyza.duned.client.renderer.StillsuitRenderer;
import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.util.GeneralUtils;
import com.antonyza.duned.util.StillsuitUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public class StillsuitArmorItem extends ArmorItem implements GeoItem {
    // FOR MODEL/ANIMATIONS
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(new AnimationController<>(this, "controller", 0, this::predicate));
    }
    private PlayState predicate(AnimationState<StillsuitArmorItem> event){
        if (event.isMoving()){
            event.getController().setAnimation(RawAnimation.begin().thenLoop("animation.stillsuit.moving"));
            return PlayState.CONTINUE;
        }

        event.getController().setAnimation(RawAnimation.begin().thenLoop("animation.stillsuit.idle"));
        return PlayState.CONTINUE;
    }


    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer){
        consumer.accept(new IClientItemExtensions() {
            private StillsuitRenderer renderer;

            @Override
            public @org.jetbrains.annotations.NotNull HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original){
                if (this.renderer == null){
                    this.renderer = new StillsuitRenderer();
                }

                this.renderer.prepForRender(entity, stack, slot, original);
                return this.renderer;
            }
        });
    }

    public StillsuitArmorItem(ArmorMaterial material, Type type, Properties properties){
        super(material, type, properties);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache(){
        return this.cache;
    }



    // Stillsuit stats
    private static final String STILLSUIT_NBT = "stillsuit_stats";

    @Nullable
    private CompoundTag getStillsuitTag(ItemStack stack){ // FOR GETTERS
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(STILLSUIT_NBT)){
            return tag.getCompound(STILLSUIT_NBT);
        }
        return null;
    }

    private CompoundTag getOrCreateStillsuitTag(ItemStack stack){ // FOR SETTERS
        return stack.getOrCreateTagElement(STILLSUIT_NBT);
    }

    public int getRetentionPercentage(ItemStack stack){
        if (stack.isEmpty()) return 0;

        CompoundTag tag = getStillsuitTag(stack);
        if (tag != null && tag.contains("percentage")){
            return tag.getInt("percentage");
        }

        // Default otherwise
        int configValue = StillsuitUtils.getDefaultPercentage(this.getType().getSlot());
        return GeneralUtils.capInside(0, configValue, 100);
    }
    public void setRetentionPercentage(ItemStack stack, int percentage){
        if (stack.isEmpty()) return;

        CompoundTag tag = getOrCreateStillsuitTag(stack);
        tag.putInt("percentage", GeneralUtils.capInside(0, percentage, 100));
    }


    public int getTimeReduction(ItemStack stack){
        if (stack.isEmpty()) return 0;

        CompoundTag tag = getStillsuitTag(stack);
        if (tag != null && tag.contains("timeReduction")){
            return tag.getInt("timeReduction");
        }

        int configValue = StillsuitUtils.getDefaultTimeReduction(this.getType().getSlot());
        int sweatProcessTime = DunedConfig.SWEAT_PROCESS_TIME.get();
        return GeneralUtils.capInside(0, configValue, sweatProcessTime);
    }
    public void setTimeReduction(ItemStack stack, int timeReduction){
        if (stack.isEmpty()) return;

        CompoundTag tag = getOrCreateStillsuitTag(stack);
        int sweatProcessTime = DunedConfig.SWEAT_PROCESS_TIME.get();
        tag.putInt("timeReduction", GeneralUtils.capInside(0, timeReduction, sweatProcessTime));
    }


    public int getCapacity(ItemStack stack){
        if (stack.isEmpty()) return 0;

        CompoundTag tag = getStillsuitTag(stack);
        if (tag != null && tag.contains("capacity")){
            return tag.getInt("capacity");
        }

        return StillsuitUtils.getDefaultCapacity(this.getType().getSlot()); // in mL
    }
    public void setCapacity(ItemStack stack, int capacity){
        if (stack.isEmpty()) return;

        CompoundTag tag = getOrCreateStillsuitTag(stack);
        tag.putInt("capacity", Math.max(0, capacity));
    }


    public int getWaterStored(ItemStack stack){
        if (stack.isEmpty()) return 0;

        CompoundTag tag = getStillsuitTag(stack);
        if (tag != null && tag.contains("waterStored")){
            return tag.getInt("waterStored");
        }

        return 0;
    }
    public void setWaterStored(ItemStack stack, int amount){
        if (stack.isEmpty()) return;

        CompoundTag tag = getOrCreateStillsuitTag(stack);
        int max = getCapacity(stack);

        tag.putInt("waterStored", GeneralUtils.capInside(0, amount, max));
    }
    // Returns excess amount
    // Positive = overflow, negative = underflow
    public int addWater(ItemStack stack, int amount){
        if (stack.isEmpty()) return amount;

        int current = getWaterStored(stack);
        int max = getCapacity(stack);

        int originalAmount = current + amount;
        int cappedAmount = GeneralUtils.capInside(0, originalAmount, max);;

        setWaterStored(stack, cappedAmount);
        return originalAmount - cappedAmount; // return negative as well
    }
}
