package com.antonyza.duned.block;

import com.antonyza.duned.item.ModItems;
import com.antonyza.duned.util.GeneralUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.function.IntConsumer;

public class BoilingPotBlock extends AbstractCauldronBlock implements SimpleWaterloggedBlock {
    public static final int UNBOILED_WATER_COLOR = 0x3F76E4;
    public static final int BOILED_WATER_COLOR = 0x84E2FF;

    public static final int capacity = 1; // max levels (0-1)
    private static final float RAIN_FILL_CHANCE = 0.05F;

    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 8, 14);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, capacity);
    public static final BooleanProperty BOILED =  BooleanProperty.create("boiled");
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public BoilingPotBlock(Properties properties){
        super(properties, Collections.emptyMap());
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LEVEL, 0).setValue(BOILED, false).setValue(WATERLOGGED, false));
    }

    @Override
    public @NotNull InteractionResult use(BlockState state, @NotNull Level level, @NotNull BlockPos pos, Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {

        boolean shouldBeBoiled = player.getItemInHand(hand).is(ModItems.BOILED_WATER_BOTTLE.get());
        InteractionResult result = handleWaterInteractions(level, pos, player, hand, state.getValue(LEVEL), capacity, state.getValue(BOILED), (toAdd) -> {
            int newLevel = GeneralUtils.capInside(0, state.getValue(LEVEL) + toAdd, capacity);
            boolean newBoiled = state.getValue(BOILED); // keep current status by default

            if (toAdd > 0) {
                newBoiled = shouldBeBoiled;
            } else if (newLevel == 0) {
                // reset the boil
                newBoiled = false;
            }

            BlockState newState = state.setValue(LEVEL, newLevel).setValue(BOILED, newBoiled);
            level.setBlock(pos, newState, 3);
            level.updateNeighborsAt(pos, this);
        });
        if (result != InteractionResult.PASS) return result;

        return InteractionResult.PASS;
    }

    public static InteractionResult handleWaterInteractions(Level level, BlockPos pos, Player player, InteractionHand hand, int currentLevel, int capacity, boolean boiled,IntConsumer updater) {
        ItemStack stack = player.getItemInHand(hand);

        // Glass Bottle -> Take
        if (stack.is(Items.GLASS_BOTTLE) && currentLevel > 0) {
            if (!level.isClientSide) {
                ItemStack waterBottle;
                if (boiled){
                    waterBottle = new ItemStack(ModItems.BOILED_WATER_BOTTLE.get());
                }else{
                    waterBottle = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER);
                }
                if (!player.isCreative()){
                    stack.shrink(1);
                    if (stack.isEmpty() && !player.getInventory().contains(waterBottle)){
                        player.setItemInHand(hand, waterBottle);
                    }else if (!player.getInventory().add(waterBottle)){
                        player.drop(waterBottle, false);
                    }
                }else{
                    if (!player.getInventory().contains(waterBottle)){
                        player.getInventory().add(waterBottle);
                    }
                }

                updater.accept(-1);

                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // Potion (Water/Boiled Water) -> Add
        if (((stack.is(Items.POTION) && PotionUtils.getPotion(stack) == Potions.WATER) || stack.is(ModItems.BOILED_WATER_BOTTLE.get())) && currentLevel < capacity){
            if (!level.isClientSide) {
                if (!player.isCreative()) {
                    ItemStack emptyBottle = new ItemStack(Items.GLASS_BOTTLE);
                    stack.shrink(1);
                    if (stack.isEmpty()) {
                        player.setItemInHand(hand, emptyBottle);
                    } else if (!player.getInventory().add(emptyBottle)) {
                        player.drop(emptyBottle, false);
                    }
                }

                updater.accept(1);

                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }


    private void setWaterLevel(Level level, BlockPos pos, BlockState state, int newLevel) {
        int cappedLvl = GeneralUtils.capInside(0, newLevel, capacity);
        level.setBlock(pos, state.setValue(LEVEL, cappedLvl), 3);
        level.updateNeighborsAt(pos, this);
    }
    private void addWaterLevel(Level level, BlockPos pos, BlockState state, int toAdd) {
        setWaterLevel(level, pos, state, state.getValue(LEVEL) + toAdd);
    }

    public static ItemStack getPotItemStack(int waterLevel, boolean isBoiled){
        ItemStack pot = new ItemStack(ModBlocks.BOILING_POT.get());
        if (waterLevel > 0) {
            CompoundTag tag = new CompoundTag();
            tag.putInt("waterLevel", waterLevel);
            tag.putBoolean("boiled", isBoiled);
            pot.setTag(tag);
        }
        return pot;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag) {
        if (stack.hasTag() && stack.getTag() != null && stack.getTag().contains("waterLevel")) {
            CompoundTag tag = stack.getTag();

            int currentLevel = tag.getInt("waterLevel");
            if (currentLevel > 0) {
                if (tag.contains("boiled") && tag.getBoolean("boiled")) {
                    tooltip.add(Component.translatable("tooltip.duned.boiling_pot.boiled").withStyle(Style.EMPTY.withColor(BOILED_WATER_COLOR)));
                }else{
                    tooltip.add(Component.translatable("tooltip.duned.boiling_pot.unboiled").withStyle(Style.EMPTY.withColor(UNBOILED_WATER_COLOR)));
                }

                super.appendHoverText(stack, level, tooltip, flag);
                return;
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
        return state.getValue(LEVEL) == capacity;
    }

    @Override
    protected double getContentHeight(BlockState state){
        return (6.0 + (double)state.getValue(LEVEL) * 3.0) / 16.0;
    }

    @Override
    public void handlePrecipitation(BlockState state, Level level, BlockPos pos, Biome.Precipitation precipitation) {
        if (shouldHandlePrecipitation(level, state, precipitation)) {
            this.addWaterLevel(level, pos, state, 1);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
        }
    }
    private static boolean shouldHandlePrecipitation(Level level, BlockState state, Biome.Precipitation precipitation) {
        if (precipitation == Biome.Precipitation.RAIN && state.getValue(LEVEL) < capacity) {
            return level.getRandom().nextFloat() < RAIN_FILL_CHANCE;
        }
        return false;
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        //disable
    }


    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player){
        if (!level.isClientSide && !player.isCreative()){
            int currentLevel = state.getValue(LEVEL);
            boolean boiled = state.getValue(BOILED);

            ItemStack pot = getPotItemStack(currentLevel, boiled);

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

            if (tag.contains("waterLevel")){
                int savedLevel = stack.getTag().getInt("waterLevel");
                savedLevel = GeneralUtils.capInside(0, savedLevel, capacity);
                state = state.setValue(LEVEL, savedLevel);
            } else {
                state = state.setValue(LEVEL, 0);
            }

            if (tag.contains("boiled")) {
                boolean boiled = stack.getTag().getBoolean("boiled");
                state = state.setValue(BOILED, boiled);
            } else {
                state = state.setValue(BOILED, false);
            }
        }else{
            state = state.setValue(LEVEL, 0).setValue(BOILED, false);
        }

        return state;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LEVEL, BOILED, WATERLOGGED);
    }


    // needs waterlogging to not be replaced by water ????????
    @Override
    public boolean canPlaceLiquid(@NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull Fluid fluid) {
        return false;
    }
}
