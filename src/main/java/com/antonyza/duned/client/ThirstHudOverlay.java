package com.antonyza.duned.client;

import com.antonyza.duned.capabilities.ModCapabilities;
import com.antonyza.duned.config.DunedClientConfig;
import com.antonyza.duned.util.GuiUtils;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraft.client.gui.GuiGraphics;

public class ThirstHudOverlay {
    public static final IGuiOverlay HUD_THIRST = (ForgeGui gui, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight) -> {
        if (gui.getMinecraft().player == null || gui.getMinecraft().options.hideGui || gui.getMinecraft().player.isSpectator() || gui.getMinecraft().player.isCreative() || gui.getMinecraft().player.getVehicle() instanceof LivingEntity){
            return;
        }

        int thirst = 0;
        int sweat = 0;
        var cap = gui.getMinecraft().player.getCapability(ModCapabilities.PLAYER_THIRST).resolve();
        if (cap.isPresent()){
            thirst = cap.get().getThirstLevel();
            sweat = cap.get().getSweatLevel();
        }

        int x = screenWidth / 2;
        int y = screenHeight;
        int rightHeight = gui.rightHeight;
        GuiUtils.drawThirstAndSweatBars(guiGraphics, thirst, sweat, x + 81 + DunedClientConfig.THIRST_HUD_X_OFFSET.get(), y - rightHeight + DunedClientConfig.THIRST_HUD_Y_OFFSET.get());

        gui.rightHeight += 10;
    };
}