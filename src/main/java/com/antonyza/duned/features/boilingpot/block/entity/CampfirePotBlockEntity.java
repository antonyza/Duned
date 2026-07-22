package com.antonyza.duned.features.boilingpot.block.entity;

import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.features.boilingpot.BoilingPotFluid;
import com.antonyza.duned.features.boilingpot.CampfireConversion;
import com.antonyza.duned.features.boilingpot.recipe.BoilingPotRecipe;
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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class CampfirePotBlockEntity extends AbstractHeatBlockEntity implements WorldlyContainer {
    private int waterLevel = 0;
    private BoilingPotFluid currentFluid = BoilingPotFluid.EMPTY;

    // dirty water -> purified water
    private int boilingTicks = 0;
    private int burnTicks = 6000;

    // 1 slot for hoppers to reignite automatically with oxidized spice melange
    private final NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);

    public CampfirePotBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPICY_CAMPFIRE_POT_BE.get(), pos, state, 300.0);
    }

    // --- MAIN TICK LOGIC ---

    public static void serverTick(Level level, BlockPos pos, BlockState state, CampfirePotBlockEntity be) {
        // Handle Fire (Lit/unlit, Spicy Fire, Temperature)
        be.handleFire(level, pos, state, be);

        // Safety Check
        if (!be.hasWater()) {
            if (be.boilingTicks > 0) be.resetBoiling();
            return;
        }

        // Process the boiling of Dirty Water if there is
        be.handleBoilingProcess(level, pos, be);

        // Process any drop-in recipes if the fluid is ready
        be.processRecipes(level, pos);
    }


    // --- INTERNAL HELPERS ---

    private void handleFire(Level level, BlockPos pos, BlockState state, CampfirePotBlockEntity be) {
        boolean isLit = state.hasProperty(CampfirePotBlock.LIT) && state.getValue(CampfirePotBlock.LIT);
        if (isLit) {
            if (state.getValue(CampfirePotBlock.SPICY_FIRE)) { // Spicy campfire -> tick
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
        if (canBoil()) {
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
        } else { // COOLDOWN TICK LOGIC
            // cooldown if in the middle of dirty water -> purified water recipe
            if (be.boilingTicks > 0 && be.currentFluid == BoilingPotFluid.DIRTY_WATER) {
                be.boilingTicks = Math.max(0, be.boilingTicks - 2);
                if (level.getGameTime() % 10 == 0 || be.boilingTicks == 0) be.markUpdated();
            }
        }
    }

    // scans for items to consume and performs fluid-based crafting
    private void processRecipes(Level level, BlockPos pos) {
        if (!isReadyForRecipes()) return;

        AABB boundingBox = new AABB(pos.getX() + 0.2, pos.getY() + 0.3, pos.getZ() + 0.2, pos.getX() + 0.8, pos.getY() + 0.9, pos.getZ() + 0.8);
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, boundingBox);

        for (ItemEntity itemEntity : items) {
            ItemStack stack = itemEntity.getItem();
            SimpleContainer container = new SimpleContainer(stack);

            Optional<BoilingPotRecipe> match = level.getRecipeManager().getRecipeFor(BoilingPotRecipe.Type.INSTANCE, container, level);
            if (match.isPresent()) {
                BoilingPotRecipe recipe = match.get();

                if (recipe.getRequiredFluid() == this.currentFluid) {
                    // Consume Input Item
                    stack.shrink(1);
                    if (stack.isEmpty()) itemEntity.discard();

                    // Case A: Fluid Transformation
                    if (recipe.hasFluidOutput()) {
                        this.setCurrentFluid(recipe.getFluidOutput());
                        level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 1.0F);
                    } else { // Case B: Item Output
                        ItemStack output = recipe.assemble(container, level.registryAccess());
                        ItemEntity resultEntity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, output);
                        resultEntity.setDeltaMovement(0, 0.2, 0);
                        level.addFreshEntity(resultEntity);

                        this.addWaterLevel(-1);
                        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 1.5F);
                    }

                    break; // Process one item per tick max
                }
            }
        }
    }


    // --- VISUALS ---

    public static void particleTick(Level level, BlockPos pos, BlockState state, CampfirePotBlockEntity potBE) {
        RandomSource random = level.random;

        boolean hasHeatAndWater = state.hasProperty(CampfirePotBlock.LIT) && state.getValue(CampfirePotBlock.LIT) && potBE.hasWater();

        if (hasHeatAndWater) {
            // steam
            if (random.nextFloat() < 0.05F) {
                double x = (double) pos.getX() + (double) 0.5F + (random.nextDouble() * 0.4 - 0.2);
                double y = (double) pos.getY() + (double) 0.875F;
                double z = (double) pos.getZ() + (double) 0.5F + (random.nextDouble() * 0.4 - 0.2);
                double motionY = random.nextBoolean() ? 0.015 : 0.005;
                level.addParticle(ModParticles.STEAM.get(), x, y, z, (double) 0.0F, motionY, (double) 0.0F);
            }

            // bubble pop
            if (potBE.currentFluid == BoilingPotFluid.PURIFIED_WATER || potBE.currentFluid == BoilingPotFluid.SPICY_WATER) {
                if (random.nextFloat() < 0.2F) {
                    double x = (double) pos.getX() + (double) 0.5F + (random.nextDouble() * 0.4 - 0.2);
                    double y = (double) pos.getY() + 0.88 - (1 - (double) potBE.getWaterLevel() / 3.0) * 0.4; // dynamic y level based on water level
                    double z = (double) pos.getZ() + (double) 0.5F + (random.nextDouble() * 0.4 - 0.2);
                    level.addParticle(ParticleTypes.BUBBLE_POP, x, y, z, (double) 0.0F, (double) 0.0F, (double) 0.0F);
                }
            }
        }
    }



    // --- DATA MANAGEMENT ---

    public void setWaterLevel(int level) {
        int newLevel = GeneralUtils.clamp(0, level, 3);
        if (this.waterLevel == newLevel) return;
        this.waterLevel = newLevel;

        if (this.waterLevel == 0) {
            this.boilingTicks = 0;
            this.currentFluid = BoilingPotFluid.EMPTY;
        }

        syncFluidState();
        this.markUpdated();
    }

    public void addWaterLevel(int amount) {
        setWaterLevel(this.waterLevel + amount);
    }

    public int getWaterLevel() {
        return this.waterLevel;
    }

    public boolean hasWater() {
        return waterLevel > 0;
    }

    public BoilingPotFluid getCurrentFluid() {
        return this.currentFluid;
    }

    public void setCurrentFluid(BoilingPotFluid fluid) {
        this.currentFluid = fluid;
        syncFluidState();

        if (fluid != BoilingPotFluid.DIRTY_WATER) {
            resetBoiling(); // Not boiling anymore if its not dirty
        }
    }

    private void syncFluidState() {
        BlockState state = this.getBlockState();
        if (this.level != null && !this.level.isClientSide) {
            this.level.setBlock(this.worldPosition, state
                    .setValue(CampfirePotBlock.LEVEL, this.waterLevel)
                    .setValue(CampfirePotBlock.FLUID, this.currentFluid), 3);
        }
    }


    // --- BOILING GETTERS ---

    private void resetBoiling() {
        this.boilingTicks = 0;
        this.markUpdated();
    }

    public int getBoilingTicks() {
        return this.boilingTicks;
    }

    public boolean canBoil() {
        return this.hasWater() && this.currentFluid == BoilingPotFluid.DIRTY_WATER && this.getTemperature() >= 100.0;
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
        if (!hasWater() || currentFluid != BoilingPotFluid.DIRTY_WATER) return 1.0f;
        return GeneralUtils.clamp(0.0f, (float) boilingTicks / (float) getMaxBoilingTicks(), 1.0f);
    }

    public boolean isReadyForRecipes() {
        return this.currentFluid == BoilingPotFluid.PURIFIED_WATER || this.currentFluid == BoilingPotFluid.SPICY_WATER;
    }

    public boolean isBoiling() {
        return this.canBoil() || this.boilingTicks > 0;
    }

    // --- BURN MANAGEMENT ---

    public void markUpdated() {
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
        }
    }

    // try reigniting if oxidized spice melange in slot (from hopper)
    public boolean tryReigniteSpicy(Level level, BlockPos pos, BlockState state, CampfirePotBlockEntity be) {
        ItemStack slotItem = be.getItem(0);
        return CampfireConversion.tryTogglePotSpicy(level, pos, null, slotItem, state);
    }

    public void dowse() {
        burnTicks = 0;
        if (this.level != null) this.markUpdated();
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

    @Override
    public double getHeatOutput() {
        BlockState state = getBlockState();
        boolean isLit = state.hasProperty(CampfirePotBlock.LIT) && state.getValue(CampfirePotBlock.LIT);
        if (!isLit) return HeatUtils.AMBIENT_TEMP;

        boolean isSpicy = state.hasProperty(CampfirePotBlock.SPICY_FIRE) && state.getValue(CampfirePotBlock.SPICY_FIRE);
        return isSpicy ? 300.0 : 100.0;
    }

    // -- CONTAINER --

    @Override
    public int getContainerSize() { return 1; }

    @Override
    public boolean isEmpty() { return items.get(0).isEmpty(); }

    @Override
    public @NotNull ItemStack getItem(int slot) { return items.get(slot); }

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
        return new int[]{0};
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, @NotNull ItemStack stack, @javax.annotation.Nullable Direction direction) {
        // Only accept spice melange from the hopper when the campfire is UNLIT or NOT SPICY
        BlockState state = this.getBlockState();
        boolean isLit = state.hasProperty(CampfirePotBlock.LIT) && state.getValue(CampfirePotBlock.LIT);
        boolean isSpicy = state.hasProperty(CampfirePotBlock.SPICY_FIRE) && state.getValue(CampfirePotBlock.SPICY_FIRE);

        return SpiceMelange.isOxidized(stack) && (!isLit || !isSpicy);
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

        tag.putInt("waterLevel", this.waterLevel);
        tag.putString("fluid", this.currentFluid.getSerializedName());
        tag.putInt("boilingTicks", this.boilingTicks);
        tag.putInt("burnTicks", this.burnTicks);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        this.items.clear();
        ContainerHelper.loadAllItems(tag, this.items);

        this.waterLevel = tag.getInt("waterLevel");
        if (tag.contains("fluid")) {
            this.currentFluid = BoilingPotFluid.valueOf(tag.getString("fluid").toUpperCase());
        }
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