package com.antonyza.duned.features.spice;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.spice.item.SpiceMelange;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DunedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeEvents {

    // remove fresh spice nbt tag if it shouldnt oxidize when picked up (aka creative)
    @SubscribeEvent
    public static void onItemPickup(EntityItemPickupEvent event) {
        ItemStack stack = event.getItem().getItem();
        Player player = event.getEntity();

        if (stack.getItem() instanceof SpiceMelange && !SpiceMelange.shouldOxidize(stack, player)) {
            SpiceMelange.removeFreshSpiceTag(stack);
        }
    }
}
