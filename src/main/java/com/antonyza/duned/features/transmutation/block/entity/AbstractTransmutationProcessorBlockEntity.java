package com.antonyza.duned.features.transmutation.block.entity;

import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.features.general.GeneralUtils;
import com.antonyza.duned.features.heat.AbstractHeatBlockEntity;
import com.antonyza.duned.features.transmutation.ModStrands;
import com.antonyza.duned.features.transmutation.TransmutationFluid;
import com.antonyza.duned.features.transmutation.block.AbstractTransmutationProcessorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractTransmutationProcessorBlockEntity extends AbstractHeatBlockEntity implements WorldlyContainer {
    // first the extra slots then the ingredient slots (extra may be 0)
    protected NonNullList<ItemStack> items;
    protected int extraSlotCount;
    protected int ingredientSlotCount;

    // --- FLUID MANAGEMENT ---
    protected int fluidLevel = 0;
    protected int maxFluidLevel;


    // --- TRANSMUTATION RECIPES ---
    protected int boilingTicks = 0; // Dirty Water -> Purified Water
    protected int[] transmutationTicks; // For item transmutation recipes
    protected int[] totalTransmutationTicks;
    protected boolean[] activeTransmutations;

    public AbstractTransmutationProcessorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int extraSlotCount, int maxFluidLevel, double maxTemp, double heatupRate, double coolDownRate) {
        super(type, pos, state, maxTemp, heatupRate, coolDownRate);

        this.maxFluidLevel = maxFluidLevel;
        this.extraSlotCount = extraSlotCount;
        this.ingredientSlotCount = getExpectedIngredientCount(getCurrentFluid(), this.maxFluidLevel);
        this.items = NonNullList.withSize(extraSlotCount + ingredientSlotCount, ItemStack.EMPTY);

        this.transmutationTicks = new int[ingredientSlotCount];
        this.totalTransmutationTicks = new int[ingredientSlotCount];
        this.activeTransmutations = new boolean[ingredientSlotCount];
    }


    // ---- ABSTRACT METHODS ----

    public abstract int getFluidCost(TransmutationFluid fluid); // Fluid cost (in fluid levels) for recipes per fluid. Positive numbers
    public abstract int getMaxBoilingTicks();
    public abstract int getExpectedIngredientCount(TransmutationFluid fluid, int maxFluidLevel); // Total ingredient slots allowed based on the given fluid and its max level (capacity)
    public abstract int getCatalystIndex();
    public abstract int getMaxCatalystStackSize();





    // ---- FLUID HELPERS ----

    public TransmutationFluid getCurrentFluid() {
        BlockState state = this.getBlockState();
        return state.hasProperty(AbstractTransmutationProcessorBlock.FLUID) ? state.getValue(AbstractTransmutationProcessorBlock.FLUID) : TransmutationFluid.EMPTY;
    }

    public void setCurrentFluid(TransmutationFluid fluid) {
        if (getCurrentFluid() == fluid) return;

        // change blockstate
        BlockState state = this.getBlockState();
        if (this.level != null && !this.level.isClientSide) {
            this.level.setBlock(this.worldPosition, state
                    .setValue(AbstractTransmutationProcessorBlock.FLUID, fluid), 3);
        }

        // reset boiling if its not dirty anymore
        if (fluid != TransmutationFluid.DIRTY_WATER) {
            this.boilingTicks = 0;
        }

        // reset all transmutations as well
        resetAllTransmutations();

        // update total ingredient slots
        resizeIngredientsInventory(getExpectedIngredientCount(fluid, getMaxFluidLevel()));

        // catalyst safeguard
        tickCatalystSafeguard();

        this.markUpdated();
    }

    public int getFluidLevel() {
        return this.fluidLevel;
    }

    public void setFluidLevel(int level) {
        int newLevel = GeneralUtils.clamp(0, level, getMaxFluidLevel());
        if (getFluidLevel() == newLevel) return;
        this.fluidLevel = newLevel;

        // if empty now ->sync empty fluid state (and all transmutations/boiling etc)
        if (this.fluidLevel == 0) {
            setCurrentFluid(TransmutationFluid.EMPTY);
        }

        this.markUpdated();
    }

    public void addFluidLevel(int amount) {
        setFluidLevel(this.fluidLevel + amount);
    }

    public int getMaxFluidLevel() {
        return this.maxFluidLevel;
    }

    public void setMaxFluidLevel(int newMax) {
        // update max capacity
        this.maxFluidLevel = Math.max(0, newMax);
        if (this.fluidLevel > newMax) { // ensure new fluid level in bounds
            setFluidLevel(newMax);
        }

        // update total ingredient slots
        resizeIngredientsInventory(getExpectedIngredientCount());
    }

    public int getCurrentFluidCost() {
        return getFluidCost(getCurrentFluid());
    }





    // ---- TEMPERATURE ----

    public boolean hasTemperature(double requiredTemperature) {
        return getTemperature() >= requiredTemperature;
    }





    // ---- BOILING HELPERS ----

    public int getBoilingTicks() {
        return this.boilingTicks;
    }

    public void setBoilingTicks(int ticks) {
        if (this.boilingTicks != ticks) {
            this.boilingTicks = ticks;
            this.markUpdated();
        }
    }

    public boolean isReadyForBoiling() {
        return getCurrentFluid() == TransmutationFluid.DIRTY_WATER && hasTemperature(DunedConfig.MINIMUM_PURIFIED_WATER_TEMPERATURE.get());
    }

    public double getBoilingSpeedup() {
        return 1.0;
    }

    public float getBoilingProgress() {
        if (getCurrentFluid() != TransmutationFluid.DIRTY_WATER) return 1.0f;
        return GeneralUtils.clamp(0.0f, (float) boilingTicks / (float) getMaxBoilingTicks(), 1.0f);
    }

    // checking isReadyForBoiling as well to ensure tooltip shows progress immediately when its ready (instead of waiting 1 second for update)
    public boolean isBoiling() {
        return this.isReadyForBoiling() || this.boilingTicks > 0;
    }

    // handles the Dirty Water -> Purified Water boiling
    public void handleBoilingProcess(Level level, BlockPos pos, Runnable extrasOnBoil) {
        // BOILING TICK LOGIC
        if (isReadyForBoiling()) { // can boil / is ready
            this.boilingTicks++;

            if (this.boilingTicks >= this.getMaxBoilingTicks()) { // boiled
                this.setCurrentFluid(TransmutationFluid.PURIFIED_WATER);
                if (extrasOnBoil != null) extrasOnBoil.run();
                //level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.75F, 1.0F);
                return;
            }

            // update client every second (setCurrentFluid updates on boil)
            if (level.getGameTime() % 20 == 0) {
                this.markUpdated();
            }
        } else { // cant boil -> COOLDOWN TICK LOGIC
            // cooldown if in the middle of dirty water -> purified water recipe
            if (this.boilingTicks > 0 && this.getCurrentFluid() == TransmutationFluid.DIRTY_WATER) {

                this.boilingTicks = Math.max(0, this.boilingTicks - 2);
                if (level.getGameTime() % 10 == 0 || this.boilingTicks == 0) this.markUpdated();

            } else if (this.boilingTicks > 0) { // ensure boiling ticks are 0 for every other liquid

                this.boilingTicks = 0;
                this.markUpdated();
            }
        }
    }


    // does the processor have the correct fluid, fluid level and temperature?
    // FOR ITEM TRANSMUTATION RECIPES
    public boolean matchesEnvironment(TransmutationFluid requiredFluid, int requiredMinTemp) {
        if (getCurrentFluid() != requiredFluid) {
            return false;
        }

        if (getFluidLevel() < getFluidCost(requiredFluid)) {
            return false;
        }

        // recipe's min temperature must comply with min fluid's temperature from config
        int configMinTemp = (requiredFluid == TransmutationFluid.PURIFIED_WATER) ? DunedConfig.MINIMUM_PURIFIED_WATER_TEMPERATURE.get() : DunedConfig.MINIMUM_SPICE_LIQUIDS_TEMPERATURE.get();
        int effectiveMinTemp = Math.max(requiredMinTemp, configMinTemp);

        return getIntTemperature() >= effectiveMinTemp;
    }




    // ---- SLOTS ----

    public boolean isValidSlot(int slot) {
        return slot >= 0 && slot < getTotalSlotCount();
    }

    public int getTotalSlotCount() {
        return getExtraSlotCount() + getIngredientSlotCount();
    }

    private void resizeInventory(int newExtraCount, int newIngredientCount) {
        int oldExtraCount = getExtraSlotCount();
        int oldIngredientCount = this.transmutationTicks.length;

        newExtraCount = Math.max(0, newExtraCount);
        newIngredientCount = Math.max(0, newIngredientCount);

        int oldTotal = oldExtraCount + oldIngredientCount;
        int newTotal = newExtraCount + newIngredientCount;

        // no change -> stop
        if (oldExtraCount == newExtraCount && oldIngredientCount == newIngredientCount && this.items.size() == newTotal) {
            return;
        }

        this.extraSlotCount = newExtraCount;
        this.ingredientSlotCount = newIngredientCount;
        NonNullList<ItemStack> newItems = NonNullList.withSize(newTotal, ItemStack.EMPTY);

        // change extra slots
        int extraToCopy = Math.min(oldExtraCount, newExtraCount);
        for (int i = 0; i < extraToCopy; i++) {
            newItems.set(i, this.getItem(i));
        }
        // if extra slots shrunk -> drop excess items
        if (newExtraCount < oldExtraCount && this.level != null && !this.level.isClientSide) {
            for (int i = newExtraCount; i < oldExtraCount; i++) {
                dropStack(this.getItem(i));
            }
        }


        // change ingredient slots
        int ingredientsToCopy = Math.min(oldIngredientCount, newIngredientCount);
        for (int i = 0; i < ingredientsToCopy; i++) {
            int oldSlot = oldExtraCount + i;
            int newSlot = newExtraCount + i;
            newItems.set(newSlot, this.getItem(oldSlot));
        }
        // if ingredient slots shrunk -> drop excess items
        if (newIngredientCount < oldIngredientCount && this.level != null && !this.level.isClientSide) {
            for (int i = newIngredientCount; i < oldIngredientCount; i++) {
                int oldSlot = oldExtraCount + i;
                dropStack(this.getItem(oldSlot));
            }
        }

        // Ενημέρωση της λίστας items
        items = newItems;

        // resize progress arrays to ingredients count
        this.transmutationTicks = java.util.Arrays.copyOf(this.transmutationTicks, newIngredientCount);

        int oldTicksLen = this.totalTransmutationTicks.length;
        this.totalTransmutationTicks = java.util.Arrays.copyOf(this.totalTransmutationTicks, newIngredientCount);
        for (int i = oldTicksLen; i < newIngredientCount; i++) {
            this.totalTransmutationTicks[i] = 100;
        }

        this.activeTransmutations = java.util.Arrays.copyOf(this.activeTransmutations, newIngredientCount);

        this.markUpdated();
    }


    // where to drop the stack incase of block removal/inventory full or recipe result
    public void dropStack(ItemStack stack) {
        if (!stack.isEmpty() && this.level != null) {
            Containers.dropItemStack(
                    this.level,
                    this.worldPosition.getX() + 0.5,
                    this.worldPosition.getY() + 1.0,
                    this.worldPosition.getZ() + 0.5,
                    stack
            );
        }
    }

    public void dropAllItems() {
        for (ItemStack item : items) {
            dropStack(item);
        }
    }






    // ---- EXTRA SLOTS ----

    public boolean isValidExtraIndex(int extraIndex) {
        return extraIndex >= 0 && extraIndex < getExtraSlotCount();
    }

    public boolean isExtraSlot(int slot) {
        return slot >= 0 && slot < getExtraSlotCount();
    }

    public int extraIndexToSlot(int extraIndex) {
        if (!isValidExtraIndex(extraIndex)) return -1;
        return extraIndex; // starting from 0
    }

    public int slotToExtraIndex(int slot) {
        if (!isExtraSlot(slot)) return -1;
        return slot;
    }

    public @NotNull ItemStack getExtraItem(int extraIndex) {
        int slot = extraIndexToSlot(extraIndex);
        if (slot == -1) return ItemStack.EMPTY;
        return getItem(slot);
    }

    public void setExtraItem(int extraIndex, @NotNull ItemStack stack) {
        int slot = extraIndexToSlot(extraIndex);
        if (slot == -1) return;
        setItem(slot, stack);
    }

    public int getExtraSlotCount() {
        return this.extraSlotCount;
    }

    private void resizeExtraInventory(int newExtraCount) {
        resizeInventory(newExtraCount, getIngredientSlotCount());
    }

    // ---- CATALYST (EXTRA SLOT) ----

    public boolean hasCatalystSlot() {
        return getCatalystIndex() >= 0;
    }

    public @NotNull ItemStack getCatalystItem() {
        int index = getCatalystIndex();
        if (index == -1) return ItemStack.EMPTY;
        return getExtraItem(index);
    }

    public void setCatalystItem(@NotNull ItemStack stack) {
        int index = getCatalystIndex();
        if (index != -1) {
            ItemStack currentCatalyst = getCatalystItem();
            if (!ItemStack.isSameItemSameTags(currentCatalyst, stack)) {
                resetAllTransmutations(); // reset if catalyst changed
            }
            setExtraItem(index, stack);
        }
    }

    public boolean canAcceptCatalyst(ItemStack stack) {
        if (!hasCatalystSlot() || getCurrentFluid() != TransmutationFluid.SPICE_ESSENCE || stack.isEmpty()) {
            return false;
        }

        // Validate that the item belongs to a valid Strand catalyst tag
        if (ModStrands.getByCatalyst(stack) == null) {
            return false;
        }

        ItemStack current = getCatalystItem();
        if (current.isEmpty()) return true;

        // same item + complies with max stack size
        return ItemStack.isSameItemSameTags(current, stack) && (current.getCount() + 1) <= getMaxCatalystStackSize();
    }

    public boolean tryInsertCatalyst(ItemStack heldStack) {
        if (!canAcceptCatalyst(heldStack)) return false;

        ItemStack current = getCatalystItem();
        if (current.isEmpty()) {
            setCatalystItem(heldStack.split(1));
        } else {
            current.grow(1);
            heldStack.shrink(1);
            setCatalystItem(current);
        }
        this.markUpdated();
        return true;
    }

    public boolean tryExtractCatalyst(Player player, boolean extractAll) {
        ItemStack current = getCatalystItem();
        if (!current.isEmpty()) {
            int amountToExtract = extractAll ? current.getCount() : 1;
            ItemStack extracted = current.split(amountToExtract);

            player.getInventory().placeItemBackInInventory(extracted);

            setCatalystItem(current.isEmpty() ? ItemStack.EMPTY : current);
            this.markUpdated();
            return true;
        }
        return false;
    }

    // Auto-ejects catalyst into the world if the fluid is no longer Spice Essence
    public void tickCatalystSafeguard() {
        if (hasCatalystSlot() && getCurrentFluid() != TransmutationFluid.SPICE_ESSENCE) {
            ItemStack catalyst = getCatalystItem();
            if (!catalyst.isEmpty()) {
                dropStack(catalyst);
                setCatalystItem(ItemStack.EMPTY);
            }
        }
    }







    // ---- INGREDIENT SLOTS ----

    public boolean isValidIngredientIndex(int ingredientIndex) {
        return ingredientIndex >= 0 && ingredientIndex < getIngredientSlotCount();
    }

    public boolean isIngredientSlot(int slot) {
        return slot >= getExtraSlotCount() && slot < getTotalSlotCount();
    }

    public int ingredientIndexToSlot(int ingredientIndex) {
        if (!isValidIngredientIndex(ingredientIndex)) return -1;
        return getExtraSlotCount() + ingredientIndex;
    }

    public int slotToIngredientIndex(int slot) {
        if (!isIngredientSlot(slot)) return -1;
        return slot - getExtraSlotCount();
    }

    public @NotNull ItemStack getIngredientItem(int ingredientIndex) {
        int slot = ingredientIndexToSlot(ingredientIndex);
        if (slot == -1) return ItemStack.EMPTY;
        return getItem(slot);
    }

    public void setIngredientItem(int ingredientIndex, @NotNull ItemStack stack) {
        int slot = ingredientIndexToSlot(ingredientIndex);
        if (slot == -1) return;
        setItem(slot, stack);
    }

    public int getIngredientSlotCount() {
        return this.ingredientSlotCount;
    }

    public int getExpectedIngredientCount() {
        return getExpectedIngredientCount(getCurrentFluid(), getMaxFluidLevel());
    }

    // extra slots first then ingredient slots
    // if extra = 1 then ingredients in [1, 2, 3...]
    // if extra = 2 then in [2, 3, 4...] etc
    public int[] getIngredientSlots() {
        int extra = getExtraSlotCount();
        int count = getIngredientSlotCount();
        int[] slots = new int[count];
        for (int i = 0; i < count; i++) {
            slots[i] = extra + i;
        }
        return slots;
    }

    public boolean canAcceptIngredient(ItemStack stack) {
        return !stack.isEmpty();
    }

    public boolean tryInsertIngredient(ItemStack stack) {
        if (!canAcceptIngredient(stack)) return false;

        for (int slot : getIngredientSlots()) {
            if (this.getItem(slot).isEmpty()) {
                this.setItem(slot, stack.split(1));
                return true;
            }
        }
        return false;
    }

    public boolean tryExtractIngredient(Player player) {
        // start from the last ingredient added
        int[] ingredientSlots = getIngredientSlots();
        for (int i = ingredientSlots.length - 1; i >= 0; i--) {
            int slot = ingredientSlots[i];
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
        int[] slots = getIngredientSlots();
        ItemStack[] itemStacks = new ItemStack[slots.length];
        for (int i = 0; i < slots.length; i++) {
            itemStacks[i] = getItem(slots[i]);
        }
        return new SimpleContainer(itemStacks);
    }

    public boolean hasIngredients() {
        for (int slot : getIngredientSlots()) {
            if (!this.getItem(slot).isEmpty()) return true;
        }
        return false;
    }

    private void resizeIngredientsInventory(int newIngredientCount) {
        resizeInventory(getExtraSlotCount(), newIngredientCount);
    }









    // ---- ITEM TRANSMUTATION RECIPES ----

    // purified water -> spice resin
    // purified water -> spice essence
    public boolean isReadyForFluidTransmutation() {
        return getCurrentFluid() == TransmutationFluid.PURIFIED_WATER
                && hasTemperature(DunedConfig.MINIMUM_SPICE_LIQUIDS_TEMPERATURE.get());
    }

    // allowed liquids: purified water, spice resin and spice essence
    // absolute minimum temperature that is needed to process an item recipe
    // NOT for checking if a specific recipe meets temperature requirements
    public boolean isReadyForItemRecipes() {
        TransmutationFluid fluid = getCurrentFluid();
        if (fluid == TransmutationFluid.EMPTY || fluid == TransmutationFluid.DIRTY_WATER) {
            return false;
        }

        double baseRequiredTemp = (fluid == TransmutationFluid.PURIFIED_WATER)
                ? DunedConfig.MINIMUM_PURIFIED_WATER_TEMPERATURE.get()
                : DunedConfig.MINIMUM_SPICE_LIQUIDS_TEMPERATURE.get();
        return hasTemperature(baseRequiredTemp);
    }


    // returns true only if the slot contains an item and is actively transmuting
    public boolean isTransmuting(int index) {
        if (!isValidIngredientIndex(index)) return false;
        return !getIngredientItem(index).isEmpty() && activeTransmutations[index];
    }
    public boolean isTransmutingAny() {
        for (int i = 0; i < getIngredientSlotCount(); i++) {
            if (isTransmuting(i)) return true;
        }
        return false;
    }

    public boolean isConverging(int index) {
        return isTransmuting(index) && getCatalystItem().isEmpty();
    }
    public boolean isConvergingAny() {
        for (int i = 0; i < getIngredientSlotCount(); i++) {
            if (isConverging(i)) return true;
        }
        return false;
    }


    public int getTransmutationTicks(int index) {
        if (!isValidIngredientIndex(index)) return 0;
        return transmutationTicks[index];
    }

    public int getTotalTransmutationTicks(int index) {
        if (!isValidIngredientIndex(index)) return 100;
        return totalTransmutationTicks[index];
    }

    public void setTotalTransmutationTicks(int index, int value) {
        if (isValidIngredientIndex(index) && totalTransmutationTicks[index] != value) {
            totalTransmutationTicks[index] = value;
            markUpdated();
        }
    }

    public void setAllTotalTransmutationTicks(int value) {
        for (int i = 0; i < getIngredientSlotCount(); i++) {
            setTotalTransmutationTicks(i, value);
        }
    }


    public double getTransmutationProgress(int index) {
        int ticks = getTransmutationTicks(index);
        int total = getTotalTransmutationTicks(index);
        if (total == 0) total = 1;

        double progress = (double)ticks / (double)total;
        return GeneralUtils.clamp(0.0, progress, 1.0);
    }


    // Advances ticks for a single ingredient slot that contains an item
    // Returns true if this slots item has reached its required total ticks
    public boolean advanceTransmutation(int index) {
        if (!isValidIngredientIndex(index) || getIngredientItem(index).isEmpty()) {
            return false;
        }

        // FROM IDLE/COOLDOWN -> ACTIVELY ADVANCING
        if (!this.activeTransmutations[index]) {
            this.activeTransmutations[index] = true;
            this.markUpdated();
        }

        if (transmutationTicks[index] < totalTransmutationTicks[index]) {
            transmutationTicks[index]++;
            this.setChanged();

            // Sync to client
            if ((this.level != null && this.level.getGameTime() % 20 == 0) || transmutationTicks[index] >= totalTransmutationTicks[index]) {
                this.markUpdated();
            }
        }
        return transmutationTicks[index] >= totalTransmutationTicks[index];
    }

    // Advances ticks across all non empty ingredient slots
    // Returns true ONLY if there is at least 1 item and ALL occupied slots have finished.
    public boolean advanceAllTransmutations() {
        boolean hasItems = false;
        boolean allFinished = true;

        for (int i = 0; i < getIngredientSlotCount(); i++) {
            if (getIngredientItem(i).isEmpty()) {
                continue; // Skip empty slots
            }

            hasItems = true;
            if (!advanceTransmutation(i)) {
                allFinished = false;
            }
        }

        return hasItems && allFinished;
    }

    // Cools down a slot. If the slot is empty -> reset it immediately
    public void cooldownTransmutation(int index) {
        if (!isValidIngredientIndex(index)) return;

        // If slot became empty, instantly reset instead of slow cooldown
        if (getIngredientItem(index).isEmpty()) {
            resetTransmutation(index);
            return;
        }

        // FROM ACTIVELY ADVANCING -> COOLDOWN
        if (this.activeTransmutations[index]) {
            this.activeTransmutations[index] = false;
            this.markUpdated();
        }

        if (transmutationTicks[index] > 0) {
            transmutationTicks[index] = Math.max(0, transmutationTicks[index] - 2);
            this.setChanged();

            // Sync to client
            if ((this.level != null && this.level.getGameTime() % 10 == 0) || transmutationTicks[index] == 0) {
                this.markUpdated();
            }
        }
    }

    public void cooldownAllTransmutations() {
        for (int i = 0; i < getIngredientSlotCount(); i++) {
            cooldownTransmutation(i);
        }
    }

    public void resetTransmutation(int index) {
        if (!isValidIngredientIndex(index)) return;

        if (this.transmutationTicks[index] != 0 || this.totalTransmutationTicks[index] != 100 || this.activeTransmutations[index]) {
            this.transmutationTicks[index] = 0;
            this.totalTransmutationTicks[index] = 100;
            this.activeTransmutations[index] = false;
            this.markUpdated();
        }
    }

    public void resetAllTransmutations() {
        for (int i = 0; i < getIngredientSlotCount(); i++) {
            resetTransmutation(i);
        }
    }






    // --- CONTAINER ---
    // by default not accepting anything

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public @NotNull ItemStack getItem(int slot) {
        return (slot >= 0 && slot < this.items.size()) ? this.items.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public @NotNull ItemStack removeItem(int slot, int amount) {
        if (slot < 0 || slot >= this.items.size()) return ItemStack.EMPTY;
        ItemStack result = ContainerHelper.removeItem(this.items, slot, amount);
        if (!result.isEmpty()) this.setChanged();
        return result;
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        if (slot < 0 || slot >= this.items.size()) return ItemStack.EMPTY;
        return ContainerHelper.takeItem(this.items, slot);
    }

    @Override
    public void setItem(int slot, @NotNull ItemStack stack) {
        if (slot < 0 || slot >= this.items.size()) return;
        this.items.set(slot, stack);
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
    public void clearContent() {
        this.items.clear();
        this.setChanged();
    }

    @Override
    public int @NotNull [] getSlotsForFace(@NotNull Direction side) {
        return new int[0];
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, @NotNull ItemStack stack, @Nullable Direction direction) {
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int index, @NotNull ItemStack stack, @NotNull Direction direction) {
        return false;
    }






    // --- NETWORK & NBT ---

    public void markUpdated() {
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
        }
    }

    @Override
    public void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, this.items);
        tag.putInt("FluidLevel", this.fluidLevel);
        tag.putInt("MaxFluidLevel", this.maxFluidLevel);
        tag.putInt("ExtraSlotCount", this.extraSlotCount);
        tag.putInt("BoilingTicks", this.boilingTicks);
        tag.putIntArray("TransmutationTicks", this.transmutationTicks);
        tag.putIntArray("TotalTransmutationTicks", this.totalTransmutationTicks);

        byte[] activeBytes = new byte[activeTransmutations.length];
        for (int i = 0; i < activeTransmutations.length; i++) {
            activeBytes[i] = (byte) (activeTransmutations[i] ? 1 : 0);
        }
        tag.putByteArray("ActiveTransmutations", activeBytes);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);

        // Read capacity and fluid level first
        if (tag.contains("MaxFluidLevel")) {
            this.maxFluidLevel = tag.getInt("MaxFluidLevel");
        }
        if (tag.contains("ExtraSlotCount")) {
            this.extraSlotCount = tag.getInt("ExtraSlotCount");
        }
        this.fluidLevel = tag.getInt("FluidLevel");
        this.boilingTicks = tag.getInt("BoilingTicks");

        // Calculate true ingredient count
        this.ingredientSlotCount = getExpectedIngredientCount(getCurrentFluid(), this.maxFluidLevel);
        int totalSlots = this.extraSlotCount + this.ingredientSlotCount;

        // Re-allocate items list
        if (this.items.size() != totalSlots) {
            this.items = NonNullList.withSize(totalSlots, ItemStack.EMPTY);
        } else {
            this.items.clear();
        }
        ContainerHelper.loadAllItems(tag, this.items);

        // Re-allocate progress arrays to match loaded ingredientSlotCount
        this.transmutationTicks = new int[this.ingredientSlotCount];
        this.totalTransmutationTicks = new int[this.ingredientSlotCount];
        java.util.Arrays.fill(this.totalTransmutationTicks, 100); // Default total ticks to 100
        this.activeTransmutations = new boolean[this.ingredientSlotCount];

        // Populate arrays
        if (tag.contains("TransmutationTicks")) {
            int[] ticks = tag.getIntArray("TransmutationTicks");
            System.arraycopy(ticks, 0, this.transmutationTicks, 0, Math.min(ticks.length, this.ingredientSlotCount));
        }
        if (tag.contains("TotalTransmutationTicks")) {
            int[] total = tag.getIntArray("TotalTransmutationTicks");
            System.arraycopy(total, 0, this.totalTransmutationTicks, 0, Math.min(total.length, this.ingredientSlotCount));
        }
        if (tag.contains("ActiveTransmutations")) {
            byte[] activeBytes = tag.getByteArray("ActiveTransmutations");
            for (int i = 0; i < Math.min(activeBytes.length, this.ingredientSlotCount); i++) {
                this.activeTransmutations[i] = activeBytes[i] == 1;
            }
        }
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
