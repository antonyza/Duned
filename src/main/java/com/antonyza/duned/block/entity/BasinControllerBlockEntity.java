package com.antonyza.duned.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public class BasinControllerBlockEntity extends BlockEntity {
    private boolean isStructureValid = false;
    private final List<BlockPos> structuralComponents = new ArrayList<>();

    public BasinControllerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
