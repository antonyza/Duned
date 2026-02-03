package com.antonyza.duned.client.renderer;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.item.custom.SpiceMelange;
import com.antonyza.duned.util.GeneralUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.IItemDecorator;


public class SpiceItemDecorator implements IItemDecorator {
    @Override
    public boolean render(GuiGraphics guiGraphics, Font font, ItemStack stack, int x, int y) {

        Level level = Minecraft.getInstance().level;
        if (level == null) return false;
        long ticksToOxidation = SpiceMelange.getTicksToOxidation(stack, level);
        long maxTicks = DunedConfig.SPICE_OXIDATION_DAYS.get() * 24000L;
        float progress = (float)(maxTicks - ticksToOxidation) / (float)maxTicks;
        progress = GeneralUtils.capInside(0.0f, progress, 1.0f);

        TextureAtlasSprite freshSprite = Minecraft.getInstance()
                .getModelManager()
                .getAtlas(TextureAtlas.LOCATION_BLOCKS)
                .getSprite(ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "item/spice_melange_fresh"));



        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        guiGraphics.setColor(1.0f, 1.0f, 1.0f, progress); // alpha
        guiGraphics.blit(x, y, 20, 16, 16, freshSprite);
        guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);

        RenderSystem.disableBlend();

        return true;

    }

}