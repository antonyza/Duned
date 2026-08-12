package com.antonyza.duned.features.campfirepot.block.renderer;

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
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.Map;
import java.util.WeakHashMap;

public class CampfirePotBlockEntityRenderer implements BlockEntityRenderer<CampfirePotBlockEntity> {

    private final ItemRenderer itemRenderer;
    private final EntityRenderDispatcher entityRenderDispatcher;
    private final Font font;

    public CampfirePotBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
        this.entityRenderDispatcher = context.getEntityRenderer();
        this.font = context.getFont();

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




    private final Map<CampfirePotBlockEntity, IngredientAnimationState> ingredientStates = new WeakHashMap<>();
    private static class IngredientAnimationState {
        double angle = -1.0;
        double lastTime = -1.0;
        double speed = 0.5;
        boolean wasConverging = false;
        double convergenceStartTime = -1.0;
        ConvergenceSoundInstance soundInstance = null;

        void stopSound() {
            if (soundInstance != null) {
                soundInstance.stopSound();
                soundInstance = null;
            }
        }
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

        boolean hasIngredients = false;
        for (int i = 0; i < slotCount; i++) {
            ItemStack stack = be.getIngredientItem(i);
            if (stack.isEmpty()) continue;

            hasIngredients = true;
            poseStack.pushPose();

            if (slotCount == 1) { // SPICE ESSENCE
                assert be.getLevel() != null;
                double time = (be.getLevel().getGameTime() % 240000L) + partialTick;

                IngredientAnimationState state = ingredientStates.computeIfAbsent(be, k -> new IngredientAnimationState());
                if (state.lastTime < 0) {
                    state.lastTime = time;
                    state.angle = getPseudoRandomFloat(be.getBlockPos().asLong(), 1) * 360.0;
                }

                double deltaTicks = time - state.lastTime;
                if (deltaTicks < 0 || deltaTicks > 10.0) {
                    deltaTicks = 0.05;
                }
                state.lastTime = time;

                boolean isConverging = be.isConvergingAny();
                double targetSpeed;
                if (isConverging) {
                    if (!state.wasConverging) {
                        state.convergenceStartTime = time;
                        state.wasConverging = true;
                    }

                    double totalTicks = Math.max(1.0, be.getTotalTransmutationTicks(i));
                    double clientProgress = GeneralUtils.clamp(0.0, (time - state.convergenceStartTime) / totalTicks, 1.0);

                    // Speed ramps from 1.0 to 200.0 deg/tick
                    targetSpeed = 1.0 + (199.0 * clientProgress * clientProgress);
                } else {
                    state.wasConverging = false;
                    targetSpeed = 0.5; // Idle spin
                }

                state.speed += (targetSpeed - state.speed) * Math.min(1.0, deltaTicks * 0.15);
                state.angle = (state.angle + (state.speed * deltaTicks)) % 360.0;
                float spin = (float) state.angle;
                float speedFactor = GeneralUtils.clamp(0.0f, (float)((state.speed - 1.0) / 199.0), 1.0f);

                double x = 0.5;
                double z = 0.5;

                double worldX = be.getBlockPos().getX() + x;
                double worldY = be.getBlockPos().getY() + itemY;
                double worldZ = be.getBlockPos().getZ() + z;

                RandomSource random = be.getLevel().getRandom();

                // ---- LOOPING SPEED-BASED AUDIO ----
                if (isConverging) {
                    if (state.soundInstance == null || state.soundInstance.isStopped()) {
                        state.soundInstance = new ConvergenceSoundInstance(be);
                        Minecraft.getInstance().getSoundManager().play(state.soundInstance);
                    }
                    state.soundInstance.updateState(speedFactor, worldX, worldY, worldZ);
                } else {
                    state.stopSound();
                }

                // ---- INWARD PORTAL SUCTION PARTICLES ----
                if (isConverging) {
                    // Spawns 1 to 3 suction particles per tick as speed increases
                    int suctionCount = (int) Math.ceil(deltaTicks * (0.8 + 2.2 * speedFactor));
                    for (int p = 0; p < suctionCount; p++) {
                        double pAngle = random.nextDouble() * Math.PI * 2.0;
                        double radius = 0.35 + (random.nextDouble() * 0.25); // Outer rim of pot

                        // Spawn offset relative to center coordinates
                        double ox = Math.cos(pAngle) * radius;
                        double oy = (random.nextDouble() - 0.3) * 0.25;
                        double oz = Math.sin(pAngle) * radius;

                        Minecraft.getInstance().particleEngine.createParticle(
                                ParticleTypes.PORTAL,
                                worldX, worldY, worldZ,
                                ox, oy, oz
                        );
                    }
                }

                // ---- HIGH SPEED FOCUSING BEAM PARTICLES ----
                if (state.speed >= 150.0) {
                    int hexColor = TransmutationFluid.SPICE_ESSENCE.getHexColor();
                    float baseR = ((hexColor >> 16) & 0xFF) / 255.0F;
                    float baseG = ((hexColor >> 8) & 0xFF) / 255.0F;
                    float baseB = (hexColor & 0xFF) / 255.0F;

                    float beamFactor = (float) GeneralUtils.clamp(0.0, (state.speed - 150.0) / (180.0 - 150.0), 1.0);
                    double spreadFactor = Math.pow(1.0 - beamFactor, 2.0);
                    double horizontalSpread = 0.05 * spreadFactor;

                    double vy = 0.02 + (0.33 * beamFactor) + (random.nextDouble() * 0.03);
                    double vx = (random.nextDouble() - 0.5) * horizontalSpread;
                    double vz = (random.nextDouble() - 0.5) * horizontalSpread;

                    int particleCount = (int) Math.ceil(deltaTicks * (2.0 + 3.0 * beamFactor));

                    for (int p = 0; p < particleCount; p++) {
                        float pr = GeneralUtils.clamp(0.0F, baseR * (0.85F + random.nextFloat() * 0.30F), 1.0F);
                        float pg = GeneralUtils.clamp(0.0F, baseG * (0.85F + random.nextFloat() * 0.30F), 1.0F);
                        float pb = GeneralUtils.clamp(0.0F, baseB * (0.85F + random.nextFloat() * 0.30F), 1.0F);

                        if (random.nextFloat() < (0.1F + 0.25F * beamFactor)) {
                            pr = Math.min(1.0F, pr + 0.40F);
                            pg = Math.min(1.0F, pg + 0.40F);
                            pb = Math.min(1.0F, pb + 0.40F);
                        }

                        Particle particle = Minecraft.getInstance().particleEngine.createParticle(ParticleTypes.GLOW, worldX, worldY, worldZ, 0, 0, 0);
                        if (particle != null) {
                            particle.setColor(pr, pg, pb);
                            particle.setParticleSpeed(vx, vy, vz);
                        }
                    }
                }

                poseStack.translate(x, itemY, z);
                poseStack.mulPose(Axis.YP.rotationDegrees(spin));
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

        // Clean up ingredient state when pot is empty
        if (!hasIngredients) {
            IngredientAnimationState state = ingredientStates.get(be);
            if (state != null) {
                state.stopSound();
            }
            ingredientStates.remove(be);
        }
    }


    private final Map<CampfirePotBlockEntity, CatalystAnimationState> catalystStates = new WeakHashMap<>();
    private static class CatalystAnimationState {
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
            catalystStates.remove(be);
            return;
        }

        double time = (be.getLevel().getGameTime() % 240000L) + partialTick;


        // ---- CATALYST STACK ANIMATION ----

        // Fetch or create client animation state for this specific BlockEntity instance
        CatalystAnimationState state = catalystStates.computeIfAbsent(be, k -> new CatalystAnimationState());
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
            float pulseShape = (float) Math.pow(Math.abs(Math.cos(cycleProgress * Math.PI)), 3.0);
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
            SpiceWeavingStrand strand = ModStrands.getByCatalyst(catalyst);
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



        // ---- RENDER CATALYST ----
        poseStack.pushPose();

        // common for stack and nametag
        poseStack.translate(x, y, z);
        poseStack.scale(0.32F, 0.32F, 0.32F);

        // CATALYST STACK
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees((float) (-currentAngle - 90.0))); // look towards the center
        poseStack.mulPose(Axis.XP.rotationDegrees(30.0f)); // look slightly downwards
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

