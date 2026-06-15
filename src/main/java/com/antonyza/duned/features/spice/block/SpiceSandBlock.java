package com.antonyza.duned.features.spice.block;

import com.antonyza.duned.config.DunedClientConfig;
import com.antonyza.duned.registry.ModBlocks;
import com.antonyza.duned.registry.ModParticles;
import com.google.common.base.Suppliers;
import com.google.common.collect.BiMap;
import com.google.common.collect.ImmutableBiMap;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.function.Supplier;

public class SpiceSandBlock extends FallingBlock {

    private final boolean isOxidized;
    private final boolean isWaxed;

    private static final Supplier<BiMap<Block, Block>> WAXABLES = Suppliers.memoize(() ->
            ImmutableBiMap.<Block, Block>builder()
                    .put(ModBlocks.SPICE_SAND_FRESH.get(), ModBlocks.WAXED_SPICE_SAND_FRESH.get())
                    .put(ModBlocks.SPICE_SAND_OXIDIZED.get(), ModBlocks.WAXED_SPICE_SAND_OXIDIZED.get())
                    .build()
    );

    private static final float freshParticlesChance = 0.10f;
    private static final float oxidizedParticlesChance = 0.05f;

    public SpiceSandBlock(boolean isOxidized, boolean isWaxed, Properties properties) {
        super(properties);
        this.isOxidized = isOxidized;
        this.isWaxed = isWaxed;
    }

    public boolean isOxidized() {
        return isOxidized;
    }

    public boolean isFresh() {
        return !isOxidized;
    }

    public boolean isWaxed() {
        return isWaxed;
    }


    @Override
    public @NotNull InteractionResult use(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);

        // honeycomb -> wax spice sand if unwaxed
        if (stack.is(Items.HONEYCOMB)){
            // gets waxed block only if it isnt waxed already
            return Optional.ofNullable(WAXABLES.get().get(state.getBlock())).map((waxedBlock) -> {

                level.setBlock(pos, waxedBlock.defaultBlockState(), 3);
                level.levelEvent(player, LevelEvent.PARTICLES_AND_SOUND_WAX_ON, pos, 0);
                level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, waxedBlock.defaultBlockState()));

                if (!player.isCreative()) {
                    stack.shrink(1);
                }

                if (player instanceof ServerPlayer serverPlayer) {
                    CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
                }

                return InteractionResult.sidedSuccess(level.isClientSide);

            }).orElse(InteractionResult.PASS); // PASS if already waxed
        }

        // axe -> unwax spice sand if waxed
        if (stack.is(ItemTags.AXES)){
            // gets unwaxed block only if it isnt unwaxed already
            return Optional.ofNullable(WAXABLES.get().inverse().get(state.getBlock())).map((unwaxedBlock) -> {

                level.setBlock(pos, unwaxedBlock.defaultBlockState(), 3);
                level.levelEvent(player, LevelEvent.PARTICLES_WAX_OFF, pos, 0);
                level.playSound(player, pos, SoundEvents.MUD_BRICKS_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, unwaxedBlock.defaultBlockState()));

                stack.hurtAndBreak(1, player, (p) -> p.broadcastBreakEvent(hand));

                if (player instanceof ServerPlayer serverPlayer) {
                    CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
                }

                return InteractionResult.sidedSuccess(level.isClientSide);

            }).orElse(InteractionResult.PASS); // PASS if already unwaxed
        }

        return super.use(state, level, pos, player, hand, hit);
    }

    @Override
    public void animateTick(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull RandomSource random) {
        super.animateTick(state, level, pos, random);

        boolean showParticles = isWaxed() ? DunedClientConfig.SHOW_SPICE_SAND_PARTICLES_WAXED.get() : DunedClientConfig.SHOW_SPICE_SAND_PARTICLES.get();
        if (!showParticles) return;

        if (!level.getBlockState(pos.above()).isAir()) return; // if the block directly above is solid, dont spawn particles

        float chance = random.nextFloat();
        if (isFresh() && chance < freshParticlesChance) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + 1.01D;
            double z = pos.getZ() + random.nextDouble();

            level.addParticle(ModParticles.FRESH_SPICE.get(), x, y, z, 0.0D, 0.005D, 0.0D);
        } else if (isOxidized() && chance < oxidizedParticlesChance) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + 1.01D;
            double z = pos.getZ() + random.nextDouble();

            level.addParticle(ModParticles.OXIDIZED_SPICE.get(), x, y, z, 0.0D, 0.005D, 0.0D);
        }
    }


    @Override
    public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
        return super.getLightEmission(state, level, pos);
    }

    @Override
    public boolean isRandomlyTicking(@NotNull BlockState state) {
        return isFresh() && !isWaxed();
    }

    // oxidize unwaxed fresh spice sand slowly when exposed to air
    @Override
    @SuppressWarnings("deprecation")
    public void randomTick(@NotNull BlockState state, @NotNull ServerLevel level, @NotNull BlockPos pos, @NotNull RandomSource random) {
        super.randomTick(state, level, pos, random);

        if (isExposedToAir(level, pos)) {
            if (random.nextInt(20) == 0) {
                level.setBlock(pos, ModBlocks.SPICE_SAND_OXIDIZED.get().defaultBlockState(), 3);
            }
        }
    }

    private boolean isExposedToAir(ServerLevel level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (level.getBlockState(pos.relative(direction)).isAir()) {
                return true;
            }
        }
        return false;
    }
}
