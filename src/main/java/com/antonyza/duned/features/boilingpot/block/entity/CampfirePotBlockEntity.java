package com.antonyza.duned.features.boilingpot.block.entity;

import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.features.boilingpot.BoilingPotFluid;
import com.antonyza.duned.features.boilingpot.CampfireConversion;
import com.antonyza.duned.features.boilingpot.recipe.BoilingPotRecipeHandler;
import com.antonyza.duned.features.heat.AbstractHeatBlockEntity;
import com.antonyza.duned.features.heat.HeatUtils;
import com.antonyza.duned.features.spice.item.SpiceMelange;
import com.antonyza.duned.registry.ModBlockEntities;
import com.antonyza.duned.registry.ModParticles;
import com.antonyza.duned.features.general.GeneralUtils;
import com.antonyza.duned.features.boilingpot.block.CampfirePotBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;


public class CampfirePotBlockEntity extends AbstractHeatBlockEntity implements WorldlyContainer {
    // dirty water -> purified water
    private int boilingTicks = 0;
    private int burnTicks = 6000;

    // 1 slot for hoppers to reignite automatically with oxidized spice melange
    // 3 for recipes handled by player only
    public static final int FUEL_SLOT = 0;
    public static final int[] INGREDIENT_SLOTS = new int[]{1, 2, 3};
    private final NonNullList<ItemStack> items = NonNullList.withSize(4, ItemStack.EMPTY);

