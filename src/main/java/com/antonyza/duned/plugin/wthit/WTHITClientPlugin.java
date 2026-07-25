package com.antonyza.duned.plugin.wthit;

import com.antonyza.duned.features.campfirepot.block.BoilingPotBlock;
import com.antonyza.duned.features.campfirepot.block.CampfirePotBlock;
import com.antonyza.duned.features.campfirepot.block.SpicyCampfireBlock;
import mcp.mobius.waila.api.IClientRegistrar;
import mcp.mobius.waila.api.IWailaClientPlugin;

public class WTHITClientPlugin implements IWailaClientPlugin {

    @Override
    public void register(IClientRegistrar registrar) {
        registrar.body(new WTHITSpicyCampfireBlockTooltipProvider(), SpicyCampfireBlock.class);

        registrar.body(new WTHITBoilingPotBlockTooltipProvider(), BoilingPotBlock.class);

        registrar.body(new WTHITCampfirePotBlockTooltipProvider(), CampfirePotBlock.class);
        registrar.head(new WTHITCampfirePotBlockTooltipProvider(), CampfirePotBlock.class);
    }
}
