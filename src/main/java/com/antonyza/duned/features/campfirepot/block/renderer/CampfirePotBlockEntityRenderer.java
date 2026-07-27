package com.antonyza.duned.features.campfirepot.block.renderer;

import com.antonyza.duned.features.campfirepot.CampfirePotRecipeHandler;
import com.antonyza.duned.features.general.GeneralUtils;
import com.antonyza.duned.features.transmutation.ModStrands;
import com.antonyza.duned.features.transmutation.SpiceWeavingStrand;
import com.antonyza.duned.features.transmutation.TransmutationFluid;
import com.antonyza.duned.features.campfirepot.block.BoilingPotBlock;
import com.antonyza.duned.features.general.client.GuiUtils;
import com.antonyza.duned.features.campfirepot.block.entity.CampfirePotBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;

public class CampfirePotBlockEntityRenderer implements BlockEntityRenderer<CampfirePotBlockEntity> {

    private final ItemRenderer itemRenderer;

    public CampfirePotBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(@NotNull CampfirePotBlockEntity be, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int packedLight, int packedOverlay){

        renderFluidPlane(poseStack, bufferSource, packedLight, packedOverlay, be);

        renderIngredients(poseStack, bufferSource, packedLight, packedOverlay, be, partialTick);

        renderCatalyst(poseStack, bufferSource, packedLight, packedOverlay, be, partialTick);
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


    private void renderIngredients(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay, CampfirePotBlockEntity be, float partialTick) {
        int fluidLevel = be.getFluidLevel();

        // hovering effect
        float hoverOffset;
        if (be.isReadyForItemRecipes()) {
            assert be.getLevel() != null;
            hoverOffset = (float) Math.sin((be.getLevel().getGameTime() + partialTick) / 4.0) * 0.005F;
        } else {
            hoverOffset = 0.0f;
        }

        float itemY = getFluidLevelHeightOffset(fluidLevel) + 0.02F + hoverOffset;
        int tiltAngle = 65 - (fluidLevel * 10);

        int slotCount = be.getIngredientSlotCount();
        float angleStep = 360.0F / Math.max(1, slotCount);

        for (int i = 0; i < slotCount; i++) {
            ItemStack stack = be.getIngredientItem(i);
            if (stack.isEmpty()) continue;

            poseStack.pushPose();

            if (slotCount == 1) { // SPICE ESSENCE
                // ingredient on pot center
                assert be.getLevel() != null;
                float startAngle = getPseudoRandomFloat(be.getBlockPos().asLong(), 1) * 360.0F;
                float spin = startAngle + (be.getLevel().getGameTime() + partialTick) * 0.5F;

                poseStack.translate(0.5F, itemY, 0.5F);
                poseStack.mulPose(Axis.YP.rotationDegrees(spin)); // rotation around itself
                poseStack.mulPose(Axis.XP.rotationDegrees(tiltAngle));
                poseStack.scale(0.35F, 0.35F, 0.35F);
            } else { // OTHER FLUIDS
                // all ingredients on pot walls
                float angle = i * angleStep;
                float rad = (float) Math.toRadians(angle);
                float radius = 0.16F;

                float x = 0.5F + (float) Math.cos(rad) * radius;
                float z = 0.5F + (float) Math.sin(rad) * radius;

                poseStack.translate(x, itemY, z);
                poseStack.mulPose(Axis.YP.rotationDegrees(-angle + 90.0F));
                poseStack.mulPose(Axis.XP.rotationDegrees(tiltAngle));
                poseStack.scale(0.35F, 0.35F, 0.35F);
            }

            // render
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


    private final Map<CampfirePotBlockEntity, ClientAnimationState> animStates = new WeakHashMap<>();
    private static class ClientAnimationState {
        double angle = -1.0;
        double lastTime = -1.0;
        double currentSpeed = 1.0; // Dynamic degrees per tick
        double currentAlpha = -1.0; // Dynamic smooth opacity
        boolean wasTransmuting = false;
        double transmuteStartTime = -1.0;
        double idleStartTime = -1.0;
        ItemStack lastCatalyst = ItemStack.EMPTY;
    }
    private void renderCatalyst(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay, CampfirePotBlockEntity be, float partialTick) {
        ItemStack catalyst = be.getCatalystItem();
        if (catalyst.isEmpty() || be.getLevel() == null) {
            animStates.remove(be);
            return;
        }

        double time = (be.getLevel().getGameTime() % 240000L) + partialTick;


        // ---- CATALYST STACK ANIMATION ----

        // Fetch or create client animation state for this specific BlockEntity instance
        ClientAnimationState state = animStates.computeIfAbsent(be, k -> new ClientAnimationState());
        // Initial setup on first render frame
        if (state.lastTime < 0) {
            state.lastTime = time;
            state.angle = getPseudoRandomFloat(be.getBlockPos().asLong(), 0) * 360.0;
            state.lastCatalyst = catalyst.copy();
        }

        // Detect if catalyst item was replaced or changed in a single tick
        if (!ItemStack.isSameItemSameTags(state.lastCatalyst, catalyst)) {
            state.lastCatalyst = catalyst.copy();
            state.wasTransmuting = false;
            state.currentSpeed = 1.0; // Instant speed reset on item swap
            state.currentAlpha = -1.0;
        }

        // Sub-tick frame delta calculation
        double deltaTicks = time - state.lastTime;
        if (deltaTicks < 0 || deltaTicks > 10.0) {
            deltaTicks = 0.05; // Fallback for pause menu or world reload edge cases
        }
        state.lastTime = time;


        // Determine target speed & alpha based on active transmutation state
        double targetSpeed;
        float targetAlpha;
        if (be.isTransmuting(0)) {
            // Detect exact frame recipe starts on client
            if (!state.wasTransmuting) {
                state.transmuteStartTime = time;
                state.wasTransmuting = true;
            }

            // Smooth progress locally without touching synced ticks
            double totalTicks = Math.max(1.0, be.getTotalTransmutationTicks(0));
            double clientProgress = GeneralUtils.clamp(0.0, (time - state.transmuteStartTime) / totalTicks, 1.0);

            // Target speed ramps from 1.5 to 200.0 deg/tick
            targetSpeed = 1.5 + (198.5 * clientProgress * clientProgress * clientProgress);

            // Target solid opacity while actively weaving
            targetAlpha = 0.85F;
        } else {
            // Detect exact frame idle starts (or initial placement)
            if (state.wasTransmuting || state.idleStartTime < 0) {
                state.idleStartTime = time;
                state.wasTransmuting = false;
            }
            targetSpeed = 1.0; // Idle orbit speed

            // Pulse (5-second cycle)
            double cycleDuration = 100.0;
            double idleElapsed = time - state.idleStartTime;
            double cycleProgress = (idleElapsed % cycleDuration) / cycleDuration;

            float minAlpha = 0.0F;
            float peakAlpha = 0.85F;

            // Math.cos(0) = 1.0 starts the pulse at peakAlpha (0.85F) and smoothly decays
            float pulseShape = (float) Math.pow(Math.abs(Math.cos(cycleProgress * Math.PI)), 4.0);
            targetAlpha = minAlpha + pulseShape * (peakAlpha - minAlpha);
        }

        // Smooth inertia blending towards target speed (gives weight to acceleration/deceleration)
        state.currentSpeed += (targetSpeed - state.currentSpeed) * Math.min(1.0, deltaTicks * 0.15);

        // Smooth opacity blending towards target alpha (continuous transition from current alpha value)
        if (state.currentAlpha < 0) {
            state.currentAlpha = targetAlpha;
        } else {
            state.currentAlpha += (targetAlpha - state.currentAlpha) * Math.min(1.0, deltaTicks * 0.15);
        }
        float alpha = (float) state.currentAlpha;

        // Continuous angle integration
        state.angle = (state.angle + (state.currentSpeed * deltaTicks)) % 360.0;
        double currentAngle = state.angle;



        // Convert polar angle to local block coordinates (X, Z)
        float radius = 0.35F;
        double angleRad = Math.toRadians(currentAngle);
        float x = 0.5F + (float) Math.cos(angleRad) * radius;
        float z = 0.5F + (float) Math.sin(angleRad) * radius;

        // Hovering Y offset
        float baseHeight = getFluidLevelHeightOffset(BoilingPotBlock.CAPACITY) + 0.35F;
        float hoverWave = (float) Math.sin(time * 0.08) * 0.01F;
        float y = baseHeight + hoverWave;




        // ---- HIGH SPEED PARTICLE EFFECT ----
        if (state.currentSpeed >= 130.0) {
            // Center of catalyst item in world
            double worldX = be.getBlockPos().getX() + x;
            double worldY = be.getBlockPos().getY() + y;
            double worldZ = be.getBlockPos().getZ() + z;

            // Particle color = strand color
            SpiceWeavingStrand strand = ModStrands.getByItem(catalyst);
            int hexColor = (strand != null) ? strand.getHexColor() : 0xE65EFF;
            float baseR = ((hexColor >> 16) & 0xFF) / 255.0F;
            float baseG = ((hexColor >> 8) & 0xFF) / 255.0F;
            float baseB = (hexColor & 0xFF) / 255.0F;

            // Spawns ~2-3 particles per tick
            RandomSource random = be.getLevel().getRandom();
            int particleCount = (int) Math.ceil(deltaTicks * 2.5);
            for (int p = 0; p < particleCount; p++) {
                // Slight outward/upward motion
                double vx = (random.nextDouble() - 0.5) * 0.03;
                double vy = (random.nextDouble() - 0.2) * 0.03;
                double vz = (random.nextDouble() - 0.5) * 0.03;

                // --- COLOR VARIATION LOGIC ---
                // Independent per-channel variance
                float pr = GeneralUtils.clamp(0.0F, baseR * (0.85F + random.nextFloat() * 0.30F), 1.0F);
                float pg = GeneralUtils.clamp(0.0F, baseG * (0.85F + random.nextFloat() * 0.30F), 1.0F);
                float pb = GeneralUtils.clamp(0.0F, baseB * (0.85F + random.nextFloat() * 0.30F), 1.0F);

                // Chance for a bright white-hot sparkle core
                if (random.nextFloat() < 0.15F) {
                    pr = Math.min(1.0F, pr + 0.35F);
                    pg = Math.min(1.0F, pg + 0.35F);
                    pb = Math.min(1.0F, pb + 0.35F);
                }

                Particle particle = Minecraft.getInstance().particleEngine.createParticle(ParticleTypes.GLOW, worldX, worldY, worldZ, vx, vy, vz);
                if (particle != null) {
                    particle.setColor(pr, pg, pb);
                }
            }
        }




        // ---- RENDER CATALYST STACK ----
        poseStack.pushPose();

        poseStack.translate(x, y, z);
        poseStack.mulPose(Axis.YP.rotationDegrees((float) (-currentAngle - 90.0))); // look towards the center
        poseStack.mulPose(Axis.XP.rotationDegrees(30.0F)); // look slightly downwards
        poseStack.scale(0.32F, 0.32F, 0.32F);

        // alpha channel
        MultiBufferSource alphaBuffer = renderType -> new AlphaVertexConsumer(
                bufferSource.getBuffer(RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS)),
                alpha
        );

        this.itemRenderer.renderStatic(
                catalyst,
                ItemDisplayContext.FIXED,
                packedLight,
                packedOverlay,
                poseStack,
                alphaBuffer,
                be.getLevel(),
                0
        );

        poseStack.popPose();
    }




    private static float getPseudoRandomFloat(long seed, int salt) {
        long h = seed * 0x9E3779B97F4A7C15L + salt * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        h = h ^ (h >>> 31);
        return (float) ((h & 0xFFFFFF) / (double) 0x1000000);
    }

    private static class AlphaVertexConsumer implements VertexConsumer {
        private final VertexConsumer wrapped;
        private final float alpha;

        public AlphaVertexConsumer(VertexConsumer wrapped, float alpha) {
            this.wrapped = wrapped;
            this.alpha = alpha;
        }

        @Override
        public @NotNull VertexConsumer vertex(double x, double y, double z) {
            wrapped.vertex(x, y, z);
            return this;
        }

        @Override
        public @NotNull VertexConsumer color(int r, int g, int b, int a) {
            wrapped.color(r, g, b, (int) (a * alpha));
            return this;
        }

        @Override
        public @NotNull VertexConsumer uv(float u, float v) {
            wrapped.uv(u, v);
            return this;
        }

        @Override
        public @NotNull VertexConsumer overlayCoords(int u, int v) {
            wrapped.overlayCoords(u, v);
            return this;
        }

        @Override
        public @NotNull VertexConsumer uv2(int u, int v) {
            wrapped.uv2(u, v);
            return this;
        }

        @Override
        public @NotNull VertexConsumer normal(float x, float y, float z) {
            wrapped.normal(x, y, z);
            return this;
        }

        @Override
        public void endVertex() {
            wrapped.endVertex();
        }

        @Override
        public void defaultColor(int r, int g, int b, int a) {
            wrapped.defaultColor(r, g, b, (int) (a * alpha));
        }

        @Override
        public void unsetDefaultColor() {
            wrapped.unsetDefaultColor();
        }
    }
}
