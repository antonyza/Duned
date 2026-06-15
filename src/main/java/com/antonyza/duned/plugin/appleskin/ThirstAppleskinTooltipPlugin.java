package com.antonyza.duned.plugin.appleskin;

import com.antonyza.duned.config.DunedClientConfig;
import com.antonyza.duned.features.general.client.GuiUtils;
import com.antonyza.duned.features.thirst.ThirstUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Either;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jetbrains.annotations.NotNull;
import squeek.appleskin.helpers.KeyHelper;

@OnlyIn(Dist.CLIENT)
public class ThirstAppleskinTooltipPlugin {
    public static void init() {
        MinecraftForge.EVENT_BUS.register(new ThirstAppleskinTooltipPlugin());
    }

    public static void register(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(ThirstTooltip.class, ThirstTooltipRenderer::new);
    }

    @SubscribeEvent
    public void gatherTooltips(RenderTooltipEvent.GatherComponents event) {
        if (!event.isCanceled()) {
            ItemStack hoveredStack = event.getItemStack();
            if (shouldShowTooltip(hoveredStack)) {
                ThirstTooltip thirstTooltip = new ThirstTooltip(hoveredStack);
                if (thirstTooltip.shouldRenderThirstBars()) {
                    event.getTooltipElements().add(Either.right(thirstTooltip));
                }

            }
        }
    }

    private static boolean shouldShowTooltip(ItemStack hoveredStack) {
        if (hoveredStack.isEmpty()) {
            return false;
        } else {
            boolean shouldShowTooltip = DunedClientConfig.SHOW_THIRST_VALUES_TOOLTIP.get() && KeyHelper.isShiftKeyDown() || DunedClientConfig.ALWAYS_SHOW_THIRST_VALUES_TOOLTIP.get();
            if (!shouldShowTooltip) {
                return false;
            } else {
                return ThirstUtils.isDrinkable(hoveredStack);
            }
        }
    }

    public static class ThirstTooltip implements TooltipComponent {
        private final int thirstValue;
        private int thirstBars;
        private String thirstBarsText;

        ThirstTooltip(ItemStack itemStack) {
            this.thirstValue = ThirstUtils.getRawThirstValue(itemStack);
            this.thirstBars = (int) Math.ceil((double) ((float) Math.abs(this.thirstValue) / 2.0F));
            if (this.thirstBars > 10) {
                this.thirstBarsText = "x" + (this.thirstValue < 0 ? -1 : 1) * this.thirstBars;
                this.thirstBars = 1;
            }
        }

        boolean shouldRenderThirstBars() {
            return this.thirstBars > 0;
        }
    }

    public static class ThirstTooltipRenderer implements ClientTooltipComponent {
        private final ThirstTooltip thirstTooltip;

        ThirstTooltipRenderer(ThirstTooltip thirstTooltip) {
            this.thirstTooltip = thirstTooltip;
        }

        @Override
        public int getHeight() {
            return 11;
        }

        @Override
        public int getWidth(@NotNull Font font) {
            int thirstBarsWidth = this.thirstTooltip.thirstBars * 9;
            if (this.thirstTooltip.thirstBarsText != null) {
                thirstBarsWidth += font.width(this.thirstTooltip.thirstBarsText);
            }

            return thirstBarsWidth + 2;
        }

        @Override
        public void renderImage(@NotNull Font font, int x, int y, @NotNull GuiGraphics guiGraphics) {
            RenderSystem.enableDepthTest();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();

            int thirst = this.thirstTooltip.thirstValue;
            ResourceLocation fullIcon = (thirst > 0 ? GuiUtils.FULL_THIRST : GuiUtils.NEGATIVE_FULL_THIRST);
            ResourceLocation halfIcon = (thirst > 0 ? GuiUtils.HALF_FULL_THIRST : GuiUtils.NEGATIVE_HALF_FULL_THIRST);
            thirst = Math.abs(thirst);

            if (this.thirstTooltip.thirstBarsText != null) {
                guiGraphics.blit(fullIcon, x, y, 0, 0, 9, 9, 9, 9);
                guiGraphics.drawString(font, this.thirstTooltip.thirstBarsText, x + 10, y, 0XFFAAAAAA, true);
                RenderSystem.disableBlend();
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                RenderSystem.disableDepthTest();
                return;
            }

            for (int i = 0; i < this.thirstTooltip.thirstBars; i++) {
                int xPos = x + (i*9) - 1;

                if (thirst >= 2){
                    guiGraphics.blit(fullIcon, xPos, y, 0, 0, 9, 9, 9, 9);
                    thirst -= 2;
                }else if (thirst == 1){
                    guiGraphics.blit(halfIcon, xPos, y, 0, 0, 9, 9, 9, 9);
                    thirst -= 1;
                }
            }

            RenderSystem.disableBlend();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableDepthTest();
        }
    }
}
