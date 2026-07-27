package com.antonyza.duned.features.campfirepot.block;

import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.features.transmutation.TransmutationFluid;
import com.antonyza.duned.features.campfirepot.BoilingPotInteractionHandler;
import com.antonyza.duned.features.campfirepot.CampfireConversionHandler;
import com.antonyza.duned.features.transmutation.block.AbstractTransmutationProcessorBlock;
import com.antonyza.duned.registry.ModBlockEntities;
import com.antonyza.duned.registry.ModBlocks;
import com.antonyza.duned.features.campfirepot.block.entity.CampfirePotBlockEntity;
import com.antonyza.duned.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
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
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CampfirePotBlock extends AbstractTransmutationProcessorBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty SPICY_FIRE = BooleanProperty.create("spicy_fire");

    private static final VoxelShape INSIDE = Block.box(4, 8, 4, 12, 15, 12);
    private static final VoxelShape HOLLOW_POT = Shapes.join(Block.box(2, 7, 2, 14, 15, 14), INSIDE, BooleanOp.ONLY_FIRST);
    private static final VoxelShape CAMPFIRE_BASE = Block.box(0, 0, 0, 16, 7, 16);
    private static final VoxelShape SHAPE = Shapes.or(CAMPFIRE_BASE, HOLLOW_POT);
    private static final double POT_START_Y = 0.45;

    public CampfirePotBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(LIT, Boolean.FALSE)
                .setValue(FACING, Direction.NORTH)
                .setValue(SPICY_FIRE, Boolean.FALSE));
    }

    @Override
    @SuppressWarnings("deprecation")
    public @NotNull InteractionResult use(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hit){
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof CampfirePotBlockEntity potBE)) return InteractionResult.PASS;

        ItemStack heldItem = player.getItemInHand(hand);
        double hitY = hit.getLocation().y - pos.getY();

        // CAMPFIRE BASE INTERACTIONS (Pickup pot, toggle spicy fire, extinguish)
        if (hitY < POT_START_Y) {
            if (CampfireConversionHandler.tryTogglePotSpicy(level, pos, player, heldItem, state)) {
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            if (CampfireConversionHandler.tryTogglePotVanilla(level, pos, player, heldItem, state, hand)) {
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            if (heldItem.is(ItemTags.SHOVELS) && state.getValue(LIT)) {
                dowse(player, level, pos, state);
                if (!level.isClientSide && !player.isCreative()) {
                    heldItem.hurtAndBreak(1, player, (p) -> p.broadcastBreakEvent(hand));
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            return InteractionResult.PASS;
        }

        // POT PICKUP
        if (CampfireConversionHandler.tryPickupPot(level, pos, player, state, hand)) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // Bottle logic
        // ON POT
        if (hitY >= POT_START_Y) {
            InteractionResult result = BoilingPotInteractionHandler.handleWaterInteractions(level, pos, player, hand, potBE.getFluidLevel(), 3, potBE.getCurrentFluid(), (newLevel, newFluid) -> {
                potBE.setCurrentFluid(newFluid);
                potBE.setFluidLevel(newLevel);
            });
            if (result != InteractionResult.PASS) return result;
        }


        // INGREDIENT INTERACTIONS (Main Hand Only & RIGHT CLICK)
        // ON POT
        if (hitY >= POT_START_Y && hand == InteractionHand.MAIN_HAND) {
            // PLACING (Hand is not empty)
            if (!heldItem.isEmpty() && !isBlacklistedItem(heldItem)) {
                if (potBE.tryInsertIngredient(heldItem)) {
                    SoundEvent sound;
                    if (potBE.getCurrentFluid() == TransmutationFluid.EMPTY) {
                        sound = SoundEvents.END_PORTAL_FRAME_FILL;
                    } else if (potBE.getCurrentFluid() == TransmutationFluid.DIRTY_WATER || potBE.getCurrentFluid() == TransmutationFluid.PURIFIED_WATER) {
                        sound = SoundEvents.BUCKET_FILL_AXOLOTL;
                    } else { // spice resin/essence
                        sound = SoundEvents.INK_SAC_USE;

                    }
                    level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.8f, 1.3f);
                    return InteractionResult.sidedSuccess(level.isClientSide);
                }
            }
            // REMOVING AN ITEM (Hand is empty)
            else if (heldItem.isEmpty()) {
                if (potBE.tryExtractIngredient(player)) {
                    level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5f, 1.0f);
                    if (potBE.getCurrentFluid() != TransmutationFluid.EMPTY) {
                        level.playSound(null, pos, SoundEvents.POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON, SoundSource.BLOCKS, 0.4f, 1.6f);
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


    public static boolean isBlacklistedItem(ItemStack stack) {
        if (stack.isEmpty()) return false;

        List<? extends String> blacklistedItems = DunedConfig.CAMPFIRE_POT_BLACKLISTED_ITEMS.get();
        for (String itemStr : blacklistedItems) {
            if (itemStr.startsWith("#")) { // TAG
                String tagStr = itemStr.substring(1);
                ResourceLocation tagLoc = ResourceLocation.tryParse(tagStr);
                if (tagLoc != null) {
                    TagKey<Item> tagKey = TagKey.create(Registries.ITEM, tagLoc);
                    if (stack.is(tagKey)) return true;
                }
            } else { // EXACT ITEM
                ResourceLocation itemLoc = ResourceLocation.tryParse(itemStr);
                if (itemLoc != null) {
                    ResourceLocation stackLoc = ForgeRegistries.ITEMS.getKey(stack.getItem());
                    if (itemLoc.equals(stackLoc)) {
                        return true;
                    }
                }
            }
        }

        return false;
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
                .setValue(SPICY_FIRE, false);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT, FACING, SPICY_FIRE);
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
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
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