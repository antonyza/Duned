package com.antonyza.duned.features.campfirepot.block;

import com.antonyza.duned.features.transmutation.TransmutationFluid;
import com.antonyza.duned.features.campfirepot.BoilingPotInteractionHandler;
import com.antonyza.duned.registry.ModBlocks;
import com.antonyza.duned.features.general.GeneralUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

public class BoilingPotBlock extends AbstractCauldronBlock implements SimpleWaterloggedBlock {
    public static final int CAPACITY = 3;
    private static final float RAIN_FILL_CHANCE = 0.05F;

    private static final VoxelShape INSIDE = Block.box(4, 1, 4, 12, 8, 12);
    private static final VoxelShape SHAPE = Shapes.join(Block.box(2, 0, 2, 14, 8, 14), INSIDE, BooleanOp.ONLY_FIRST);

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, CAPACITY);
    public static final EnumProperty<TransmutationFluid> FLUID = EnumProperty.create("fluid", TransmutationFluid.class);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public BoilingPotBlock(Properties properties){
        super(properties, Collections.emptyMap());
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(LEVEL, 0)
                .setValue(FLUID, TransmutationFluid.EMPTY)
                .setValue(WATERLOGGED, false));
    }

    @Override
    public @NotNull InteractionResult use(BlockState state, @NotNull Level level, @NotNull BlockPos pos, Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {
        return BoilingPotInteractionHandler.handleWaterInteractions(level, pos, player, hand, state.getValue(LEVEL), CAPACITY, state.getValue(FLUID), (newLevel, newFluid) -> {
            setWaterLevel(level, pos, state, newLevel, newFluid);
        });
    }


    private void setWaterLevel(Level level, BlockPos pos, BlockState state, int newLevel, TransmutationFluid fluid) {
        int cappedLvl = GeneralUtils.clamp(0, newLevel, CAPACITY);
        TransmutationFluid newFluid = (cappedLvl == 0) ? TransmutationFluid.EMPTY : fluid;

        if (state.getValue(LEVEL) == cappedLvl && state.getValue(FLUID) == newFluid) return;

        level.setBlock(pos, state.setValue(LEVEL, cappedLvl).setValue(FLUID, newFluid), 3);
    }

    public static ItemStack getPotItemStack(int waterLevel, TransmutationFluid fluid){
        ItemStack pot = new ItemStack(ModBlocks.BOILING_POT.get());
        if (waterLevel > 0 && fluid != TransmutationFluid.EMPTY) {
            CompoundTag tag = new CompoundTag();
            tag.putInt("waterLevel", waterLevel);
            tag.putString("fluid", fluid.getSerializedName());
            pot.setTag(tag);
        }
        return pot;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        if (stack.hasTag() && stack.getTag() != null && stack.getTag().contains("waterLevel")) {
            CompoundTag tag = stack.getTag();
            int currentLevel = tag.getInt("waterLevel");

            // not empty w/ fluid
            if (currentLevel > 0 && tag.contains("fluid")) {
                String fluidStr = tag.getString("fluid");
                TransmutationFluid fluid = TransmutationFluid.EMPTY;

                for (TransmutationFluid f : TransmutationFluid.values()) {
                    if (f.getSerializedName().equals(fluidStr)) {
                        fluid = f;
                        break;
                    }
                }

                if (fluid != TransmutationFluid.EMPTY) { // safety check
                    MutableComponent fluidText = Component.translatable("tooltip.duned.boiling_pot." + fluid.getSerializedName()).withStyle(Style.EMPTY.withColor(fluid.getHexColor()));
                    MutableComponent levelText = Component.literal(" (" + currentLevel + "/" + CAPACITY + ")").withStyle(ChatFormatting.GRAY);
                    tooltip.add(fluidText.append(levelText));

                    super.appendHoverText(stack, level, tooltip, flag);
                    return;
                }
            }
        }

        tooltip.add(Component.translatable("tooltip.duned.boiling_pot.empty").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }


    @Override
    public @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context){
        return SHAPE;
    }

    @Override
    public @NotNull VoxelShape getInteractionShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos) {
        return SHAPE;
    }

    @Override
    public boolean isFull(BlockState state){
        return state.getValue(LEVEL) == CAPACITY;
    }

    @Override
    protected double getContentHeight(BlockState state){
        return (6.0 + (double)state.getValue(LEVEL) * 3.0) / 16.0;
    }

    @Override
    public void handlePrecipitation(BlockState state, @NotNull Level level, @NotNull BlockPos pos, Biome.@NotNull Precipitation precipitation) {
        TransmutationFluid currentFluid = state.getValue(FLUID);

        if (precipitation == Biome.Precipitation.RAIN && state.getValue(LEVEL) < CAPACITY) {
            // rain only fills empty or already dirty pots
            if (currentFluid == TransmutationFluid.EMPTY || currentFluid == TransmutationFluid.DIRTY_WATER) {
                if (level.getRandom().nextFloat() < RAIN_FILL_CHANCE) {
                    setWaterLevel(level, pos, state, state.getValue(LEVEL) + 1, TransmutationFluid.DIRTY_WATER);
                    level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
                }
            }
        }
    }

    @Override
    public void entityInside(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Entity entity) {
        // disabled
    }

    @Override
    public void playerWillDestroy(Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull Player player){
        if (!level.isClientSide && !player.isCreative()){
            int currentLevel = state.getValue(LEVEL);
            TransmutationFluid fluid = state.getValue(FLUID);

            ItemStack pot = getPotItemStack(currentLevel, fluid);
            ItemEntity itemEntity = new ItemEntity(level, pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f, pot);
            itemEntity.setDefaultPickUpDelay();
            level.addFreshEntity(itemEntity);
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(@NotNull BlockPlaceContext context){
        BlockState state = super.getStateForPlacement(context);
        if (state == null) state = this.defaultBlockState();
        state = state.setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(WATERLOGGED, false);

        ItemStack stack = context.getItemInHand();
        if (stack.hasTag() && stack.getTag() != null){
            CompoundTag tag = stack.getTag();

            int savedLevel = tag.contains("waterLevel") ? tag.getInt("waterLevel") : 0;
            savedLevel = GeneralUtils.clamp(0, savedLevel, CAPACITY);
            state = state.setValue(LEVEL, savedLevel);

            if (tag.contains("fluid")) {
                String fluidStr = tag.getString("fluid");
                TransmutationFluid savedFluid = TransmutationFluid.EMPTY;
                for (TransmutationFluid f : TransmutationFluid.values()) {
                    if (f.getSerializedName().equals(fluidStr)) {
                        savedFluid = f;
                        break;
                    }
                }
                state = state.setValue(FLUID, savedFluid);
            }
        }

        return state;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LEVEL, FLUID, WATERLOGGED);
    }

    @Override
    public boolean canPlaceLiquid(@NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull Fluid fluid) {
        return false;
    }
}