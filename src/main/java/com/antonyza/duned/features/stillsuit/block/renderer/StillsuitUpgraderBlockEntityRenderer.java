package com.antonyza.duned.features.stillsuit.block.renderer;

import com.antonyza.duned.features.stillsuit.block.entity.StillsuitUpgraderBlockEntity;
import com.antonyza.duned.features.stillsuit.block.model.StillsuitUpgraderModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class StillsuitUpgraderBlockEntityRenderer extends GeoBlockRenderer<StillsuitUpgraderBlockEntity> {

    public StillsuitUpgraderBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(new StillsuitUpgraderModel());
        this.addRenderLayer(new ItemRendererLayer(this, context.getItemRenderer()));
    }


    private static class ItemRendererLayer extends GeoRenderLayer<StillsuitUpgraderBlockEntity> {
        private final ItemRenderer itemRenderer;

        public ItemRendererLayer(GeoRenderer<StillsuitUpgraderBlockEntity> entityRendererIn, ItemRenderer itemRenderer) {
            super(entityRendererIn);
            this.itemRenderer = itemRenderer;
        }


        @Override
        public void render(PoseStack poseStack, StillsuitUpgraderBlockEntity blockEntity, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {

            ItemStack stack = blockEntity.getItemHandler().getStackInSlot(0);
            if (stack.isEmpty() || blockEntity.getLevel() == null) return;

            // Render armor
            poseStack.pushPose();

            float time = blockEntity.getLevel().getGameTime() + partialTick;
            double bobbingOffset = Math.sin(time / 15.0f) * 0.025f;
            poseStack.translate(0.0D, 0.45D + bobbingOffset, 0.0D);

            poseStack.mulPose(Axis.YP.rotationDegrees((time) % 360));
            
            this.itemRenderer.renderStatic(stack, ItemDisplayContext.GROUND, packedLight, packedOverlay, poseStack, bufferSource, blockEntity.getLevel(), 0);

            poseStack.popPose();
        }
    }
}