        // CATALYST STRAND NAME TAG (when idle)
        if (!be.isTransmutingAny()) {
            SpiceWeavingStrand strand = ModStrands.getByCatalyst(catalyst);
            String descId = strand == null ? "strand.duned.none" : strand.getDescriptionId();
            Style style = strand == null ? Style.EMPTY.withColor(0xFFFFFF) : Style.EMPTY.withColor(strand.getHexColor());
            renderStrandNameTag(be, Component.translatable(descId).withStyle(style), poseStack, bufferSource, packedLight);
        }

        poseStack.popPose();
    }






    protected void renderStrandNameTag(CampfirePotBlockEntity be, Component strandName, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        // Only render if within normal entity look/render distance bounds
        double distanceSq = entityRenderDispatcher.distanceToSqr(be.getBlockPos().getX() + 0.5D, be.getBlockPos().getY() + 0.5D, be.getBlockPos().getZ() + 0.5D);
        if (distanceSq > 4096.0D) { // 64 blocks max distance
            return;
        }
        poseStack.pushPose();

        // Translate to the middle-top and horizontally
        poseStack.translate(0.0F, 1.0F, 0.0F);

        // Face the player
        poseStack.mulPose(entityRenderDispatcher.cameraOrientation());

        // Shrink down text and invert screen matrix vectors so text prints correctly
        poseStack.scale(-0.05F, -0.05F, 0.05F);

        // Calculate transparency settings and alignment adjustments
        float backgroundOpacity = Minecraft.getInstance().options.getBackgroundOpacity(0.25F);
        int backgroundColor = (int)(backgroundOpacity * 255.0F) << 24;
        float xOffset = (float)(-this.font.width(strandName) / 2);

        Matrix4f matrix4f = poseStack.last().pose();
        this.font.drawInBatch(strandName, xOffset, 0.0F, 553648127, false, matrix4f, bufferSource, Font.DisplayMode.SEE_THROUGH, backgroundColor, packedLight);
        this.font.drawInBatch(strandName, xOffset, 0.0F, -1, false, matrix4f, bufferSource, Font.DisplayMode.NORMAL, 0, packedLight);

        poseStack.popPose();
    }



