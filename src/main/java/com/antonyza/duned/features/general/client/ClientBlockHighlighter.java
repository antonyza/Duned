package com.antonyza.duned.features.general.client;

import com.antonyza.duned.DunedMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;


@Mod.EventBusSubscriber(modid = DunedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientBlockHighlighter {

    private static final Map<BlockPos, Long> HIGHLIGHTED_BLOCKS = new HashMap<>();

    // add a block here to render as highlighted with a red glow
    public static void addHighlight(BlockPos pos, int durationTicks) {
        long expireTime = System.currentTimeMillis() + (durationTicks * 50L);
        HIGHLIGHTED_BLOCKS.put(pos, expireTime);
    }

    // render highlighted blocks
    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SOLID_BLOCKS) {
            if (HIGHLIGHTED_BLOCKS.isEmpty()) return;

            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null) return;

            PoseStack poseStack = event.getPoseStack();
            Vec3 camPos = event.getCamera().getPosition();
            long now = System.currentTimeMillis();

            poseStack.pushPose();
            poseStack.translate(-camPos.x, -camPos.y, -camPos.z);

            MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
            VertexConsumer buffer = bufferSource.getBuffer(RenderType.lines());

            HIGHLIGHTED_BLOCKS.entrySet().removeIf(entry -> {
                if (now > entry.getValue()) return true; // expired
                if (mc.level.getBlockState(entry.getKey()).isAir()) return true; // block removed

                BlockPos pos = entry.getKey();
                AABB box = new AABB(pos).inflate(0.002D);;

                // red glow
                LevelRenderer.renderLineBox(
                        poseStack,
                        buffer,
                        box,
                        1.0F, 0.0F, 0.0F, 1.0F
                );

                return false;
            });

            poseStack.popPose();
            bufferSource.endBatch(RenderType.lines());
        }
    }
}
