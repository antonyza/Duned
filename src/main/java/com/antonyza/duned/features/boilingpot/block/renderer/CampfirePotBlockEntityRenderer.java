package com.antonyza.duned.features.boilingpot.block.renderer;

import com.antonyza.duned.features.boilingpot.BoilingPotFluid;
import com.antonyza.duned.features.general.client.GuiUtils;
import com.antonyza.duned.features.boilingpot.block.BoilingPotBlock;
import com.antonyza.duned.features.boilingpot.block.entity.CampfirePotBlockEntity;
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

    public CampfirePotBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(CampfirePotBlockEntity be, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int packedLight, int packedOverlay){
        if (be.getWaterLevel() <= 0) return;

        BlockState state = be.getBlockState();
        int waterLevel = be.getWaterLevel();
        BoilingPotFluid currentFluid = be.getCurrentFluid();

        // determine Color (interpolate if boiling dirty water)
        int color = currentFluid.getHexColor();
        if (be.isBoiling()) {
            float progress = be.getBoilingProgress();
            color = GuiUtils.interpolateColor(BoilingPotFluid.DIRTY_WATER.getHexColor(), BoilingPotFluid.PURIFIED_WATER.getHexColor(), progress);
        }

        float r = ((color >> 16) & 0xFF) / 255.0F;
        float g = ((color >> 8) & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;

        // determine Height
        // Level 1 = 10/16 (0.625F), Level 2 = 12/16 (0.75F), Level 3 = 14/16 (0.875F)
        float heightOffset = 0.5F + (waterLevel * 0.125F);


        // render water plane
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
}