    private static float getPseudoRandomFloat(long seed, int salt) {
        long h = seed * 0x9E3779B97F4A7C15L + salt * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        h = h ^ (h >>> 31);
        return (float) ((h & 0xFFFFFF) / (double) 0x1000000);
    }





    public static class ConvergenceSoundInstance extends AbstractTickableSoundInstance {
        private final CampfirePotBlockEntity be;
        private float targetPitch = 0.5F;
        private float targetVolume = 0.5F;
        private int ticksSinceUpdate = 0;

        public ConvergenceSoundInstance(CampfirePotBlockEntity be) {
            super(SoundEvents.ELYTRA_FLYING, SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
            this.be = be;
            this.looping = true;
            this.delay = 0;
            this.volume = 0.5F;
            this.pitch = 0.5F;
            this.x = be.getBlockPos().getX() + 0.5;
            this.y = be.getBlockPos().getY() + 0.8;
            this.z = be.getBlockPos().getZ() + 0.5;
        }

        public void updateState(float speedFactor, double worldX, double worldY, double worldZ) {
            this.x = worldX;
            this.y = worldY;
            this.z = worldZ;

            // Reset watchdog timer on every render frame update
            this.ticksSinceUpdate = 0;

            // Pitch ramps from 0.5F (deep resonant hum) to 1.8F (bright spinning turbine)
            this.targetPitch = 0.5F + (1.3F * speedFactor);

            // Volume scales smoothly from 0.4F to 1.0F
            this.targetVolume = 0.4F + (0.6F * speedFactor);
        }

        @Override
        public void tick() {
            this.ticksSinceUpdate++;

            // Stop if block entity is removed, unloaded, or renderer hasn't updated in > 5 ticks (frustum culling)
            if (this.be.isRemoved() || this.be.getLevel() == null || this.ticksSinceUpdate > 5) {
                this.stop();
                return;
            }
            // Smoothly blend pitch and volume towards targets
            this.pitch += (this.targetPitch - this.pitch) * 0.2F;
            this.volume += (this.targetVolume - this.volume) * 0.2F;
        }

        public void stopSound() {
            this.stop();
        }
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
