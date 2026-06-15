package com.antonyza.duned.features.stillsuit.block.model;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.stillsuit.block.entity.StillsuitUpgraderBlockEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class StillsuitUpgraderModel extends GeoModel<StillsuitUpgraderBlockEntity> {
    @Override
    public ResourceLocation getModelResource(StillsuitUpgraderBlockEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "geo/block/stillsuit_upgrader.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(StillsuitUpgraderBlockEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/block/stillsuit_upgrader.png");
    }

    @Override
    public ResourceLocation getAnimationResource(StillsuitUpgraderBlockEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "animations/block/stillsuit_upgrader.animation.json");
    }
}
