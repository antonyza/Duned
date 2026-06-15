package com.antonyza.duned.registry;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.general.effect.HydrationEffect;
import com.antonyza.duned.features.general.effect.LimpingEffect;
import com.antonyza.duned.features.general.effect.PhosphorEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEffects{
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, DunedMod.MOD_ID);

    public static final RegistryObject<MobEffect> PHOSPHOR = EFFECTS.register("phosphor",
            () -> new PhosphorEffect(MobEffectCategory.HARMFUL, 0x312463));

    public static final RegistryObject<MobEffect> HYDRATION = EFFECTS.register("hydration",
            () -> new HydrationEffect(MobEffectCategory.BENEFICIAL, 0x8fcdde));

    public static final RegistryObject<MobEffect> LIMPING = EFFECTS.register("limping",
            () -> new LimpingEffect(MobEffectCategory.HARMFUL, 0x8B7355));

    public static void register(IEventBus eventBus) {
        EFFECTS.register(eventBus);
    }
}