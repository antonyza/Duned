package com.antonyza.duned.features.stillsuit.block;

import com.antonyza.duned.features.general.GeneralUtils;
import com.antonyza.duned.registry.ModBlockEntities;
import com.antonyza.duned.features.stillsuit.block.entity.StillsuitUpgraderBlockEntity;
import com.antonyza.duned.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class StillsuitUpgraderBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty SPICE_LEVEL = IntegerProperty.create("spice_level", 0, 4);

    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 7, 15);

    public StillsuitUpgraderBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(SPICE_LEVEL, 0));
    }

    @Override
    public @NotNull InteractionResult use(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hitResult) {
        // add spice
        ItemStack heldItem = player.getItemInHand(hand);
        if (heldItem.is(ModItems.SPICE_MELANGE_FRESH.get()) && state.getValue(SPICE_LEVEL) < 4) {
            if (!level.isClientSide) {
                addSpice(state, level, pos, 1);

                level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 0.75F, 1.0F);
                if (!player.isCreative()) {
                    heldItem.shrink(1);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }


        // open menu
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        } else {
            this.openContainer(level, pos, player);
            return InteractionResult.CONSUME;
        }
    }

    public void openContainer(Level level, BlockPos pos, Player player) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof StillsuitUpgraderBlockEntity) {
            NetworkHooks.openScreen((ServerPlayer) player, (MenuProvider) blockEntity, pos);
        }
    }


    public void addSpice(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, int amount) {
        if (state.hasProperty(SPICE_LEVEL)) {
            int currentLevel = state.getValue(SPICE_LEVEL);
            int newLevel = GeneralUtils.clamp(0, currentLevel + amount, 4);
            if (currentLevel != newLevel) level.setBlock(pos, state.setValue(SPICE_LEVEL, newLevel), 3);
        }
    }



    @Override
    public void onRemove(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())){
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof StillsuitUpgraderBlockEntity) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), ((StillsuitUpgraderBlockEntity) blockEntity).getItemHandler().getStackInSlot(0));
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), ((StillsuitUpgraderBlockEntity) blockEntity).getItemHandler().getStackInSlot(1));

                level.updateNeighbourForOutputSignal(pos, this);
            }
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }


    // offsets (dx, dz) of each rod from the block center when in NORTH facing
    private static final double[][] baseOffsets = {
            { 0.3125, -0.3125}, // Rod 1 (North-East)
            {-0.3125, -0.3125}, // Rod 2 (North-West)
            {-0.3125,  0.3125}, // Rod 3 (South-West)
            { 0.3125,  0.3125}  // Rod 4 (South-East)
    };
    private static final DustParticleOptions PURPLE_SPICE_DUST = new DustParticleOptions(new Vector3f(0.65F, 0.10F, 0.85F), 0.6F); // 0.6F scale
    @Override
    public void animateTick(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull RandomSource random) {
        int spiceLevel = state.getValue(SPICE_LEVEL);
        if (spiceLevel <= 0) return;

        Direction facing = state.getValue(FACING);

        for (int i = 0; i < spiceLevel; i++) {
            if (random.nextFloat() < 0.4F) {
                double dx = baseOffsets[i][0];
                double dz = baseOffsets[i][1];

                // rotate (dx, dz) depending on FACING
                double rx, rz;
                switch (facing) {
                    case SOUTH -> { rx = -dx; rz = -dz; }
                    case EAST  -> { rx = -dz; rz =  dx; }
                    case WEST  -> { rx =  dz; rz = -dx; }
                    default    -> { rx =  dx; rz =  dz; } // NORTH
                }

                // final pos
                double px = pos.getX() + 0.5 + rx + (random.nextDouble() - 0.5) * 0.04;
                double py = pos.getY() + 0.5625 + (random.nextDouble() - 0.5) * 0.04;
                double pz = pos.getZ() + 0.5 + rz + (random.nextDouble() - 0.5) * 0.04;

                level.addParticle(PURPLE_SPICE_DUST, px, py, pz, 0.0, 0.002D, 0.0);
            }
        }
    }


    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context){
        Direction direction = context.getHorizontalDirection().getOpposite();

        return this.defaultBlockState()
                .setValue(FACING, direction)
                .setValue(SPICE_LEVEL, 0);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SPICE_LEVEL);
    }

    @Override
    public @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context){
        return SHAPE;
    }

    @Override
    public @NotNull RenderShape getRenderShape(@NotNull BlockState state){
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state){
        return new StillsuitUpgraderBlockEntity(pos, state);
    }

    @Override
    public MenuProvider getMenuProvider(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos){
        return new StillsuitUpgraderBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type){
        if (level.isClientSide()) return null;
        return createTickerHelper(type, ModBlockEntities.STILLSUIT_UPGRADER_BE.get(), StillsuitUpgraderBlockEntity::tick);
    }
}
