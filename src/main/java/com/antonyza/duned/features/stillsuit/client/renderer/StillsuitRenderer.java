package com.antonyza.duned.features.stillsuit.client.renderer;

import com.antonyza.duned.features.stillsuit.client.model.StillsuitArmorModel;
import com.antonyza.duned.features.stillsuit.item.StillsuitArmorItem;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class StillsuitRenderer extends GeoArmorRenderer<StillsuitArmorItem> {
    public StillsuitRenderer() {
        super(new StillsuitArmorModel());
    }
}
