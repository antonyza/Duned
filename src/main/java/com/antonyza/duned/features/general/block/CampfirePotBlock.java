package com.antonyza.duned.features.general.block;

import com.antonyza.duned.registry.ModBlockEntities;
import com.antonyza.duned.registry.ModBlocks;
import com.antonyza.duned.registry.ModItems;
import com.antonyza.duned.features.general.block.entity.CampfirePotBlockEntity;
import com.antonyza.duned.features.general.block.entity.SpicyCampfireBlockEntity;
import com.antonyza.duned.features.spice.item.SpiceMelange;
import com.antonyza.duned.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class CampfirePotBlock extends BaseEntityBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty SPICY_FIRE = BooleanProperty.create("spicy_fire");

    // Syncing with blockentity. Do not update from here
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, BoilingPotBlock.capacity); // water level


    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0, 0, 0, 16, 7, 16),
            Block.box(2, 7, 2, 14, 15, 14)
    );

    public CampfirePotBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(LIT, Boolean.FALSE)
                .setValue(FACING, Direction.NORTH)
                .setValue(SPICY_FIRE, Boolean.FALSE)
                .setValue(LEVEL, 0));
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit){
        ItemStack heldItem = player.getItemInHand(hand);

        // pickup pot
        double relativeY = hit.getLocation().y - pos.getY();
        if (player.getMainHandItem().isEmpty() && hand == InteractionHand.MAIN_HAND && player.isCrouching() && relativeY >= 0.44){
            if (!level.isClientSide) {
                // Get original burn ticks
                BlockEntity be = level.getBlockEntity(pos);
                int burnTicks = SpicyCampfireBlockEntity.getMaxBurnTicks();
                if (be instanceof CampfirePotBlockEntity potBE){
                    burnTicks = potBE.getBurnTicks();
                }

                // Get boiled status
                int currentLevel = state.getValue(LEVEL);
                boolean boiled = (be instanceof CampfirePotBlockEntity potBE) && potBE.isBoiled(state);
                // Pot item
                ItemStack pot = BoilingPotBlock.getPotItemStack(currentLevel, boiled);

                player.setItemInHand(hand, pot);

                boolean isSpicy = state.getValue(SPICY_FIRE);
                Block campfireBlock = isSpicy ? ModBlocks.SPICY_CAMPFIRE.get() : Blocks.CAMPFIRE;
                BlockState newState = campfireBlock.defaultBlockState()
                        .setValue(LIT, state.getValue(LIT))
                        .setValue(FACING, state.getValue(FACING));

                level.setBlock(pos, newState, 3);
                // Update burn ticks for spicy campfire block
                be = level.getBlockEntity(pos);
                if (be instanceof SpicyCampfireBlockEntity spicyBE){
                    spicyBE.setBurnTicks(burnTicks);
                }


                level.playSound(null, pos, SoundEvents.LANTERN_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
        }



        // extinguish with shovel
        if (heldItem.is(ItemTags.SHOVELS) && state.getValue(LIT)) {
            dowse(player, level, pos, state);
            if (!level.isClientSide && !player.isCreative()){
                heldItem.hurtAndBreak(1, player, (p) -> p.broadcastBreakEvent(hand));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // turn to spicy fire
        if (heldItem.getItem() == ModItems.SPICE_MELANGE_FRESH.get() &&
                !SpiceMelange.isOxidized(heldItem) &&
                (!state.getValue(LIT) || !state.getValue(SPICY_FIRE))) {

            if (!level.isClientSide) {
                BlockState newState = state.setValue(SPICY_FIRE, true).setValue(LIT, true).setValue(FACING, state.getValue(FACING));
                level.setBlock(pos, newState, 3);
                BlockEntity  be = level.getBlockEntity(pos);
                if (be instanceof CampfirePotBlockEntity potBE){
                    potBE.refreshBurnTime();
                }

                level.playSound((Player) null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.0F, 1.0F);

                if (!player.isCreative()) {
                    heldItem.shrink(1);
                }


                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // turn to vanilla fire
        if (heldItem.getItem() == Items.FLINT_AND_STEEL &&
                (!state.getValue(LIT) || state.getValue(SPICY_FIRE))) {

            if (!level.isClientSide) {
                BlockState newState = state.setValue(SPICY_FIRE, false).setValue(LIT, true).setValue(FACING, state.getValue(FACING));
                level.setBlock(pos, newState, 3);
                level.playSound((Player) null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);

                // Keep boiled status
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof CampfirePotBlockEntity potBE ){
                    if (potBE.isBoiled(state)) potBE.setBoiledStatus(newState, true);
                    potBE.refreshBurnTime();
                }

                if (!player.isCreative()) {
                    heldItem.hurtAndBreak(1, player, player1 -> player1.broadcastBreakEvent(hand));
                }

                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
        }


        // POT LOGIC
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof CampfirePotBlockEntity potBE){

            // water interactions
            int currentLevel = potBE.getWaterLevel();
            boolean isBoiled = potBE.isBoiled(state);
            boolean shouldBeBoiled = heldItem.is(ModItems.BOILED_WATER_BOTTLE.get());
            InteractionResult result = BoilingPotBlock.handleWaterInteractions(level, pos, player, hand, currentLevel, BoilingPotBlock.capacity, isBoiled, (toAdd) -> {
                potBE.addWaterLevel(toAdd);

                if (toAdd > 0) {
                    potBE.setBoiledStatus(state, shouldBeBoiled);
                }
            });
            if (result != InteractionResult.PASS) return result;


            // cooking with boiled water -> REMOVE WATER
            boolean isBoiling = potBE.isBoiling(state); // has water and is lit
            if (isBoiling && isBoiled && !heldItem.isEmpty()){
                SimpleContainer container = new SimpleContainer(heldItem);
                Optional<SmokingRecipe> recipe = level.getRecipeManager().getRecipeFor(RecipeType.SMOKING, container, level);

                if (recipe.isPresent()){
                    if (!level.isClientSide){
                        ItemStack resultStack = recipe.get().assemble(container, level.registryAccess());

                        if (!resultStack.isEmpty()) {
                            player.setItemInHand(hand, ItemUtils.createFilledResult(heldItem, player, resultStack));

                            potBE.addWaterLevel(-1);

                            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
                            level.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
                        }
                    }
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
    public boolean hasAnalogOutputSignal(@NotNull BlockState state){
        return true;
    }

    @Override
    public int getAnalogOutputSignal(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof CampfirePotBlockEntity potBE){
            if (!potBE.isBoiling(state)) return 0;
            if (potBE.isBoiled(state)) return 15;

            float progress = potBE.getBoilingProgress(state);
            return (int)(progress * 15.0f);
        }
        return 0;
    }


    @Override
    public @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context){
        return SHAPE;
    }

    @Override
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
                .setValue(LEVEL, 0);
    }


    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT, FACING, SPICY_FIRE, LEVEL);
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player){
        double relativeY = target.getLocation().y - pos.getY();

        if (relativeY < 0.44){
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
        }else{
            return state.getValue(LIT) ? createTickerHelper(type, ModBlockEntities.SPICY_CAMPFIRE_POT_BE.get(), CampfirePotBlockEntity::boilTick) : createTickerHelper(type, ModBlockEntities.SPICY_CAMPFIRE_POT_BE.get(), CampfirePotBlockEntity::cooldownTick);
        }
    }

    @Override
    public boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        // ID 1 is custom "Burn Out" event
        if (id == 1) {
            dowse(null, level, pos, state);
            return true;
        }
        return super.triggerEvent(state, level, pos, id, param);
    }
}
