package com.antonyza.duned.features.solar.block.entity;

import com.antonyza.duned.features.solar.block.SolarPanelBlock;
import com.antonyza.duned.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class SolarPanelBlockEntity extends BlockEntity implements GeoBlockEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private float targetAngle = 0; // Y-axis target (yaw)
    private float visualAngle = 0; // Y-axis current (yaw)

    private float targetPitch = 0; // X-axis target (pitch)
    private float visualPitch = 0; // X-axis current (pitch)

    public SolarPanelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SOLAR_PANEL_BE.get(), pos, state);
    }


    // --- Yaw Getters / Setters ---
    public float getTargetAngle() { return this.targetAngle; }
    public float getVisualAngle() { return this.visualAngle; }
    public void setVisualAngle(float angle) { this.visualAngle = Mth.wrapDegrees(angle); }

    // --- Pitch Getters / Setters ---
    public float getTargetPitch() { return this.targetPitch; }
    public float getVisualPitch() { return this.visualPitch; }
    public void setVisualPitch(float pitch) { this.visualPitch = Mth.wrapDegrees(pitch); }


    // given world angle/pitch (not relative to facing direction)
    public void setAbsoluteTargetAngles(float worldYaw, float pitch) {
        BlockState state = this.getBlockState();
        if (state.hasProperty(SolarPanelBlock.FACING)) {
            float blockYaw = state.getValue(SolarPanelBlock.FACING).toYRot();
            this.targetAngle = Mth.wrapDegrees(worldYaw - blockYaw);
            this.targetPitch = Mth.wrapDegrees(pitch);
            markUpdated();
        }
    }


    private void markUpdated() {
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
            this.level.updateNeighbourForOutputSignal(this.getBlockPos(), this.getBlockState().getBlock());
        }
    }



    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putFloat("targetAngle", this.targetAngle);
        tag.putFloat("targetPitch", this.targetPitch);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        this.targetAngle = tag.getFloat("targetAngle");
        this.targetPitch = tag.getFloat("targetPitch");
        this.visualAngle = this.targetAngle; // snap instantly to rotation when first loading
        this.visualPitch = this.targetPitch;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        if (tag != null) {
            this.targetAngle = tag.getFloat("targetAngle");
            this.targetPitch = tag.getFloat("targetPitch");
            this.visualAngle = this.targetAngle; // snap instantly on chunk load
            this.visualPitch = this.targetPitch;
        }
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
        CompoundTag tag = pkt.getTag();
        if (tag != null) {
            this.targetAngle = tag.getFloat("targetAngle");
            this.targetPitch = tag.getFloat("targetPitch");
        }
    }

    @Override
    public @NotNull CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // handled via setCustomAnimations in the model
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
