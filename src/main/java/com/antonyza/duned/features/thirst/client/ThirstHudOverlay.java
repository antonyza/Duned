package com.antonyza.duned.features.thirst.client;

import com.antonyza.duned.registry.ModCapabilities;
import com.antonyza.duned.config.DunedClientConfig;
import com.antonyza.duned.features.general.client.GuiUtils;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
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
        boolean evaporatingSweat = false;
        Player player = gui.getMinecraft().player;
        var cap = player.getCapability(ModCapabilities.PLAYER_THIRST).resolve();
        if (cap.isPresent()){
            thirst = cap.get().getThirstLevel();
            sweat = cap.get().getSweatLevel();
            evaporatingSweat = cap.get().willEvaporateSweat(player);
        }

        int x = screenWidth / 2;
        int y = screenHeight;
        int rightHeight = gui.rightHeight;
        GuiUtils.drawThirstAndSweatBars(guiGraphics, thirst, sweat, x + 81 + DunedClientConfig.THIRST_HUD_X_OFFSET.get(), y - rightHeight + DunedClientConfig.THIRST_HUD_Y_OFFSET.get());

        gui.rightHeight += 10;
    };
}