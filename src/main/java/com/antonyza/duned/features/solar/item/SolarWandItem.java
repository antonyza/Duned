package com.antonyza.duned.features.solar.item;

import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.features.general.client.ClientBlockHighlighter;
import com.antonyza.duned.features.solar.block.entity.SolarPanelBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class SolarWandItem extends Item {

    // helper records
    public record BlockingResult(BlockPos pos, Vec3 hitLocation) {}
    public record AlignmentAngles(float yaw, float pitch) {}

    public SolarWandItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResult useOn(@NotNull UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;

        BlockPos clickedPos = context.getClickedPos();
        ItemStack stack = context.getItemInHand();

        // Crouch + Right-Click -> Save solar core
        if (player.isCrouching()) {
            return handleTargetBinding(level, player, stack, clickedPos);
        }

        // Regular Right-Click on Solar Panel -> Align
        BlockEntity be = level.getBlockEntity(clickedPos);
        if (be instanceof SolarPanelBlockEntity solarBE) {
            return handlePanelAlignment(level, player, stack, clickedPos, solarBE);
        }

        return InteractionResult.PASS;
    }

    // ==========================================
    // ---            TARGET BINDING          ---
    // ==========================================

    private InteractionResult handleTargetBinding(Level level, Player player, ItemStack stack, BlockPos clickedPos) {
        if (!isValidTargetBlock(level, clickedPos)) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            CompoundTag tag = stack.getOrCreateTag();
            tag.put("targetPos", NbtUtils.writeBlockPos(clickedPos));

            player.displayClientMessage(
                    Component.literal("Linked wand to target at [" + clickedPos.toShortString() + "]")
                            .withStyle(ChatFormatting.GREEN), true
            );
            level.playSound(null, clickedPos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }



    // ==========================================
    // ---           PANEL ALIGNMENT          ---
    // ==========================================

    private InteractionResult handlePanelAlignment(Level level, Player player, ItemStack stack, BlockPos clickedPos, SolarPanelBlockEntity solarBE) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains("targetPos")) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("No target stored! Crouch + Right-Click a target first.").withStyle(ChatFormatting.RED), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        BlockPos targetPos = NbtUtils.readBlockPos(tag.getCompound("targetPos"));
        Vec3 panelOrigin = Vec3.atCenterOf(clickedPos);
        Vec3 targetPoint = getTargetFocusPoint(level, targetPos);

        // --- LINE OF SIGHT CHECK ---
        BlockingResult blockingHit = findBlockingBlock(level, panelOrigin, targetPoint, clickedPos, targetPos, player);
        if (blockingHit != null) {
            return handleBlockedLineOfSight(level, player, clickedPos, blockingHit);
        }

        // --- ANGLE CALCULATIONS & ALIGNMENT ---
        if (!level.isClientSide()) {
            AlignmentAngles angles = calculateAngles(panelOrigin, targetPoint);
            int minPitch = DunedConfig.SOLAR_PANEL_MIN_PITCH.get();
            int maxPitch = DunedConfig.SOLAR_PANEL_MAX_PITCH.get();

            if (angles.pitch() < minPitch || angles.pitch() > maxPitch) {
                player.displayClientMessage(
                        Component.literal("Target angle is out of bounds (" + Math.round(angles.pitch()) + "°). Allowed range: " + minPitch + "° - " + maxPitch + "°")
                                .withStyle(ChatFormatting.RED), true
                );
                level.playSound(null, clickedPos, SoundEvents.DISPENSER_FAIL, SoundSource.BLOCKS, 1.0F, 1.2F);
            } else {
                solarBE.setAbsoluteTargetAngles(angles.yaw(), angles.pitch());
                level.playSound(null, clickedPos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1.0F, 0.7F);
                player.displayClientMessage(
                        Component.literal("Linked solar panel to target at [" + targetPos.toShortString() + "]")
                                .withStyle(ChatFormatting.GREEN), true
                );

                if (level instanceof ServerLevel serverLevel) {
                    spawnLaserRay(serverLevel, panelOrigin, targetPoint, new Vector3f(0.0F, 0.9F, 1.0F), clickedPos, targetPos); // CYAN
                }
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    private InteractionResult handleBlockedLineOfSight(Level level, Player player, BlockPos clickedPos, BlockingResult blockingHit) {
        BlockPos blockingPos = blockingHit.pos();
        Vec3 exactHitPoint = blockingHit.hitLocation();

        if (level.isClientSide()) {
            ClientBlockHighlighter.addHighlight(blockingPos, 100);
        } else {
            player.displayClientMessage(
                    Component.literal("Line of sight blocked by block at [" + blockingPos.toShortString() + "]")
                            .withStyle(ChatFormatting.RED), true
            );
            level.playSound(null, clickedPos, SoundEvents.DISPENSER_FAIL, SoundSource.BLOCKS, 1.0F, 1.2F);

            if (level instanceof ServerLevel serverLevel) {
                spawnLaserRay(serverLevel, Vec3.atCenterOf(clickedPos), exactHitPoint, new Vector3f(1.0F, 0.0F, 0.0F), clickedPos, blockingPos); // RED
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }


    // ==========================================
    // ---              HELPERS               ---
    // ==========================================

    // Checks if a block is a valid target for the Solar Wand
    private boolean isValidTargetBlock(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(Blocks.BEACON);
    }

    private Vec3 getTargetFocusPoint(Level level, BlockPos targetPos) {
        // 1x1: Top-center
        return Vec3.atCenterOf(targetPos).add(0.0, 0.5, 0.0);
    }

    // calculate yaw and pitch from origin to target vector
    private AlignmentAngles calculateAngles(Vec3 origin, Vec3 target) {
        double dx = target.x - origin.x;
        double dy = target.y - origin.y;
        double dz = target.z - origin.z;

        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
        float elevation = (float) Math.toDegrees(Math.atan2(dy, horizontalDistance));
        float pitch = 90.0F - elevation;

        return new AlignmentAngles(yaw, pitch);
    }

    // ==========================================
    // ---       RAYCASTING & PARTICLES       ---
    // ==========================================

    private void spawnLaserRay(ServerLevel level, Vec3 start, Vec3 end, Vector3f color, BlockPos... watchPositions) {
        DustParticleOptions laserParticle = new DustParticleOptions(color, 1.0F);

        double distance = start.distanceTo(end);
        Vec3 dir = end.subtract(start).normalize();
        double step = 0.25;

        for (int i = 0; i < 8; i++) {
            long delayMs = i * 250L;
            CompletableFuture.delayedExecutor(delayMs, TimeUnit.MILLISECONDS).execute(() -> {
                level.getServer().execute(() -> {
                    for (BlockPos pos : watchPositions) {
                        if (pos != null && level.getBlockState(pos).isAir()) {
                            return;
                        }
                    }
                    for (double d = 0; d <= distance; d += step) {
                        Vec3 point = start.add(dir.scale(d));
                        level.sendParticles(laserParticle, point.x, point.y, point.z, 1, 0.0, 0.0, 0.0, 0.0);
                    }
                });
            });
        }
    }

    // check line of sight between start and end for solar panel -> solar core
    @Nullable
    private BlockingResult findBlockingBlock(Level level, Vec3 start, Vec3 end, BlockPos startPos, BlockPos targetPos, Player player) {
        Vec3 currentStart = start;
        Vec3 dir = end.subtract(start).normalize();

        while (true) {
            BlockHitResult hit = level.clip(new ClipContext(
                    currentStart,
                    end,
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE,
                    player
            ));

            if (hit.getType() == HitResult.Type.MISS) {
                return null; // path is completely clear
            }

            BlockPos hitPos = hit.getBlockPos();

            if (hitPos.equals(targetPos)) {
                return null; // hit target successfully
            }

            if (hitPos.equals(startPos)) {
                // Ignore origin panel block and step slightly forward
                currentStart = hit.getLocation().add(dir.scale(0.05));
                if (currentStart.distanceTo(end) < 0.1) return null;
                continue;
            }

            return new BlockingResult(hitPos, hit.getLocation()); // found obstacle
        }
    }


    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains("targetPos")) {
            BlockPos targetPos = NbtUtils.readBlockPos(tag.getCompound("targetPos"));
            tooltip.add(Component.literal("Linked Position: " + targetPos.getX() + ", " + targetPos.getY() + ", " + targetPos.getZ()).withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.add(Component.literal("No target linked. Crouch + Right-Click a Beacon to link.").withStyle(ChatFormatting.GRAY));
        }
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
