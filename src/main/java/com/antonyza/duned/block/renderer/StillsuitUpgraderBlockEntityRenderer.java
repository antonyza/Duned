package com.antonyza.duned.block.renderer;

import com.antonyza.duned.block.entity.StillsuitUpgraderBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class StillsuitUpgraderBlockEntityRenderer implements BlockEntityRenderer<StillsuitUpgraderBlockEntity> {
    private final ItemRenderer itemRenderer;

    public StillsuitUpgraderBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(@NotNull StillsuitUpgraderBlockEntity blockEntity, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay){
        ItemStack stack = blockEntity.getItemHandler().getStackInSlot(0);
        if (stack.isEmpty() || blockEntity.getLevel() == null) return;

        // Render armor
        poseStack.pushPose();

        float time = blockEntity.getLevel().getGameTime() + partialTick;
        double bobbingOffset = Math.sin(time / 15.0f) * 0.025f;
        poseStack.translate(0.5D, 0.45D + bobbingOffset, 0.5D);

        poseStack.mulPose(Axis.YP.rotationDegrees((time) % 360));

        this.itemRenderer.renderStatic(stack, ItemDisplayContext.GROUND, packedLight, packedOverlay, poseStack, buffer, blockEntity.getLevel(), 0);

        poseStack.popPose();
    }
}
