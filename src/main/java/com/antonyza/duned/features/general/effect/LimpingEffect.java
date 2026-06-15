package com.antonyza.duned.features.general.effect;

import com.antonyza.duned.config.DunedConfig;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class LimpingEffect extends MobEffect {

    public LimpingEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }


    private static final UUID LIMPING_SPEED_MODIFIER_UUID = UUID.fromString("1207DE5E-7CE8-3230-940E-574C1F189890");
    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide) {
            MobEffectInstance activeEffect = entity.getEffect(this);
            if (activeEffect == null) return;

            // disable sprinting
            entity.setSprinting(false);

            // prevent jumping in stillsuit forge events


            // LIMPING PHASES (slowness)
            int ticksLeft = activeEffect.getDuration();
            int maxTicks = DunedConfig.STILLSUIT_STILLPADS_MAX_LIMPING.get() * 20;
            int segment = maxTicks / 3; // each limping phase is 1 segment (one third of max ticks)

            AttributeInstance speedAttr = entity.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speedAttr != null){
                speedAttr.removeModifier(LIMPING_SPEED_MODIFIER_UUID);

                double speedReduction = 0;
                if (ticksLeft > segment * 2) {
                    // Phase 1: Stun
                    speedReduction = -0.6;
                }
                else if (ticksLeft > segment) {
                    // Phase 2: Jitter
                    if (ticksLeft % 8 > 4) {
                        speedReduction = -0.45;
                    }
                }
                else {
                    // Phase 3: Healing
                    speedReduction = -0.15;
                }

                if (speedReduction != 0){
                    speedAttr.addTransientModifier(new AttributeModifier(LIMPING_SPEED_MODIFIER_UUID, "Limping Speed Modifier", speedReduction, AttributeModifier.Operation.MULTIPLY_TOTAL));
                }

                // sound of bones in stillsuit client events
            }
        }
    }


    @Override
    public void removeAttributeModifiers(LivingEntity entity, @NotNull AttributeMap attributeMap, int amplifier) {
        AttributeInstance speedAttr = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) speedAttr.removeModifier(LIMPING_SPEED_MODIFIER_UUID);

        entity.setSprinting(true);

        super.removeAttributeModifiers(entity, attributeMap, amplifier);
    }
}
