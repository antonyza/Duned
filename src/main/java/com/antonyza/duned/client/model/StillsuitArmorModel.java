package com.antonyza.duned.client.model;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.item.custom.StillsuitArmorItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class StillsuitArmorModel extends GeoModel<StillsuitArmorItem> {
    @Override
    public ResourceLocation getModelResource(StillsuitArmorItem object){
        return ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "geo/item/stillsuit.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(StillsuitArmorItem object) {
        return ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/armor/stillsuit.png");
    }

    @Override
    public ResourceLocation getAnimationResource(StillsuitArmorItem object){
        return ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "animations/item/stillsuit.animation.json");
    }
}
