package com.antonyza.duned.plugin.appleskin;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.registry.ModCapabilities;
import com.antonyza.duned.config.DunedClientConfig;
import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.features.thirst.ThirstUtils;
import com.antonyza.duned.features.general.client.GuiUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.GuiOverlayManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import squeek.appleskin.ModConfig;
import squeek.appleskin.helpers.TextureHelper;
import squeek.appleskin.util.IntPoint;

import java.util.Random;
import java.util.Vector;

@OnlyIn(Dist.CLIENT)
public class ThirstAppleskinHUDPlugin {

    private static float unclampedFlashAlpha = 0.0F;
    private static float flashAlpha = 0.0F;
    private static byte alphaDir = 1;
    private static final Random random = new Random();
    public static final Vector<IntPoint> thirstBarOffsets = new Vector<>();
    private static int capturedRightHeight = 39; // Height offset for thirst overlay. Captured correctly during preRender

    static final ResourceLocation THIRST_OVERLAY = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "thirst");
    static final ResourceLocation EXHAUSTION = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "textures/gui/appleskin/exhaustion.png");

    public static void init() {
        MinecraftForge.EVENT_BUS.register(new ThirstAppleskinHUDPlugin());
    }

    @SubscribeEvent
    public void onRenderGuiOverlayPre(RenderGuiOverlayEvent.Pre event) {
        if (event.getOverlay() == GuiOverlayManager.findOverlay(THIRST_OVERLAY)) {
            Minecraft mc = Minecraft.getInstance();
            ForgeGui gui = (ForgeGui)mc.gui;
            capturedRightHeight = gui.rightHeight;

            if (mc.player == null) return;
            boolean isMounted = mc.player.getVehicle() instanceof LivingEntity;
            boolean isAlive = mc.player.isAlive();
            if (isAlive && ModConfig.SHOW_FOOD_EXHAUSTION_UNDERLAY.get() && !isMounted && !mc.options.hideGui && gui.shouldDrawSurvivalElements()) {
                renderExhaustion(event.getGuiGraphics(), capturedRightHeight);
            }
        }
    }

    @SubscribeEvent
    public void onRenderGuiOverlayPost(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay() == GuiOverlayManager.findOverlay(THIRST_OVERLAY)) {
            Minecraft mc = Minecraft.getInstance();
            ForgeGui gui = (ForgeGui)mc.gui;
            if (mc.player == null) return;

            boolean isMounted = mc.player.getVehicle() instanceof LivingEntity;
            boolean isAlive = mc.player.isAlive();
            if (isAlive && !isMounted && !mc.options.hideGui && gui.shouldDrawSurvivalElements()) {
                renderThirstOverlay(event.getGuiGraphics(), mc.gui.getGuiTicks(), capturedRightHeight);
            }
        }
    }

    public static void renderExhaustion(GuiGraphics guiGraphics, int heightOffset) {
        if (!shouldRenderAnyOverlays()) return;
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) return;

        float exhaustion = 0.0F;
        var cap = player.getCapability(ModCapabilities.PLAYER_THIRST).resolve();
        if (cap.isPresent()){
            exhaustion = cap.get().getExhaustionLevel();
        }

        int right = mc.getWindow().getGuiScaledWidth() / 2 + 91 + DunedClientConfig.THIRST_HUD_X_OFFSET.get();
        int top = mc.getWindow().getGuiScaledHeight() - heightOffset + DunedClientConfig.THIRST_HUD_Y_OFFSET.get();

        drawExhaustionOverlay(exhaustion, guiGraphics, right, top);
    }

    public static void drawExhaustionOverlay(float exhaustion, GuiGraphics guiGraphics, int right, int top) {
        RenderSystem.setShaderTexture(0, EXHAUSTION);

        float maxExhaustion = (float) DunedConfig.MAX_EXHAUSTION.get().doubleValue();
        float ratio = Math.min(1.0F, Math.max(0.0F, exhaustion / maxExhaustion));
        int width = (int)(ratio * 81.0F);
        int height = 9;
        int u = 81 - width;


        enableAlpha(0.75F);
        guiGraphics.blit(EXHAUSTION, right - width, top, u, 0, width, height, 81, 9);
        disableAlpha();

        RenderSystem.setShaderTexture(0, TextureHelper.MC_ICONS);
    }

    public static void renderThirstOverlay(GuiGraphics guiGraphics, int ticks, int heightOffset) {
        if (!shouldRenderAnyOverlays()) return;
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) return;

        ItemStack heldItem = player.getMainHandItem();
        if (ModConfig.SHOW_FOOD_VALUES_OVERLAY_WHEN_OFFHAND.get() && !ThirstUtils.isDrinkable(heldItem)) {
            heldItem = player.getOffhandItem();
        }
        if (heldItem.isEmpty() || !ThirstUtils.isDrinkable(heldItem)) {
            resetFlash();
            return;
        }

        int thirstRestored = ThirstUtils.getPlayerThirstValue(player, heldItem);
        int currentThirst = 0;
        int currentSweat = 0;
        var cap = player.getCapability(ModCapabilities.PLAYER_THIRST).resolve();
        if (cap.isPresent()) {
            currentThirst = cap.get().getThirstLevel();
            currentSweat = cap.get().getSweatLevel();
        }

        int right = mc.getWindow().getGuiScaledWidth() / 2 + 90 + DunedClientConfig.THIRST_HUD_X_OFFSET.get();
        int top = mc.getWindow().getGuiScaledHeight() - heightOffset + DunedClientConfig.THIRST_HUD_Y_OFFSET.get();

        generateThirstBarOffsets(top, right, ticks, currentThirst);
        drawThirstOverlay(thirstRestored, currentThirst, currentSweat, guiGraphics, right, top, flashAlpha);
    }

    public static void drawThirstOverlay(int thirstRestored, int thirstLevel, int sweatLevel, GuiGraphics guiGraphics, int right, int top, float alpha) {
        if (thirstRestored == 0) return; // Thirst restored may be positive or negative
        enableAlpha(alpha);

        int modifiedThirst = Math.max(0, Math.min(20, thirstLevel + thirstRestored));

        // Maintain correct order in case of negative restoration value
        int startThirstBars;
        int endThirstBars;
        if (thirstRestored > 0) { // Current thirst < modified thirst
            startThirstBars = (int) Math.floor((float) thirstLevel / 2.0F);
            endThirstBars = (int) Math.ceil((float) modifiedThirst / 2.0F);
        }else{ // Modified thirst <  current thirst
            startThirstBars = (int) Math.floor((float) modifiedThirst / 2.0F);
            endThirstBars = (int) Math.ceil((float) thirstLevel / 2.0F);
        }
        int iconSize = 9;

        // Logic is: for positive restoration values use the positive (normal) thirst icons, for negative use the negative thirst icons
        for(int i = startThirstBars; i < endThirstBars; ++i) {
            ResourceLocation thirstIcon;
            if (thirstRestored > 0){
                thirstIcon = GuiUtils.FULL_THIRST;
                if (i * 2 + 1 == modifiedThirst) { // // End thirst bar should have a half droplet
                    thirstIcon = GuiUtils.HALF_FULL_THIRST;
                    if (sweatLevel > 0 && sweatLevel + modifiedThirst == 20) {
                        thirstIcon = GuiUtils.HALF_SWEAT_THIRST;
                    }
                }
            }else{
                thirstIcon = GuiUtils.NEGATIVE_FULL_THIRST;
                if (i * 2 + 1 == thirstLevel) { // End thirst bar has a half droplet already, turn it into a negative one
                    thirstIcon = GuiUtils.NEGATIVE_HALF_FULL_THIRST;
                    if (sweatLevel > 0 && sweatLevel + thirstLevel == 20) {
                        thirstIcon = GuiUtils.HALF_SWEAT_NEGATIVE_THIRST;
                    }
                }
                if (i * 2 + 1 == modifiedThirst) { // Start thirst bar will turn into a half droplet, turn it half negative half positive.
                    thirstIcon = GuiUtils.NEGATIVE_THIRST_POSITIVE_THIRST;
                }
            }

            IntPoint offset = thirstBarOffsets.get(i);
            if (offset == null) continue;
            int x = right + offset.x;
            int y = top + offset.y;

            guiGraphics.setColor(1.0F, 1.0F, 1.0F, alpha);
            guiGraphics.blit(thirstIcon, x, y, 0, 0, iconSize, iconSize, 9, 9);
        }

        disableAlpha();
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            unclampedFlashAlpha += (float)alphaDir * 0.125F;
            if (unclampedFlashAlpha >= 1.5F) { alphaDir = -1; }
            else if (unclampedFlashAlpha <= -0.5F) { alphaDir = 1; }
            flashAlpha = Math.max(0F, Math.min(1.0F, unclampedFlashAlpha) * 0.65f);
        }
    }

    public static void resetFlash() {
        flashAlpha = 0.0F;
        unclampedFlashAlpha = 0.0F;
        alphaDir = 1;
    }

    private static boolean shouldRenderAnyOverlays() {
        return true;
    }

    private static void generateThirstBarOffsets(int top, int right, int ticks, int currentThirst) {
        int preferThirstBars = 10;
        boolean shouldAnimateThirst = ticks % (currentThirst * 3 + 1) == 0;
        if (thirstBarOffsets.size() != preferThirstBars) {
            thirstBarOffsets.setSize(preferThirstBars);
        }

        for(int i = 0; i < preferThirstBars; ++i) {
            int x = right - i * 8 - 9;
            int y = top;
            //if (shouldAnimateThirst) {
                //y += random.nextInt(3) - 1;
            //}

            IntPoint point = thirstBarOffsets.get(i);
            if (point == null) {
                point = new IntPoint();
                thirstBarOffsets.set(i, point);
            }

            point.x = x - right;
            point.y = y - top;
        }
    }

    public static void enableAlpha(float alpha) {
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
        RenderSystem.blendFunc(770, 771);
    }

    public static void disableAlpha() {
        RenderSystem.disableBlend();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }
}