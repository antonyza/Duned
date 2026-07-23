package com.antonyza.duned.features.boilingpot.block;

import com.antonyza.duned.features.boilingpot.BoilingPotFluid;
import com.antonyza.duned.features.boilingpot.BoilingPotInteractionHandler;
import com.antonyza.duned.features.boilingpot.CampfireConversion;
import com.antonyza.duned.registry.ModBlockEntities;
import com.antonyza.duned.registry.ModBlocks;
import com.antonyza.duned.features.boilingpot.block.entity.CampfirePotBlockEntity;
import com.antonyza.duned.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CampfirePotBlock extends BaseEntityBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty SPICY_FIRE = BooleanProperty.create("spicy_fire");
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 3);
    public static final EnumProperty<BoilingPotFluid> FLUID = EnumProperty.create("fluid", BoilingPotFluid.class);

    private static final VoxelShape INSIDE = Block.box(4, 8, 4, 12, 15, 12);
    private static final VoxelShape HOLLOW_POT = Shapes.join(Block.box(2, 7, 2, 14, 15, 14), INSIDE, BooleanOp.ONLY_FIRST);
    private static final VoxelShape CAMPFIRE_BASE = Block.box(0, 0, 0, 16, 7, 16);
    private static final VoxelShape SHAPE = Shapes.or(CAMPFIRE_BASE, HOLLOW_POT);
    private static final double POT_START_Y = 0.45;

    public CampfirePotBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(LIT, Boolean.FALSE)
                .setValue(FACING, Direction.NORTH)
                .setValue(SPICY_FIRE, Boolean.FALSE)
                .setValue(LEVEL, 0)
                .setValue(FLUID, BoilingPotFluid.EMPTY));
    }

    @Override
    @SuppressWarnings("deprecation")
    public @NotNull InteractionResult use(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hit){
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof CampfirePotBlockEntity potBE)) return InteractionResult.PASS;

        ItemStack heldItem = player.getItemInHand(hand);
        double hitY = hit.getLocation().y - pos.getY();

        // all campfire conversion methods below check held item, if true then it was successful
        // ON POT
        if (hitY >= POT_START_Y && CampfireConversion.tryPickupPot(level, pos, player, state, hand)) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // ON CAMPFIRE
        if (hitY < POT_START_Y && CampfireConversion.tryTogglePotSpicy(level, pos, player, heldItem, state)) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // ON CAMPFIRE
        if (hitY < POT_START_Y && CampfireConversion.tryTogglePotVanilla(level, pos, player, heldItem, state, hand)) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // Extinguish with shovel
        // ON CAMPFIRE
        if (hitY < POT_START_Y && heldItem.is(ItemTags.SHOVELS) && state.hasProperty(CampfirePotBlock.LIT) && state.getValue(CampfirePotBlock.LIT)) {
            dowse(player, level, pos, state);
            if (!level.isClientSide && !player.isCreative()){
                heldItem.hurtAndBreak(1, player, (p) -> p.broadcastBreakEvent(hand));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }


        // Bottle logic (recipes handled dynamically in BlockEntity Tick)
        // ON POT
        if (hitY >= POT_START_Y) {
            InteractionResult result = BoilingPotInteractionHandler.handleWaterInteractions(level, pos, player, hand, potBE.getWaterLevel(), 3, potBE.getCurrentFluid(), (newLevel, newFluid) -> {
                potBE.setCurrentFluid(newFluid);
                potBE.setWaterLevel(newLevel);
            });
            if (result != InteractionResult.PASS) return result;
        }



        // Item recipes (insert/extract with main hand)
        // ON POT
        if (hand == InteractionHand.MAIN_HAND && hitY >= POT_START_Y) {
            if (!heldItem.isEmpty()) { // try INSERT with stack in hand
                if (potBE.tryInsertIngredient(heldItem)) {
                    level.playSound(null, pos, SoundEvents.SPLASH_POTION_BREAK, SoundSource.BLOCKS, 0.5f, 1.2f);
                    return InteractionResult.sidedSuccess(level.isClientSide);
                }
            } else { // try EXTRACT with empty hands
                if (potBE.tryExtractIngredient(player)) {
                    level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5f, 1.2f);
                    return InteractionResult.sidedSuccess(level.isClientSide);
                }
            }
        }

        return InteractionResult.PASS;
    }

    public static void makeParticles(Level level, BlockPos pos, boolean isSpicyFire, boolean spawnExtraSmoke) {
        RandomSource randomsource = level.getRandom();
        SimpleParticleType simpleparticletype = isSpicyFire ? ModParticles.SPICY_SMOKE.get() : ParticleTypes.CAMPFIRE_COSY_SMOKE;
        level.addAlwaysVisibleParticle(simpleparticletype, true, (double)pos.getX() + 0.5D + randomsource.nextDouble() / 3.0D * (double)(randomsource.nextBoolean() ? 1 : -1), (double)pos.getY() + randomsource.nextDouble() + randomsource.nextDouble(), (double)pos.getZ() + 0.5D + randomsource.nextDouble() / 3.0D * (double)(randomsource.nextBoolean() ? 1 : -1), 0.0D, 0.07D, 0.0D);
        if (spawnExtraSmoke) {
            level.addParticle(ParticleTypes.SMOKE, (double)pos.getX() + 0.5D + randomsource.nextDouble() / 4.0D * (double)(randomsource.nextBoolean() ? 1 : -1), (double)pos.getY() + 0.4D, (double)pos.getZ() + 0.5D + randomsource.nextDouble() / 4.0D * (double)(randomsource.nextBoolean() ? 1 : -1), 0.0D, 0.005D, 0.0D);
        }
    }

    public static void dowse(Entity entity, LevelAccessor level, BlockPos pos, BlockState state) {
        if (!level.isClientSide()){
            level.playSound(null, pos, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.setBlock(pos, state.setValue(LIT, false), 3);
            level.gameEvent(entity, GameEvent.BLOCK_CHANGE, pos);
        }else {
            for (int i = 0; i < 20; ++i) {
                makeParticles((Level) level, pos, state.getValue(SPICY_FIRE), true);
            }
        }

        BlockEntity blockentity = level.getBlockEntity(pos);
        if (blockentity instanceof CampfirePotBlockEntity) {
            ((CampfirePotBlockEntity)blockentity).dowse();
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean hasAnalogOutputSignal(@NotNull BlockState state){
        return true;
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getAnalogOutputSignal(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof CampfirePotBlockEntity potBE){
            // output redstone based on boil progress
            if (potBE.isBoiling()) {
                return (int)(potBE.getBoilingProgress() * 15.0f);
            }
            // max signal if ready for recipes
            if (potBE.isReadyForFluidTransmutation() || potBE.isReadyForItemRecipes()) {
                return 15;
            }
        }
        return 0;
    }

    @Override
    @SuppressWarnings("deprecation")
    public @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context){
        return SHAPE;
    }

    @Override
    @SuppressWarnings("deprecation")
    public @NotNull RenderShape getRenderShape(@NotNull BlockState state){
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state){
        return new CampfirePotBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context){
        Direction direction = context.getHorizontalDirection().getOpposite();

        return this.defaultBlockState()
                .setValue(LIT, true)
                .setValue(FACING, direction)
                .setValue(SPICY_FIRE, false)
                .setValue(LEVEL, 0)
                .setValue(FLUID, BoilingPotFluid.EMPTY);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT, FACING, SPICY_FIRE, LEVEL, FLUID);
    }


    @Override
    @SuppressWarnings("deprecation")
    public void onRemove(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState newState, boolean movedByPiston) {
        // if block changed -> drop items
        if (!state.is(newState.getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof CampfirePotBlockEntity potBE) {
                Containers.dropContents(level, pos, potBE);
                level.updateNeighbourForOutputSignal(pos, this);
            }
        }

        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player){
        double relativeY = target.getLocation().y - pos.getY();

        if (relativeY < POT_START_Y){
            boolean isSpicy = state.getValue(SPICY_FIRE);
            return isSpicy ? new ItemStack(ModBlocks.SPICY_CAMPFIRE.get()) : new ItemStack(Items.CAMPFIRE);
        }

        return new ItemStack(ModBlocks.BOILING_POT.get());
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (level.isClientSide){
            return createTickerHelper(type, ModBlockEntities.SPICY_CAMPFIRE_POT_BE.get(), CampfirePotBlockEntity::particleTick);
        } else {
            return createTickerHelper(type, ModBlockEntities.SPICY_CAMPFIRE_POT_BE.get(), CampfirePotBlockEntity::serverTick);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean triggerEvent(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, int id, int param) {
        if (id == 1) {
            dowse(null, level, pos, state);
            return true;
        }
        return super.triggerEvent(state, level, pos, id, param);
    }
}