    public CampfirePotBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPICY_CAMPFIRE_POT_BE.get(), pos, state, 300.0);
    }

    // --- MAIN TICK LOGIC ---

    public static void serverTick(Level level, BlockPos pos, BlockState state, CampfirePotBlockEntity be) {
        // Always handle fire (Lit/unlit, Spicy Fire, Temperature)
        be.handleFire(level, pos, state, be);

        // Safety check before processing anything
        if (be.getCurrentFluid() == BoilingPotFluid.EMPTY && be.getWaterLevel() > 0) {
            be.setWaterLevel(0);
        } else if (be.getWaterLevel() == 0 && be.getCurrentFluid() != BoilingPotFluid.EMPTY) {
            be.setCurrentFluid(BoilingPotFluid.EMPTY);
        }

        // Process the boiling of Dirty Water
        be.handleBoilingProcess(level, pos, be);

        // Process fluid transmutations (Purified -> Spice Liquids) or item recipes with Purified Water, Spice Resin or Spice Essence
        BoilingPotRecipeHandler.process(level, pos, be);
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


    // handles the Dirty Water -> Purified Water boiling
    private void handleBoilingProcess(Level level, BlockPos pos, CampfirePotBlockEntity be) {
        // BOILING TICK LOGIC
        if (isReadyForBoiling()) { // can boil / is ready
            this.boilingTicks++;

            int maxTicks = this.getMaxBoilingTicks();
            if (this.boilingTicks >= maxTicks) { // boiled
                this.setCurrentFluid(BoilingPotFluid.PURIFIED_WATER);
                level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.75F, 1.0F);
                return;
            }

            // update client every second (setCurrentFluid updates on boil)
            if (level.getGameTime() % 20 == 0) {
                this.markUpdated();
            }
        } else { // cant boil -> COOLDOWN TICK LOGIC
            // cooldown if in the middle of dirty water -> purified water recipe
            if (be.boilingTicks > 0 && be.getCurrentFluid() == BoilingPotFluid.DIRTY_WATER) {
                be.boilingTicks = Math.max(0, be.boilingTicks - 2);
                if (level.getGameTime() % 10 == 0 || be.boilingTicks == 0) be.markUpdated();
            } else if (be.boilingTicks > 0) { // ensure boiling ticks are 0 for every other liquid
               resetBoiling();
            }
        }
    }





    // --- VISUALS ---

    public static void particleTick(Level level, BlockPos pos, BlockState state, CampfirePotBlockEntity potBE) {
        RandomSource random = level.random;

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

        // white smoke above pot only when actively boiling dirty water (aka can boil/is ready)
        if (potBE.isReadyForBoiling()) {
            if (random.nextFloat() < 0.05F) {
                double x = (double) pos.getX() + (double) 0.5F + (random.nextDouble() * 0.4 - 0.2);
                double y = (double) pos.getY() + (double) 0.875F;
                double z = (double) pos.getZ() + (double) 0.5F + (random.nextDouble() * 0.4 - 0.2);
                double motionY = random.nextBoolean() ? 0.015 : 0.005;
                level.addParticle(ModParticles.STEAM.get(), x, y, z, 0.0, motionY, 0.0);
            }
        }

        // bubble pop only when ready for item recipes or fluid transmutations
        if (potBE.isReadyForFluidTransmutation() || potBE.isReadyForItemRecipes()) {
            boolean isSpicyWater = potBE.getCurrentFluid() == BoilingPotFluid.SPICE_RESIN || potBE.getCurrentFluid() == BoilingPotFluid.SPICE_ESSENCE;
            float chance = isSpicyWater ? 0.1F : 0.2F;
            if (random.nextFloat() < chance) {
                double x = (double) pos.getX() + (double) 0.5F + (random.nextDouble() * 0.4 - 0.2);
                double y = (double) pos.getY() + 0.88 - (1 - (double) potBE.getWaterLevel() / 3.0) * 0.4; // dynamic y level based on water level
                double z = (double) pos.getZ() + (double) 0.5F + (random.nextDouble() * 0.4 - 0.2);

                ParticleOptions particle;
                if (potBE.getCurrentFluid() == BoilingPotFluid.SPICE_ESSENCE) {
                    particle = new DustParticleOptions(new Vector3f(0.65F, 0.10F, 0.85F), 0.6F);
                } else if (potBE.getCurrentFluid() == BoilingPotFluid.SPICE_RESIN) {
                    particle = ModParticles.SPICE_RESIN_BUBBLE_POP.get();
                } else {
                    particle = ParticleTypes.BUBBLE_POP;
                }
                level.addParticle(particle, x, y, z, 0.0, 0.0, 0.0);
            }
        }
    }





    // --- LIQUIDS MANAGEMENT ---

    public void setWaterLevel(int level) {
        int newLevel = GeneralUtils.clamp(0, level, 3);
        if (getWaterLevel() == newLevel) return;

        // if empty now
        BoilingPotFluid fluid = (newLevel == 0) ? BoilingPotFluid.EMPTY : getCurrentFluid();
        if (newLevel == 0) {
            this.boilingTicks = 0;
        }

        updateFluidState(newLevel, fluid);
    }

    public void addWaterLevel(int amount) {
        setWaterLevel(this.getWaterLevel() + amount);
    }

    public int getWaterLevel() {
        BlockState state = this.getBlockState();
        return state.hasProperty(CampfirePotBlock.LEVEL) ? state.getValue(CampfirePotBlock.LEVEL) : 0;
    }


    public BoilingPotFluid getCurrentFluid() {
        BlockState state = this.getBlockState();
        return state.hasProperty(CampfirePotBlock.FLUID) ? state.getValue(CampfirePotBlock.FLUID) : BoilingPotFluid.EMPTY;
    }

    public void setCurrentFluid(BoilingPotFluid fluid) {
        if (getCurrentFluid() == fluid) return;

        updateFluidState(getWaterLevel(), fluid);

        if (fluid != BoilingPotFluid.DIRTY_WATER) {
            resetBoiling(); // Not boiling anymore if its not dirty
        }
    }

    // update level and fluid block state
    private void updateFluidState(int newLevel, BoilingPotFluid newFluid) {
        BlockState state = this.getBlockState();
        if (this.level != null && !this.level.isClientSide) {
            this.level.setBlock(this.worldPosition, state
                    .setValue(CampfirePotBlock.LEVEL, newLevel)
                    .setValue(CampfirePotBlock.FLUID, newFluid), 3);
        }
        this.markUpdated();
    }





    // --- BOILING ---

    private void resetBoiling() {
        this.boilingTicks = 0;
        this.markUpdated();
    }

    public int getBoilingTicks() {
        return this.boilingTicks;
    }

    public boolean isReadyForBoiling() {
        return getCurrentFluid() == BoilingPotFluid.DIRTY_WATER && hasTemperature(DunedConfig.MINIMUM_PURIFIED_WATER_TEMPERATURE.get());
    }

    public double getBoilingSpeedup() {
        BlockState state = this.getBlockState();
        return (state.hasProperty(CampfirePotBlock.SPICY_FIRE) && state.getValue(CampfirePotBlock.SPICY_FIRE) &&
                state.hasProperty(CampfirePotBlock.LIT) && state.getValue(CampfirePotBlock.LIT))
                ? DunedConfig.SPICY_POT_SPEEDUP.get()
                : 1.0;
    }

    public int getMaxBoilingTicks() {
        int maxTicks = (int) ((double) DunedConfig.POT_BOIL_TIME.get() * 20 / getBoilingSpeedup());
        return maxTicks == 0 ? 1 : maxTicks;
    }

    public float getBoilingProgress() {
        if (getCurrentFluid() != BoilingPotFluid.DIRTY_WATER) return 1.0f;
        return GeneralUtils.clamp(0.0f, (float) boilingTicks / (float) getMaxBoilingTicks(), 1.0f);
    }


    // checking isReadyForBoiling as well to ensure tooltip shows progress immediately when its ready (instead of waiting 1 second for update)
    public boolean isBoiling() {
        return this.isReadyForBoiling() || this.boilingTicks > 0;
    }






    // --- RECIPES ---

    public boolean tryInsertIngredient(ItemStack stack) {
        for (int i : INGREDIENT_SLOTS) {
            if (this.getItem(i).isEmpty()) {
                this.setItem(i, stack.split(1));
                return true;
            }
        }
        return false;
    }

    public boolean tryExtractIngredient(Player player) {
        // start from the last ingredient added
        for (int i = INGREDIENT_SLOTS.length - 1; i >= 0; i--) {
            int slot = INGREDIENT_SLOTS[i];
            ItemStack stack = this.getItem(slot);
            if (!stack.isEmpty()) {
                player.getInventory().placeItemBackInInventory(stack);
                this.setItem(slot, ItemStack.EMPTY);
                return true;
            }
        }
        return false;
    }

    public SimpleContainer getIngredientsContainer() {
        return new SimpleContainer(items.get(1), items.get(2), items.get(3));
    }

    public boolean hasIngredients() {
        for (int slot : INGREDIENT_SLOTS) {
            if (!this.getItem(slot).isEmpty()) return true;
        }
        return false;
    }

    // purified water -> spice resin
    // purified water -> spice essence
    public boolean isReadyForFluidTransmutation() {
        return getCurrentFluid() == BoilingPotFluid.PURIFIED_WATER
                && hasTemperature(DunedConfig.MINIMUM_SPICE_LIQUIDS_TEMPERATURE.get());
    }

    // allowed liquids: purified water, spice resin and spice essence
    // absolute minimum temperature that is needed to process an item recipe
    // NOT for checking if a specific recipe meets temperature requirements
    public boolean isReadyForItemRecipes() {
        BoilingPotFluid fluid = getCurrentFluid();
        if (fluid == BoilingPotFluid.EMPTY || fluid == BoilingPotFluid.DIRTY_WATER) {
            return false;
        }

        double baseRequiredTemp = (fluid == BoilingPotFluid.PURIFIED_WATER)
                ? DunedConfig.MINIMUM_PURIFIED_WATER_TEMPERATURE.get()
                : DunedConfig.MINIMUM_SPICE_LIQUIDS_TEMPERATURE.get();
        return hasTemperature(baseRequiredTemp);
    }






    // --- BURN / TEMPERATURE ---

    public void markUpdated() {
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
        }
    }

    // try reigniting if oxidized spice melange in slot (from hopper)
    public boolean tryReigniteSpicy(Level level, BlockPos pos, BlockState state, CampfirePotBlockEntity be) {
        ItemStack slotItem = be.getItem(FUEL_SLOT);
        return CampfireConversion.tryTogglePotSpicy(level, pos, null, slotItem, state);
    }

    public void dowse() {
        burnTicks = 0;
        if (this.level != null) this.markUpdated();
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
        this.burnTicks = SpicyCampfireBlockEntity.getMaxBurnTicks();
        this.markUpdated();
    }

    public int getBurnTicks() {
        return this.burnTicks;
    }

    public void setBurnTicks(int burnTicks) {
        this.burnTicks = GeneralUtils.clamp(0, burnTicks, SpicyCampfireBlockEntity.getMaxBurnTicks());
        this.markUpdated();
    }

    public boolean hasTemperature(double requiredTemperature) {
        return getTemperature() >= requiredTemperature;
    }

    @Override
    public double getHeatOutput() {
        // not lit -> ambient
        if (!isLit()) return HeatUtils.AMBIENT_TEMP;

        // lit -> depending on fire
        return isSpicyFire() ? (double)DunedConfig.MINIMUM_SPICE_LIQUIDS_TEMPERATURE.get() : (double)DunedConfig.MINIMUM_PURIFIED_WATER_TEMPERATURE.get();
    }



    // -- CONTAINER --

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    public boolean isEmpty() {
        return items.get(0).isEmpty();
    }

    @Override
    public @NotNull ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public @NotNull ItemStack removeItem(int slot, int amount) {
        ItemStack itemstack = ContainerHelper.removeItem(items, slot, amount);
        if (!itemstack.isEmpty()) this.setChanged();
        return itemstack;
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, @NotNull ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
        }
        this.setChanged();
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() { items.clear(); }

    @Override
    public int @NotNull [] getSlotsForFace(@NotNull Direction side) {
        return new int[]{FUEL_SLOT};
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, @NotNull ItemStack stack, @javax.annotation.Nullable Direction direction) {
        // Only accept spice melange from the hopper when the campfire is UNLIT or NOT SPICY
        // Fuel slot only
        if (slot == FUEL_SLOT) {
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
        ContainerHelper.saveAllItems(tag, this.items);
        tag.putInt("boilingTicks", this.boilingTicks);
        tag.putInt("burnTicks", this.burnTicks);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        this.items.clear();
        ContainerHelper.loadAllItems(tag, this.items);
        this.boilingTicks = tag.getInt("boilingTicks");
        this.burnTicks = tag.getInt("burnTicks");
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        saveAdditional(tag);
        return tag;
    }
}