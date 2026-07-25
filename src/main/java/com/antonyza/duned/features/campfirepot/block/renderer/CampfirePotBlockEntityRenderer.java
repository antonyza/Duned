package com.antonyza.duned.features.campfirepot.block.renderer;

import com.antonyza.duned.features.transmutation.TransmutationFluid;
import com.antonyza.duned.features.campfirepot.block.BoilingPotBlock;
import com.antonyza.duned.features.general.client.GuiUtils;
import com.antonyza.duned.features.campfirepot.block.entity.CampfirePotBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class CampfirePotBlockEntityRenderer implements BlockEntityRenderer<CampfirePotBlockEntity> {

    private final ItemRenderer itemRenderer;

    public CampfirePotBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(@NotNull CampfirePotBlockEntity be, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int packedLight, int packedOverlay){

        // --- RENDER THE FLUID PLANE ---
        renderFluidPlane(poseStack, bufferSource, packedLight, packedOverlay, be);

        // --- RENDER RECIPE ITEMS ---
        renderItemRecipes(poseStack, bufferSource, packedLight, packedOverlay, be, partialTick);
    }


    private void renderFluidPlane(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay, CampfirePotBlockEntity be) {
        int fluidLevel = be.getFluidLevel();
        TransmutationFluid currentFluid = be.getCurrentFluid();
        if (fluidLevel <= 0 || fluidLevel > BoilingPotBlock.CAPACITY || currentFluid == TransmutationFluid.EMPTY) return;

        // determine Color (interpolate if boiling dirty water)
        int color = currentFluid.getHexColor();
        if (be.isBoiling()) {
            float progress = be.getBoilingProgress();
            color = GuiUtils.interpolateColor(TransmutationFluid.DIRTY_WATER.getHexColor(), TransmutationFluid.PURIFIED_WATER.getHexColor(), progress);
        }

        float r = ((color >> 16) & 0xFF) / 255.0F;
        float g = ((color >> 8) & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;

        // determine Height
        float heightOffset = getFluidLevelHeightOffset(fluidLevel);

        // render
        TextureAtlasSprite waterSprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(ResourceLocation.withDefaultNamespace("block/water_still"));

        poseStack.pushPose();
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.translucent());

        vertexConsumer.vertex(pose, 0.25F, heightOffset, 0.75F).color(r, g, b, 1.0F).uv(waterSprite.getU0(), waterSprite.getV1()).overlayCoords(packedOverlay).uv2(packedLight).normal(normal, 0, 1, 0).endVertex();
        vertexConsumer.vertex(pose, 0.75F, heightOffset, 0.75F).color(r, g, b, 1.0F).uv(waterSprite.getU1(), waterSprite.getV1()).overlayCoords(packedOverlay).uv2(packedLight).normal(normal, 0, 1, 0).endVertex();
        vertexConsumer.vertex(pose, 0.75F, heightOffset, 0.25F).color(r, g, b, 1.0F).uv(waterSprite.getU1(), waterSprite.getV0()).overlayCoords(packedOverlay).uv2(packedLight).normal(normal, 0, 1, 0).endVertex();
        vertexConsumer.vertex(pose, 0.25F, heightOffset, 0.25F).color(r, g, b, 1.0F).uv(waterSprite.getU0(), waterSprite.getV0()).overlayCoords(packedOverlay).uv2(packedLight).normal(normal, 0, 1, 0).endVertex();
        poseStack.popPose();
    }

    private static float getFluidLevelHeightOffset(int fluidLevel) {
        return 0.5F + (fluidLevel * 0.125F);
    }


    private void renderItemRecipes(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay, CampfirePotBlockEntity be, float partialTick) {
        int fluidLevel = be.getFluidLevel();
        float hoverOffset; // hovering effect
        if (be.isReadyForItemRecipes()) {
            assert be.getLevel() != null;
            hoverOffset = (float) Math.sin((be.getLevel().getGameTime() + partialTick) / 4.0) * 0.005F;
        } else {
            hoverOffset = 0.0f;
        }
        float itemY = getFluidLevelHeightOffset(fluidLevel) + 0.02F + hoverOffset;
        int tiltAngle = 65 - (fluidLevel * 10);

        for (int i = 0; i < be.getIngredientSlotCount(); i++) {
            ItemStack stack = be.getIngredientItem(i);

            if (!stack.isEmpty()) {
                poseStack.pushPose();

                // 0°, 120° and 240°
                float angle = i * 120.0F;
                float rad = (float) Math.toRadians(angle);
                float radius = 0.16F;

                float x = 0.5F + (float) Math.cos(rad) * radius;
                float z = 0.5F + (float) Math.sin(rad) * radius;

                // render
                poseStack.translate(x, itemY, z);
                poseStack.mulPose(Axis.YP.rotationDegrees(-angle + 90)); // look towards the center
                poseStack.mulPose(Axis.XP.rotationDegrees(tiltAngle)); // tilt towards pot wall
                poseStack.scale(0.35F, 0.35F, 0.35F);

                this.itemRenderer.renderStatic(
                        stack,
                        ItemDisplayContext.FIXED,
                        packedLight,
                        packedOverlay,
                        poseStack,
                        bufferSource,
                        be.getLevel(),
                        0
                );

                poseStack.popPose();
            }
        }
    }
}
