package com.antonyza.duned.features.solar.block.model;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.solar.block.entity.SolarPanelBlockEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class SolarPanelModel extends GeoModel<SolarPanelBlockEntity> {



    @Override
    public ResourceLocation getModelResource(SolarPanelBlockEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "geo/block/solar_panel.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(SolarPanelBlockEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/block/solar_panel.png");
    }

    @Override
    public ResourceLocation getAnimationResource(SolarPanelBlockEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "animations/block/solar_panel.animation.json");
    }

    // solar panel rotation
    @Override
    public void setCustomAnimations(SolarPanelBlockEntity animatable, long instanceId, AnimationState<SolarPanelBlockEntity> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);

        CoreGeoBone panel = getAnimationProcessor().getBone("panel");
        if (panel != null) {
            // --- Y-Axis Smooth Rotation (Yaw) ---
            float targetYaw = animatable.getTargetAngle();
            float currentYaw = animatable.getVisualAngle();
            float diffYaw = Mth.wrapDegrees(targetYaw - currentYaw);
            float smoothYaw = Mth.wrapDegrees(currentYaw + diffYaw * 0.025f);

            animatable.setVisualAngle(smoothYaw);
            panel.setRotY((float) Math.toRadians(-smoothYaw));

            // --- X-Axis Smooth Tilt (Pitch) ---
            float targetPitch = animatable.getTargetPitch();
            float currentPitch = animatable.getVisualPitch();
            float diffPitch = Mth.wrapDegrees(targetPitch - currentPitch);
            float smoothPitch = Mth.wrapDegrees(currentPitch + diffPitch * 0.025f);

            animatable.setVisualPitch(smoothPitch);
            panel.setRotX((float) Math.toRadians(-smoothPitch));
        }
    }
}
