package com.antonyza.duned.features.thirst.client;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.registry.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DunedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientEvents {
    private static final ResourceLocation MILD_PHOSPHOR_SHADER = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "shaders/post/mild_phosphor.json");
    private static final ResourceLocation SEVERE_PHOSPHOR_SHADER = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "shaders/post/severe_phosphor.json");
    // Apply low thirst shaders
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event){
        if (event.phase == TickEvent.Phase.START){
            Minecraft mc = Minecraft.getInstance();

            if (mc.player == null || mc.level == null) return;


            MobEffectInstance phosphorEffect = mc.player.getEffect(ModEffects.PHOSPHOR.get());
            if (phosphorEffect != null){
                int phosphorAmplifier = phosphorEffect.getAmplifier();
                ResourceLocation targetShader = (phosphorAmplifier >= 1) ? SEVERE_PHOSPHOR_SHADER : MILD_PHOSPHOR_SHADER;
                String targetString = targetShader.toString();

                if (mc.gameRenderer.currentEffect() == null){ // If not loaded, load it
                    mc.gameRenderer.loadEffect(targetShader);
                }else if (!mc.gameRenderer.currentEffect().getName().equals(targetString)){ // If amplifier changed then update it
                    mc.gameRenderer.loadEffect(targetShader);
                }
            }else{
                if (mc.gameRenderer.currentEffect() != null){
                    if (mc.gameRenderer.currentEffect().getName().equals(MILD_PHOSPHOR_SHADER.toString()) || mc.gameRenderer.currentEffect().getName().equals(SEVERE_PHOSPHOR_SHADER.toString())){
                        mc.gameRenderer.shutdownEffect();
                    }
                }
            }
        }
    }
}
