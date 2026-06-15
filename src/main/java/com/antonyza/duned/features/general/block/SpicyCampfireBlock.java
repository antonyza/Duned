package com.antonyza.duned.features.general.block;

import com.antonyza.duned.registry.ModBlockEntities;
import com.antonyza.duned.registry.ModBlocks;
import com.antonyza.duned.registry.ModItems;
import com.antonyza.duned.features.general.block.entity.CampfirePotBlockEntity;
import com.antonyza.duned.features.general.block.entity.SpicyCampfireBlockEntity;
import com.antonyza.duned.features.spice.item.SpiceMelange;
import com.antonyza.duned.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class SpicyCampfireBlock extends CampfireBlock {

    private final boolean spawnParticles ;
    public SpicyCampfireBlock(boolean spawnParticles, int fireDamage, Properties properties) {
        super(spawnParticles, fireDamage, properties);
        this.spawnParticles = spawnParticles;
    }


    @Override
    public @NotNull InteractionResult use(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {

        ItemStack heldItem = player.getItemInHand(hand);

        // convert to campfire pot block with pot
        if (heldItem.getItem() == ModBlocks.BOILING_POT.get().asItem() && !player.isCrouching()){
            if (!level.isClientSide){
                // Get original burn ticks
                BlockEntity be = level.getBlockEntity(pos);
                int burnTicks = SpicyCampfireBlockEntity.getMaxBurnTicks();
                if (be instanceof SpicyCampfireBlockEntity spicyBE){
                    burnTicks = spicyBE.getBurnTicks();
                }

                BlockState potState = ModBlocks.CAMPFIRE_POT.get().defaultBlockState()
                        .setValue(CampfirePotBlock.FACING, state.getValue(BlockStateProperties.HORIZONTAL_FACING))
                        .setValue(CampfirePotBlock.LIT, state.getValue(BlockStateProperties.LIT))
                        .setValue(CampfirePotBlock.SPICY_FIRE, true);

                level.setBlock(pos, potState, 3);
                level.playSound(null, pos, SoundEvents.LANTERN_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);

                // Transfer nbt to block entity
                int waterLevel = 0;
                boolean boiled = false;
                if (heldItem.hasTag() && heldItem.getTag() != null){
                    CompoundTag tag = heldItem.getTag();
                    if (tag.contains("waterLevel")) waterLevel = tag.getInt("waterLevel");
                    if (tag.contains("boiled")) boiled = tag.getBoolean("boiled");
                }
                be = level.getBlockEntity(pos);
                if (be instanceof CampfirePotBlockEntity potBE){
                    potBE.setWaterLevel(waterLevel);
                    potBE.setBoiledStatus(potState, boiled);

                    // And burn ticks
                    potBE.setBurnTicks(burnTicks);
                }



                if (!player.isCreative()) {
                    heldItem.shrink(1);
                }

                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // reignite with spice
        if (heldItem.getItem() == ModItems.SPICE_MELANGE_FRESH.get() && !SpiceMelange.isOxidized(heldItem) && !state.getValue(LIT) && !state.getValue(WATERLOGGED)) {
            if (!level.isClientSide){
                level.setBlock(pos, state.setValue(LIT, true), 3);
                BlockEntity  be = level.getBlockEntity(pos);
                if (be instanceof SpicyCampfireBlockEntity spicyBE){
                    spicyBE.refreshBurnTime();
                }

                level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.75F, 1.0F);
                if (!player.isCreative()) {
                    heldItem.shrink(1);
                }

                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // convert to vanilla campfire with flint and steel
        if (heldItem.getItem() == Items.FLINT_AND_STEEL && !state.getValue(WATERLOGGED)) {
            if (!level.isClientSide) {
                BlockState vanillaState = Blocks.CAMPFIRE.defaultBlockState()
                        .setValue(CampfireBlock.LIT, true)
                        .setValue(CampfireBlock.WATERLOGGED, state.getValue(SpicyCampfireBlock.WATERLOGGED))
                        .setValue(CampfireBlock.FACING, state.getValue(SpicyCampfireBlock.FACING));
                level.setBlock(pos, vanillaState, 3);
                level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
                if (!player.isCreative()) {
                    heldItem.hurtAndBreak(1, player, player1 -> player1.broadcastBreakEvent(hand));
                }

                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }


        return super.use(state, level, pos, player, hand, hit);
    }


    @Override
    public @NotNull BlockEntity newBlockEntity(@NotNull BlockPos blockPos, @NotNull BlockState blockState) {
        return new SpicyCampfireBlockEntity(blockPos, blockState);
    }

    @Override
    public void animateTick(BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull RandomSource random) {
        if (state.getValue(LIT)) {
            if (random.nextInt(10) == 0) {
                level.playLocalSound((double)pos.getX() + 0.5D, (double)pos.getY() + 0.5D, (double)pos.getZ() + 0.5D, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.5F + random.nextFloat(), random.nextFloat() * 0.7F + 0.6F, false);
            }

            if (this.spawnParticles && random.nextInt(5) == 0) {
                for(int i = 0; i < random.nextInt(1) + 1; ++i) {
                    level.addParticle(ModParticles.SPICY_LAVA.get(), (double)pos.getX() + 0.5D, (double)pos.getY() + 0.5D, (double)pos.getZ() + 0.5D, (double)(random.nextFloat() / 2.0F), 5.0E-5D, (double)(random.nextFloat() / 2.0F));
                }
            }

        }
    }

    public static void makeParticles(Level level, BlockPos pos, boolean isSignalFire, boolean spawnExtraSmoke) {
        RandomSource randomsource = level.getRandom();
        SimpleParticleType simpleparticletype = isSignalFire ? ModParticles.SPICY_SMOKE_SIGNAL.get() : ModParticles.SPICY_SMOKE.get();
        level.addAlwaysVisibleParticle(simpleparticletype, true, (double)pos.getX() + 0.5D + randomsource.nextDouble() / 3.0D * (double)(randomsource.nextBoolean() ? 1 : -1), (double)pos.getY() + randomsource.nextDouble() + randomsource.nextDouble(), (double)pos.getZ() + 0.5D + randomsource.nextDouble() / 3.0D * (double)(randomsource.nextBoolean() ? 1 : -1), 0.0D, 0.07D, 0.0D);
        if (spawnExtraSmoke) {
            level.addParticle(ParticleTypes.SMOKE, (double)pos.getX() + 0.5D + randomsource.nextDouble() / 4.0D * (double)(randomsource.nextBoolean() ? 1 : -1), (double)pos.getY() + 0.4D, (double)pos.getZ() + 0.5D + randomsource.nextDouble() / 4.0D * (double)(randomsource.nextBoolean() ? 1 : -1), 0.0D, 0.005D, 0.0D);
        }

    }

    public static void dowse(@Nullable Entity entity, LevelAccessor level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) {
            for(int i = 0; i < 20; ++i) {
                makeParticles((Level)level, pos, state.getValue(SIGNAL_FIRE), true);
            }
        }

        BlockEntity blockentity = level.getBlockEntity(pos);
        if (blockentity instanceof SpicyCampfireBlockEntity) {
            ((SpicyCampfireBlockEntity)blockentity).dowse();
        }
    }

    @Override
    public boolean placeLiquid(@NotNull LevelAccessor level, @NotNull BlockPos pos, BlockState state, @NotNull FluidState fluidState) {
        if (!state.getValue(BlockStateProperties.WATERLOGGED) && fluidState.getType() == Fluids.WATER) {
            boolean flag = state.getValue(LIT);
            if (flag) {
                if (!level.isClientSide()) {
                    level.playSound((Player)null, pos, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 1.0F, 1.0F);
                }

                dowse((Entity)null, level, pos, state);
            }

            level.setBlock(pos, state.setValue(WATERLOGGED, Boolean.TRUE).setValue(LIT, Boolean.FALSE), 3);
            level.scheduleTick(pos, fluidState.getType(), fluidState.getType().getTickDelay(level));
            return true;
        } else {
            return false;
        }
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type){
        if (level.isClientSide) {
            return state.getValue(LIT) ? createTickerHelper(type, ModBlockEntities.SPICY_CAMPFIRE_BE.get(), SpicyCampfireBlockEntity::particleTick) : null;
        } else {
            return state.getValue(LIT) ? createTickerHelper(type, ModBlockEntities.SPICY_CAMPFIRE_BE.get(), SpicyCampfireBlockEntity::cookTick) : createTickerHelper(type, ModBlockEntities.SPICY_CAMPFIRE_BE.get(), SpicyCampfireBlockEntity::cooldownTick);
        }
    }

    @Override
    public boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        // ID 1 is "Burn Out" event
        if (id == 1) {
            dowse(null, level, pos, state);
            return true;
        }
        return super.triggerEvent(state, level, pos, id, param);
    }
}
