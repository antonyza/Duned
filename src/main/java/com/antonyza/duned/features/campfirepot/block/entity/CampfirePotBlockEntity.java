package com.antonyza.duned.features.campfirepot.block.entity;

import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.features.transmutation.block.entity.AbstractTransmutationProcessorBlockEntity;
import com.antonyza.duned.features.transmutation.TransmutationFluid;
import com.antonyza.duned.features.campfirepot.CampfireConversionHandler;
import com.antonyza.duned.features.campfirepot.CampfirePotRecipeHandler;
import com.antonyza.duned.features.heat.HeatUtils;
import com.antonyza.duned.features.spice.item.SpiceMelange;
import com.antonyza.duned.registry.ModBlockEntities;
import com.antonyza.duned.registry.ModParticles;
import com.antonyza.duned.features.general.GeneralUtils;
import com.antonyza.duned.features.campfirepot.block.CampfirePotBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

import java.util.List;


public class CampfirePotBlockEntity extends AbstractTransmutationProcessorBlockEntity {
    // for spicy fire
    private int burnTicks = 6000;

    // inventory
    public static final int EXTRA_SLOTS = 2;
    public static final int FUEL_INDEX = 0;
    public static final int CATALYST_INDEX = 1;


    public CampfirePotBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPICY_CAMPFIRE_POT_BE.get(), pos, state, EXTRA_SLOTS, 3, 300.0, 2.0, 1.0);
    }

    // --- MAIN TICK LOGIC ---

    public static void serverTick(Level level, BlockPos pos, BlockState state, CampfirePotBlockEntity be) {
        // Always handle fire (Lit/unlit, Spicy Fire, Temperature)
        be.handleFire(level, pos, state, be);

        // Safety check before processing anything
        if (be.getCurrentFluid() == TransmutationFluid.EMPTY && be.getFluidLevel() > 0) {
            be.setFluidLevel(0);
        } else if (be.getFluidLevel() == 0 && be.getCurrentFluid() != TransmutationFluid.EMPTY) {
            be.setCurrentFluid(TransmutationFluid.EMPTY);
        }

        // Process the boiling of Dirty Water
        be.handleBoilingProcess(level, pos, () -> level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.75F, 1.0F));

        // Process item entities inside the pot for fluid transmutations or catalyst additions
        be.handleItemEntitiesInsidePot(level, pos);

        // Process item transmutation recipes with Purified Water, Spice Resin or Spice Essence
        CampfirePotRecipeHandler.process(level, pos, be);
    }


    // --- INTERNAL HELPERS ---

    private void handleFire(Level level, BlockPos pos, BlockState state, CampfirePotBlockEntity be) {
        if (isLit()) {
            if (isSpicyFire()) { // Spicy campfire -> tick
                if (this.burnTicks > 0) { // STILL BURNING
                    this.burnTicks--;
                    if (this.burnTicks % 20 == 0) this.markUpdated();
                } else { // JUST GOT UNLIT -> TRY REIGNITE SPICY -> IF FAIL DOWSE
                    if (!tryReigniteSpicy(level, pos, state, be)) {
                        level.blockEvent(pos, state.getBlock(), 1, 0); // Trigger dowse event
                    }
                }
            } else if (this.burnTicks != SpicyCampfireBlockEntity.getMaxBurnTicks()) { // vanilla campfire -> keep burn ticks refreshed
                this.refreshBurnTime();
            }
        } else { // UNLIT -> CHECK AGAIN IF CAN REIGNITE
            tryReigniteSpicy(level, pos, state, be);
        }

        // Tick heat (temperature)
        be.tickHeat(be.getHeatOutput(), be::markUpdated); // reach as much heat as producing
    }


    // Handles item entities inside the campfire pot. Specifically:
    // Purified Water -> Spice Resin or Spice Essence (via spice melange)
    // Add catalyst items (if Spice Essence)
    private void handleItemEntitiesInsidePot(Level level, BlockPos pos) {
        AABB boundingBox = new AABB(
                pos.getX() + 0.2, pos.getY() + 0.5, pos.getZ() + 0.2,
                pos.getX() + 0.8, pos.getY() + 0.95, pos.getZ() + 0.8
        );
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, boundingBox);
        if (items.isEmpty()) return;

        TransmutationFluid currentFluid = getCurrentFluid();

        // --- PURIFIED WATER -> SPICE RESIN / ESSENCE VIA SPICE MELANGE ---
        if (currentFluid == TransmutationFluid.PURIFIED_WATER && isReadyForFluidTransmutation()) {
            for (ItemEntity itemEntity : items) {
                ItemStack stack = itemEntity.getItem();

                if (SpiceMelange.isOxidized(stack)) {
                    consumeItemEntity(itemEntity);
                    setCurrentFluid(TransmutationFluid.SPICE_RESIN);
                    level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 1.0F);
                    return;
                } else if (SpiceMelange.isFresh(stack)) {
                    consumeItemEntity(itemEntity);
                    setCurrentFluid(TransmutationFluid.SPICE_ESSENCE);
                    level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 0.5F);
                    return;
                }
            }
        }

        // --- SPICE ESSENCE -> CATALYST INSERTION & REPLACEMENT ---
        else if (currentFluid == TransmutationFluid.SPICE_ESSENCE) {
            for (ItemEntity itemEntity : items) {
                ItemStack stack = itemEntity.getItem();
                if (stack.isEmpty()) continue;

                // Normal insertion
                if (canAcceptCatalyst(stack)) {
                    if (tryInsertCatalyst(stack)) {
                        level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5F, 1.2F);
                        if (stack.isEmpty()) {
                            itemEntity.discard();
                        }
                        this.markUpdated();
                        return;
                    }
                }
                // Catalyst replacement
                else if (hasCatalystSlot()) {
                    ItemStack currentCat = getCatalystItem();
                    if (!currentCat.isEmpty() && !ItemStack.isSameItemSameTags(currentCat, stack)) {
                        // drop old
                        dropStack(currentCat);

                        // put new
                        setCatalystItem(stack.split(1));
                        resetAllTransmutations();

                        level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5F, 1.2F);
                        if (stack.isEmpty()) {
                            itemEntity.discard();
                        }
                        this.markUpdated();
                        return;
                    }
                }
            }
        }
    }

    private static void consumeItemEntity(ItemEntity itemEntity) {
        ItemStack stack = itemEntity.getItem();
        if (!stack.isEmpty()) {
            stack.shrink(1);
            if (stack.isEmpty()) itemEntity.discard();
        }
    }





    // --- VISUALS ---

    public static void particleTick(Level level, BlockPos pos, BlockState state, CampfirePotBlockEntity potBE) {
        RandomSource random = level.random;
        TransmutationFluid fluid = potBE.getCurrentFluid();

        // black smoke particles around campfire always if lit regardless of temperature or water
        if (potBE.isLit()) {
            if (random.nextFloat() < 0.1F) {
                double angle = random.nextDouble() * Math.PI * 2;
                double radius = 0.35 + (random.nextDouble() * 0.07);

                double x = pos.getX() + 0.5 + (Math.cos(angle) * radius);
                double y = pos.getY() + 0.35 + (random.nextDouble() * 0.1);
                double z = pos.getZ() + 0.5 + (Math.sin(angle) * radius);

                double motionX = Math.cos(angle) * 0.01;
                double motionY = 0.01 + (random.nextDouble() * 0.01);
                double motionZ = Math.sin(angle) * 0.01;

                level.addParticle(ParticleTypes.SMOKE, x, y, z, motionX, motionY, motionZ);
            }
        }

        // smoke above pot only when a transmutation is happening
        // aka boiling water or item transmutation
        if (potBE.isReadyForBoiling() || potBE.isTransmutingAny()) {
            boolean isSpiceEssence = fluid == TransmutationFluid.SPICE_ESSENCE;
            float chance = isSpiceEssence ? 0.15F : 0.05F;
            if (random.nextFloat() < chance) {
                double x = (double) pos.getX() + (double) 0.5F + (random.nextDouble() * 0.4 - 0.2);
                double y = (double) pos.getY() + (double) 0.875F;
                double z = (double) pos.getZ() + (double) 0.5F + (random.nextDouble() * 0.4 - 0.2);
                double motionY = random.nextBoolean() ? 0.015 : 0.005;

                ParticleOptions particle;
                if (fluid == TransmutationFluid.DIRTY_WATER || fluid == TransmutationFluid.PURIFIED_WATER) {
                    particle = ModParticles.STEAM.get();;
                } else if (fluid == TransmutationFluid.SPICE_RESIN) {
                    particle = ModParticles.SPICY_STEAM.get();
                } else {
                    particle = ParticleTypes.WITCH;
                }
                level.addParticle(particle, x, y, z, 0.0, motionY, 0.0);
            }
        }

        // bubble pop only when ready for item recipes or fluid transmutations
        if (potBE.isReadyForFluidTransmutation() || potBE.isReadyForItemRecipes()) {
            boolean isSpicyWater = fluid == TransmutationFluid.SPICE_RESIN || fluid == TransmutationFluid.SPICE_ESSENCE;
            float chance = isSpicyWater ? 0.1F : 0.2F;
            if (random.nextFloat() < chance) {
                double x = (double) pos.getX() + (double) 0.5F + (random.nextDouble() * 0.4 - 0.2);
                double y = (double) pos.getY() + 0.88 - (1 - (double) potBE.getFluidLevel() / 3.0) * 0.4; // dynamic y level based on water level
                double z = (double) pos.getZ() + (double) 0.5F + (random.nextDouble() * 0.4 - 0.2);

                ParticleOptions particle;
                if (fluid == TransmutationFluid.SPICE_ESSENCE) {
                    particle = new DustParticleOptions(new Vector3f(0.65F, 0.10F, 0.85F), 0.6F);
                } else if (fluid == TransmutationFluid.SPICE_RESIN) {
                    particle = ModParticles.SPICE_RESIN_BUBBLE_POP.get();
                } else {
                    particle = ParticleTypes.BUBBLE_POP;
                }
                level.addParticle(particle, x, y, z, 0.0, 0.0, 0.0);
            }
        }
    }






    // ---- BOILING ----

    @Override
    public double getBoilingSpeedup() {
        BlockState state = this.getBlockState();
        return (state.hasProperty(CampfirePotBlock.SPICY_FIRE) && state.getValue(CampfirePotBlock.SPICY_FIRE) &&
                state.hasProperty(CampfirePotBlock.LIT) && state.getValue(CampfirePotBlock.LIT))
                ? DunedConfig.SPICY_POT_SPEEDUP.get()
                : 1.0;
    }

    @Override
    public int getMaxBoilingTicks() {
        int maxTicks = (int) ((double) DunedConfig.POT_BOIL_TIME.get() * 20 / getBoilingSpeedup());
        return maxTicks == 0 ? 1 : maxTicks;
    }







    // ---- FIRE / TEMPERATURE ----

    // try reigniting if oxidized spice melange in slot (from hopper)
    public boolean tryReigniteSpicy(Level level, BlockPos pos, BlockState state, CampfirePotBlockEntity be) {
        ItemStack extraItem = be.getExtraItem(FUEL_INDEX);
        return CampfireConversionHandler.tryTogglePotSpicy(level, pos, null, extraItem, state);
    }

    public void dowse() {
        if (this.burnTicks != 0) {
            burnTicks = 0;
            if (this.level != null) this.markUpdated();
        }
    }

    public boolean isLit() {
        BlockState state = this.getBlockState();
        return state.hasProperty(CampfirePotBlock.LIT) && state.getValue(CampfirePotBlock.LIT);
    }

    public boolean isSpicyFire() {
        BlockState state = this.getBlockState();
        return state.hasProperty(CampfirePotBlock.SPICY_FIRE) && state.getValue(CampfirePotBlock.SPICY_FIRE);
    }

    public void refreshBurnTime(){
        if (this.burnTicks != SpicyCampfireBlockEntity.getMaxBurnTicks()) {
            this.burnTicks = SpicyCampfireBlockEntity.getMaxBurnTicks();
            this.markUpdated();
        }
    }

    public int getBurnTicks() {
        return this.burnTicks;
    }

    public void setBurnTicks(int burnTicks) {
        if (this.burnTicks != burnTicks) {
            this.burnTicks = GeneralUtils.clamp(0, burnTicks, SpicyCampfireBlockEntity.getMaxBurnTicks());
            this.markUpdated();
        }
    }

    @Override
    public double getHeatOutput() {
        // not lit -> ambient
        if (!isLit()) return HeatUtils.AMBIENT_TEMP;

        // lit -> depending on fire
        return isSpicyFire() ? (double)DunedConfig.MINIMUM_SPICE_LIQUIDS_TEMPERATURE.get() : (double)DunedConfig.MINIMUM_PURIFIED_WATER_TEMPERATURE.get();
    }







    // ---- TRANSMUTATION ----

    @Override
    public int getFluidCost(TransmutationFluid fluid) {
        return switch (fluid) {
            case PURIFIED_WATER -> 1;
            case SPICE_ESSENCE -> 3;
            case SPICE_RESIN -> 3;
            default -> 0;
        };
    }

    @Override
    public int getExpectedIngredientCount(TransmutationFluid fluid, int maxFluidLevel) {
        if (fluid == TransmutationFluid.SPICE_ESSENCE) {
            return 1; // catalyst is an extra
        }
        // EMPTY, DIRTY_WATER, PURIFIED_WATER, SPICE_RESIN
        return 3;
    }

    @Override
    public int getCatalystIndex() {
        return CATALYST_INDEX;
    }

    @Override
    public int getMaxCatalystStackSize() {
        return 1;
    }








    // -- CONTAINER --

    // fuel slot only
    @Override
    public int @NotNull [] getSlotsForFace(@NotNull Direction side) {
        int fuelSlot = extraIndexToSlot(FUEL_INDEX);
        return fuelSlot != -1 ? new int[]{fuelSlot} : new int[0];
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, @NotNull ItemStack stack, @javax.annotation.Nullable Direction direction) {
        // Only accept spice melange from the hopper when the campfire is UNLIT or NOT SPICY
        // Fuel slot only
        if (slot == extraIndexToSlot(FUEL_INDEX)) {
            return SpiceMelange.isOxidized(stack) && (!isLit() || !isSpicyFire());
        }
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, @NotNull ItemStack stack, @NotNull Direction direction) {
        return false; // cant pull out
    }







    // --- NBT ---

    @Override
    public void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("BurnTicks", this.burnTicks);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        this.burnTicks = tag.getInt("BurnTicks");
    }
}