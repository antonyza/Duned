package com.antonyza.duned.features.general.block.renderer;

import com.antonyza.duned.features.general.client.GuiUtils;
import com.antonyza.duned.features.general.block.BoilingPotBlock;
import com.antonyza.duned.features.general.block.entity.CampfirePotBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class CampfirePotBlockEntityRenderer implements BlockEntityRenderer<CampfirePotBlockEntity> {
    public CampfirePotBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    // Render water inside pot
    @Override
    public void render(CampfirePotBlockEntity be, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int packedLight, int packedOverlay){
        if (!be.hasWater()) return;

        BlockState state = be.getBlockState();
        float progress = be.getBoilingProgress(state) * 100.0f;
        int color = be.isBoiled(state) ? BoilingPotBlock.BOILED_WATER_COLOR : BoilingPotBlock.UNBOILED_WATER_COLOR;
        if (progress > 80.0f && !be.isBoiled(state)){
            float localProgress = (progress - 80.0f) / 20.0f;
            color = GuiUtils.interpolateColor(BoilingPotBlock.UNBOILED_WATER_COLOR, BoilingPotBlock.BOILED_WATER_COLOR, localProgress);
        }
        float r = ((color >> 16) & 0xFF) / 255.0F;
        float g = ((color >> 8) & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;
        float a = 1.0F;

        TextureAtlasSprite waterSprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(ResourceLocation.withDefaultNamespace("block/water_still"));

        poseStack.pushPose();

        float minX = 0.25F;
        float maxX = 0.75F;
        float minZ = 0.25F;
        float maxZ = 0.75F;
        float y = 0.875F;

        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.translucent());

        vertexConsumer.vertex(pose, minX, y, maxZ).color(r, g, b, a).uv(waterSprite.getU0(), waterSprite.getV1()).overlayCoords(packedOverlay).uv2(packedLight).normal(normal, 0, 1, 0).endVertex();
        vertexConsumer.vertex(pose, maxX, y, maxZ).color(r, g, b, a).uv(waterSprite.getU1(), waterSprite.getV1()).overlayCoords(packedOverlay).uv2(packedLight).normal(normal, 0, 1, 0).endVertex();
        vertexConsumer.vertex(pose, maxX, y, minZ).color(r, g, b, a).uv(waterSprite.getU1(), waterSprite.getV0()).overlayCoords(packedOverlay).uv2(packedLight).normal(normal, 0, 1, 0).endVertex();
        vertexConsumer.vertex(pose, minX, y, minZ).color(r, g, b, a).uv(waterSprite.getU0(), waterSprite.getV0()).overlayCoords(packedOverlay).uv2(packedLight).normal(normal, 0, 1, 0).endVertex();

        poseStack.popPose();
    }
}
