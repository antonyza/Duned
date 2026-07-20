package com.antonyza.duned.features.solar.block.renderer;

import com.antonyza.duned.features.solar.block.entity.SolarPanelBlockEntity;
import com.antonyza.duned.features.solar.block.model.SolarPanelModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class SolarPanelRenderer extends GeoBlockRenderer<SolarPanelBlockEntity> {
    public SolarPanelRenderer(BlockEntityRendererProvider.Context context) {
        super(new SolarPanelModel());
    }
}
