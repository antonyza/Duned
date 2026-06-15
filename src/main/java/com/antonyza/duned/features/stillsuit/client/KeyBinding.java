package com.antonyza.duned.features.stillsuit.client;

import com.antonyza.duned.DunedMod;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public class KeyBinding {
    public static final String KEY_CATEGORY_DUNED = DunedMod.MOD_ID;
    public static final String KEY_OPEN_STILLSUIT_DIAGNOSTIC = "key.duned.open_stillsuit_diagnostic";

    public static final KeyMapping OPEN_STILLSUIT_DIAGNOSTIC = new KeyMapping(
            KEY_OPEN_STILLSUIT_DIAGNOSTIC,
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_O,
            KEY_CATEGORY_DUNED
    );
}
