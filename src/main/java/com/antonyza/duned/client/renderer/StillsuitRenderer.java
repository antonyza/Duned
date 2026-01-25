package com.antonyza.duned.client.renderer;

import com.antonyza.duned.client.model.StillsuitArmorModel;
import com.antonyza.duned.item.custom.StillsuitArmorItem;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class StillsuitRenderer extends GeoArmorRenderer<StillsuitArmorItem> {
    public StillsuitRenderer() {
        super(new StillsuitArmorModel());
    }
}
