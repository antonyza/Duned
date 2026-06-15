package com.antonyza.duned.features.basin.block.entity;

import com.antonyza.duned.features.basin.block.BasinControllerBlock;
import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.registry.ModTags;
import com.antonyza.duned.registry.ModBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

public class BasinControllerBlockEntity extends BlockEntity {
    private boolean isStructureValid = false;
    private final List<BlockPos> structuralComponents = new ArrayList<>();
    private Block catalystBlock = Blocks.AIR;
    private AABB interiorBox = new AABB(0, 0, 0, 0, 0, 0);
    private Component lastErrorMessage = Component.translatable("message.duned.basin.error").withStyle(ChatFormatting.RED);;

    public BasinControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BASIN_CONTROLLER_BE.get(), pos, state);
    }


    public void scanAndValidateStructure() {
        if (this.level == null || this.level.isClientSide) return;

        // get block right behind the controller
        BlockState controllerState = this.getBlockState();
        BlockPos startInside = this.worldPosition.relative(controllerState.getValue(BasinControllerBlock.FACING).getOpposite());
        if (!level.getBlockState(startInside).isAir()) { // fail fast is controller's back is blocked
            invalidateStructure(Component.translatable("message.duned.basin.error.blocked"));
            return;
        }

        // project rays to find edge walls
        int minW = DunedConfig.MIN_BASIN_WIDTH.get();
        int minH = DunedConfig.MIN_BASIN_HEIGHT.get();
        int maxW = DunedConfig.MAX_BASIN_WIDTH.get();
        int maxH = DunedConfig.MAX_BASIN_HEIGHT.get();
        int wDist = getEdgeDistance(startInside, Direction.WEST, maxW);
        int eDist = getEdgeDistance(startInside, Direction.EAST, maxW);
        int nDist = getEdgeDistance(startInside, Direction.NORTH, maxW);
        int sDist = getEdgeDistance(startInside, Direction.SOUTH, maxW);
        int dDist = getEdgeDistance(startInside, Direction.DOWN, maxH);
        int uDist = getEdgeDistance(startInside, Direction.UP, maxH);

        // break instantly if any path hits search limits without finding an edge wall
        if (wDist == -1 || eDist == -1 || nDist == -1 || sDist == -1 || dDist == -1 || uDist == -1) {
            invalidateStructure(Component.translatable("message.duned.basin.error.no_wall"));
            return;
        }

        // inner air space coordinates from discovered offsets
        int minX = startInside.getX() - wDist + 1, maxX = startInside.getX() + eDist - 1;
        int minZ = startInside.getZ() - nDist + 1, maxZ = startInside.getZ() + sDist - 1;
        int minY = startInside.getY() - dDist + 1, maxY = startInside.getY() + uDist - 1;


        // validate size dimensions against minimum and maximum
        int w = maxX - minX + 1, l = maxZ - minZ + 1, h = maxY - minY + 1;
        if (w < minW || l < minW || h < minH) { // small
            invalidateStructure(Component.translatable("message.duned.basin.error.too_small"));
            return;
        }
        if (w > maxW || l > maxW || h > maxH) { // large
            invalidateStructure(Component.translatable("message.duned.basin.error.too_large"));
            return;
        }

        // get catalyst from floor block
        List<BlockPos> discoveredComponents = new ArrayList<>();
        Block detectedCatalyst = level.getBlockState(new BlockPos(startInside.getX(), minY - 1, startInside.getZ())).getBlock();
        if (detectedCatalyst.defaultBlockState().isAir()) {
            invalidateStructure(Component.translatable("message.duned.basin.error.invalid_catalyst"));
            return;
        }

        // pass a: scan 3d interior box volume for air, uniform catalyst floor and valid basin block ceiling
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                // check catalyst floor layer
                if (level.getBlockState(new BlockPos(x, minY - 1, z)).getBlock() != detectedCatalyst) {
                    invalidateStructure(Component.translatable("message.duned.basin.error.mixed_floor"));
                    return;
                }

                // check ceiling layer
                BlockPos ceilingPos = new BlockPos(x, maxY + 1, z);
                if (!level.getBlockState(ceilingPos).is(ModTags.Blocks.BASIN_BLOCKS)) {
                    invalidateStructure(Component.translatable("message.duned.basin.error.hole_ceiling"));
                    return;
                }
                discoveredComponents.add(ceilingPos.immutable());

                // check that every single block inside the 3d pocket volume is clear air
                for (int yCoord = minY; yCoord <= maxY; yCoord++) {
                    if (!level.getBlockState(new BlockPos(x, yCoord, z)).isAir()) {
                        invalidateStructure(Component.translatable("message.duned.basin.error.obstructed"));
                        return;
                    }
                }
            }
        }

        // pass b: outer wall faces across the entire vertical height span without corners
        for (int yCoord = minY; yCoord <= maxY; yCoord++) {
            for (int x = minX; x <= maxX; x++) {
                if (!checkWall(new BlockPos(x, yCoord, minZ - 1), discoveredComponents) || !checkWall(new BlockPos(x, yCoord, maxZ + 1), discoveredComponents)) return;
            }
            for (int z = minZ; z <= maxZ; z++) {
                if (!checkWall(new BlockPos(minX - 1, yCoord, z), discoveredComponents) || !checkWall(new BlockPos(maxX + 1, yCoord, z), discoveredComponents)) return;
            }
        }

        // SUCCESS
        this.isStructureValid = true;
        this.catalystBlock = detectedCatalyst;
        this.lastErrorMessage = Component.empty();
        this.structuralComponents.clear();
        this.structuralComponents.addAll(discoveredComponents);
        this.interiorBox = new AABB(minX, minY, minZ, maxX + 1, maxY + 1, maxZ + 1);
        level.setBlock(this.worldPosition, controllerState.setValue(BasinControllerBlock.ERROR, false), 2);
        this.markUpdated();
    }

    private int getEdgeDistance(BlockPos start, Direction dir, int max) {
        for (int i = 0; i <= max; i++) {
            if (isBasinBlock(start.relative(dir, i))) return i;
        }
        return -1;
    }

    private boolean isBasinBlock(BlockPos pos) {
        return this.level.getBlockState(pos).is(ModTags.Blocks.BASIN_BLOCKS);
    }
    private boolean checkWall(BlockPos pos, List<BlockPos> list) {
        if (pos.equals(this.worldPosition)) return true;
        if (!isBasinBlock(pos)) {
            invalidateStructure(Component.translatable("message.duned.basin.error.hole_wall"));
            return false;
        }
        list.add(pos.immutable());
        return true;
    }

    public void invalidateStructure(Component reason) {
        this.isStructureValid = false;
        this.catalystBlock = Blocks.AIR;
        this.structuralComponents.clear();
        this.interiorBox = new AABB(0, 0, 0, 0, 0, 0);
        this.lastErrorMessage = reason.copy().withStyle(ChatFormatting.RED);

        BlockState state = this.getBlockState();
        if (state.hasProperty(BasinControllerBlock.ERROR) && !state.getValue(BasinControllerBlock.ERROR)) {
            if (level != null) level.setBlock(this.worldPosition, state.setValue(BasinControllerBlock.ERROR, true), 2);
        }
        this.markUpdated();
    }

    private void markUpdated() {
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
            this.level.updateNeighbourForOutputSignal(this.getBlockPos(), this.getBlockState().getBlock());
        }
    }


    // getters
    public Component getLastErrorMessage() {
        return this.lastErrorMessage;
    }
    public Block getCatalystBlock() {
        return this.catalystBlock;
    }
    public boolean isStructureValid() {
        return this.isStructureValid;
    }
    public AABB getInteriorBox() {
        return this.interiorBox;
    }

}
