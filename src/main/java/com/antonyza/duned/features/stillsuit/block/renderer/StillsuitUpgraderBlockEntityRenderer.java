package com.antonyza.duned.features.stillsuit.block.renderer;

import com.antonyza.duned.features.stillsuit.block.StillsuitUpgraderBlock;
import com.antonyza.duned.features.stillsuit.block.entity.StillsuitUpgraderBlockEntity;
import com.antonyza.duned.features.stillsuit.block.model.StillsuitUpgraderModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class StillsuitUpgraderBlockEntityRenderer extends GeoBlockRenderer<StillsuitUpgraderBlockEntity> {

    public StillsuitUpgraderBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(new StillsuitUpgraderModel());
        this.addRenderLayer(new ItemRendererLayer(this, context.getItemRenderer()));
    }


    // turn rod purple depending on spice level
    @Override
    public void renderRecursively(PoseStack poseStack, StillsuitUpgraderBlockEntity animatable, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        String name = bone.getName();

        // check if the bone being rendered is one of the 4 rods
        if (name.startsWith("rod")) {
            int rodIndex = switch (name) {
                case "rod1" -> 1;
                case "rod2" -> 2;
                case "rod3" -> 3;
                case "rod4" -> 4;
                default -> 0;
            };

            if (rodIndex > 0 && animatable.getBlockState().hasProperty(StillsuitUpgraderBlock.SPICE_LEVEL)) {
                int spiceLevel = animatable.getBlockState().getValue(StillsuitUpgraderBlock.SPICE_LEVEL);

                // if spice level is high enough for this rod, make it purple
                if (spiceLevel >= rodIndex) {
                    red = 0.82F;
                    green = 0.55F;
                    blue = 1.00F;

                    // glow
                    packedLight = LightTexture.pack(3, LightTexture.sky(packedLight));
                } else {
                    // make inactive rods dimmer gray
                    red = 0.5F;
                    green = 0.5F;
                    blue = 0.5F;
                }
            }
        }

        super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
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
