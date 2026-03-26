package com.antonyza.duned.menu;

import com.antonyza.duned.block.ModBlocks;
import com.antonyza.duned.block.entity.StillsuitUpgraderBlockEntity;
import com.antonyza.duned.item.custom.StillsuitAttachmentItem;
import com.antonyza.duned.item.custom.StillsuitUpgradeItem;
import com.antonyza.duned.stillsuit.StillsuitItem;
import com.antonyza.duned.util.GeneralUtils;
import com.antonyza.duned.util.StillsuitUtils;
import com.mojang.datafixers.util.Pair;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

public class StillsuitUpgraderMenu extends AbstractContainerMenu {
    private final StillsuitUpgraderBlockEntity blockEntity;
    private final ContainerLevelAccess access;
    private final ContainerData data;

    public final int ARMOR_START;
    public final int ARMOR_END;
    public final int PLAYER_INVENTORY_START;
    public final int PLAYER_INVENTORY_END;
    public final int HOTBAR_START;
    public final int HOTBAR_END;
    public final int UPGRADER_START;
    public final int UPGRADER_END;

    private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[]{
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET
    };
    private static final ResourceLocation[] EMPTY_ARMOR_SLOT_TEXTURES = new ResourceLocation[]{
            InventoryMenu.EMPTY_ARMOR_SLOT_HELMET,
            InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE,
            InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS,
            InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS,
    };

    public StillsuitUpgraderMenu(int containerId, Inventory inventory, FriendlyByteBuf buf) {
        this(containerId, inventory, Objects.requireNonNull(inventory.player.level().getBlockEntity(buf.readBlockPos())), new SimpleContainerData(1));
    }

    public StillsuitUpgraderMenu(int containerId, Inventory inventory, BlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.STILLSUIT_UPGRADER_MENU.get(), containerId);

        checkContainerSize(inventory, 36);
        this.blockEntity = (StillsuitUpgraderBlockEntity) blockEntity;
        assert blockEntity.getLevel() != null;
        this.access = ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos());
        this.data = data;
        this.addDataSlots(data);

        this.ARMOR_START = this.slots.size();
        addPlayerArmorSlots(inventory);
        this.ARMOR_END = this.slots.size();

        this.PLAYER_INVENTORY_START = this.slots.size();
        addPlayerInventory(inventory);
        this.PLAYER_INVENTORY_END = this.slots.size();

        this.HOTBAR_START = this.slots.size();
        addPlayerHotbar(inventory);
        this.HOTBAR_END = this.slots.size();

        this.UPGRADER_START = this.slots.size();
        addCustomSlots();
        this.UPGRADER_END = this.slots.size();
    }

    private void addCustomSlots() {
        this.addSlot(new StillsuitArmorSlot(this.blockEntity.getItemHandler(), 0, 107, 37));
        this.addSlot(new InsertionSlot(this.blockEntity.getItemHandler(), 1, 107, 75));

        // UPGRADES
        this.addSlot(new UpgradePreviewSlot(StillsuitUpgradeItem.Type.RETENTION_PERCENTAGE, this.blockEntity.getItemHandler(), 2, 53, 28));
        this.addSlot(new UpgradePreviewSlot(StillsuitUpgradeItem.Type.TIME_REDUCTION, this.blockEntity.getItemHandler(), 3, 71, 28));
        this.addSlot(new UpgradePreviewSlot(StillsuitUpgradeItem.Type.WATER_CAPACITY, this.blockEntity.getItemHandler(), 4, 53, 46));
        this.addSlot(new UpgradePreviewSlot(StillsuitUpgradeItem.Type.BONUS_QUENCH_PERCENTAGE, this.blockEntity.getItemHandler(), 5, 71, 46));

        // ATTACHMENTS
        this.addSlot(new AttachmentPreviewSlot(StillsuitAttachmentItem.Attachment.SlotPosition.TOP, this.blockEntity.getItemHandler(), 6, 152, 28)); // top
        this.addSlot(new AttachmentPreviewSlot(StillsuitAttachmentItem.Attachment.SlotPosition.BOTTOM, this.blockEntity.getItemHandler(), 7, 152, 46)); // bottom
    }
    private void addPlayerArmorSlots(Inventory inventory) {
        for (int row = 0; row < 4; row++) {
            EquipmentSlot armorSlot = ARMOR_SLOTS[row];
            ResourceLocation emptyTexture = EMPTY_ARMOR_SLOT_TEXTURES[row];

            this.addSlot(new Slot(inventory, 39 - row, 7, 22 + row * 18){
                @Override
                public boolean mayPlace(@NotNull ItemStack stack) {
                    return stack.canEquip(armorSlot, inventory.player);
                }

                @Override
                public int getMaxStackSize() {
                    return 1;
                }

                @Override
                public Pair<ResourceLocation, ResourceLocation> getNoItemIcon(){
                    return Pair.of(InventoryMenu.BLOCK_ATLAS, emptyTexture);
                }
            });
        }
    }
    private void addPlayerInventory(Inventory inventory) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inventory, col + row * 9 + 9, 35 + col * 18, 104 + row * 18));
            }
        }
    }
    private void addPlayerHotbar(Inventory inventory) {
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col, 35 + col * 18, 162));
        }
    }

    public ItemStack getUpgraderSlotStack(int index) {
        index = UPGRADER_START + index;

        if (index >= 0 && index < this.slots.size()) {
            return this.slots.get(index).getItem();
        }
        return ItemStack.EMPTY;
    }

    public boolean hasStillsuitInserted(){
        return StillsuitItem.of(getUpgraderSlotStack(0)).isStillsuit();
    }

    public StillsuitUpgraderBlockEntity getBlockEntity() {
        return this.blockEntity;
    }

    public ContainerData getData(){
        return this.data;
    }

    public float getUpgradeProgress(ItemStack upgradeOrAttachment){
        int maxUpgradeTicks = getBlockEntity().getTotalUpgradeTicks(upgradeOrAttachment);
        if (maxUpgradeTicks == 0) maxUpgradeTicks = 1;

        return GeneralUtils.clamp(0.0f, (float)data.get(0)/ (float)maxUpgradeTicks, 1.0f);
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return stillValid(this.access, player, ModBlocks.STILLSUIT_UPGRADER.get());
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int sourceIndex) {
        Slot sourceSlot = this.slots.get(sourceIndex);
        if (sourceSlot == null || !sourceSlot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copyOfSourceStack = sourceStack.copy();

        if (sourceIndex >= UPGRADER_START && sourceIndex < UPGRADER_END) { // If clicked inside upgrader slots

            if (!this.moveItemStackTo(sourceStack, PLAYER_INVENTORY_START, HOTBAR_END, false)) { // Move to player inventory/hotbar
                return ItemStack.EMPTY;
            }

        }else if (sourceIndex >= ARMOR_START && sourceIndex < ARMOR_END) { // If clicked from armor

            if (!this.moveItemStackTo(sourceStack, UPGRADER_START, UPGRADER_END, false)) { // Try to move to upgrader
                if (!this.moveItemStackTo(sourceStack, PLAYER_INVENTORY_START, HOTBAR_END, true)) { // Move to player inventory/hotbar if failed
                    return ItemStack.EMPTY;
                }
            }

        }else if (sourceIndex >= PLAYER_INVENTORY_START && sourceIndex < HOTBAR_END) { // If clicked from inventory/hotbar

            if (!this.moveItemStackTo(sourceStack, UPGRADER_START, UPGRADER_END, false)) { // Try to move to upgrader
                if (sourceIndex < PLAYER_INVENTORY_END){ // Move to hotbar if failed (from inventory)
                    if (!this.moveItemStackTo(sourceStack, HOTBAR_START, HOTBAR_END, false)) {
                        return ItemStack.EMPTY;
                    }
                }else{ // Move to inventory (from hotbar)
                    if (!this.moveItemStackTo(sourceStack, PLAYER_INVENTORY_START, PLAYER_INVENTORY_END, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            }
        }

        if (sourceStack.getCount() == 0){
            sourceSlot.set(ItemStack.EMPTY);
        }else{
            sourceSlot.setChanged();
        }

        if (sourceStack.getCount() == copyOfSourceStack.getCount()){
            return ItemStack.EMPTY;
        }
        sourceSlot.onTake(player, sourceStack);

        return copyOfSourceStack;
    }






    private class StillsuitArmorSlot extends SlotItemHandler {
        public StillsuitArmorSlot(IItemHandler itemHandler, int index, int xPosition, int yPosition) {
            super(itemHandler, index, xPosition, yPosition);
        }

        @Override
        public void onTake(@NotNull Player player, @NotNull ItemStack stack){
            super.onTake(player, stack);

            ItemStack upgradeStack = StillsuitUpgraderMenu.this.blockEntity.getItemHandler().extractItem(1, 64, false); // remove any upgrades left
            if (!upgradeStack.isEmpty()){
                if (!player.getInventory().add(upgradeStack)){
                    player.drop(upgradeStack, false);
                }
            }
        }
    }

    private class InsertionSlot extends SlotItemHandler {

        public InsertionSlot(IItemHandler itemHandler, int index, int xPosition, int yPosition) {
            super(itemHandler, index, xPosition, yPosition);
        }

        @Override
        public boolean isActive(){
            return hasStillsuitInserted();
        }

        @Override
        public boolean mayPlace(@NotNull ItemStack stack){
            if (!hasStillsuitInserted()){
                return false;
            }

            return super.mayPlace(stack);
        }
    }

    private class UpgradePreviewSlot extends SlotItemHandler {
        StillsuitUpgradeItem.Type type;

        public UpgradePreviewSlot(StillsuitUpgradeItem.Type type, IItemHandler itemHandler, int index, int xPosition, int yPosition) {
            super(itemHandler, index, xPosition, yPosition);
            this.type = type;
        }

        @Override
        public boolean isActive(){
            return hasStillsuitInserted();
        }

        @Override
        public boolean mayPlace(@NotNull ItemStack stack){
            return false;
        }

        @Override
        public boolean mayPickup(Player player){
            return true;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public int getMaxStackSize(@NotNull ItemStack stack) {
            return 1;
        }

        @Override
        public boolean hasItem(){
            return !getItem().isEmpty();
        }

        @Override
        public void set(@NotNull ItemStack stack){
            // empty
        }

        @Override
        public @NotNull ItemStack remove(int amount){
            return getItem();
        }

        @Override
        public @NotNull ItemStack getItem(){
            StillsuitItem stillsuit = StillsuitItem.of(StillsuitUpgraderMenu.this.getUpgraderSlotStack(0));
            return StillsuitUtils.createUpgradeStack(type, stillsuit.getUpgradeTier(type));
        }

        @Override
        public void onTake(@NotNull Player player, @NotNull ItemStack stack){
            StillsuitItem stillsuit = StillsuitItem.of(StillsuitUpgraderMenu.this.getUpgraderSlotStack(0));
            stillsuit.removeUpgrade(type);
            StillsuitUpgraderMenu.this.blockEntity.setChanged();
            player.playSound(SoundEvents.ITEM_FRAME_REMOVE_ITEM, 1.0f, 1.0f);
            super.onTake(player, stack);
        }

        @Override
        public Pair<ResourceLocation, ResourceLocation> getNoItemIcon(){
            return Pair.of(InventoryMenu.BLOCK_ATLAS, type.emptyTexture);
        }
    }

    private class AttachmentPreviewSlot extends SlotItemHandler {
        private final StillsuitAttachmentItem.Attachment.SlotPosition slotPos;
        public AttachmentPreviewSlot(StillsuitAttachmentItem.Attachment.SlotPosition slotPos, IItemHandler itemHandler, int index, int xPosition, int yPosition) {
            super(itemHandler, index, xPosition, yPosition);
            this.slotPos = slotPos;
        }

        @Override
        public boolean isActive(){
            return hasStillsuitInserted();
        }

        @Override
        public boolean mayPlace(@NotNull ItemStack stack){
            return false;
        }

        @Override
        public boolean mayPickup(Player player){
            return true;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public int getMaxStackSize(@NotNull ItemStack stack) {
            return 1;
        }

        @Override
        public boolean hasItem(){
            return !getItem().isEmpty();
        }

        @Override
        public void set(@NotNull ItemStack stack){
            // empty
        }

        @Override
        public @NotNull ItemStack remove(int amount){
            return getItem();
        }

        @Override
        public @NotNull ItemStack getItem(){
            StillsuitItem stillsuit = StillsuitItem.of(StillsuitUpgraderMenu.this.getUpgraderSlotStack(0));
            StillsuitAttachmentItem.Attachment attachment = getAttachmentForThisSlot();

            if (attachment != null && stillsuit.hasAttachment(attachment)) {
               return StillsuitUtils.createAttachmentStack(attachment);
            }
            return ItemStack.EMPTY;
        }
        @Nullable
        private StillsuitAttachmentItem.Attachment getAttachmentForThisSlot(){
            StillsuitItem stillsuit = StillsuitItem.of(StillsuitUpgraderMenu.this.getUpgraderSlotStack(0));

            for (StillsuitAttachmentItem.Attachment attachment : stillsuit.getAllAttachments()) {
                if (attachment.slotPos == this.slotPos){
                    return attachment;
                }
            }

            return null;
        }

        @Override
        public void onTake(@NotNull Player player, @NotNull ItemStack stack){
            StillsuitItem stillsuit = StillsuitItem.of(StillsuitUpgraderMenu.this.getUpgraderSlotStack(0));

            ItemStack viewStack = this.getItem();
            if (viewStack.getItem() instanceof StillsuitAttachmentItem attachmentItem){
                stillsuit.removeAttachment(attachmentItem.attachment);
                StillsuitUpgraderMenu.this.blockEntity.setChanged();
                player.playSound(SoundEvents.ITEM_FRAME_REMOVE_ITEM, 1.0f, 1.0f);
            }
            super.onTake(player, stack);
        }

        @Override
        public Pair<ResourceLocation, ResourceLocation> getNoItemIcon(){
            StillsuitAttachmentItem.Attachment attachment = getAttachmentForThisSlot();
            if (attachment != null && attachment.emptyTexture != null){
                return Pair.of(InventoryMenu.BLOCK_ATLAS, attachment.emptyTexture);
            }
            return null;
        }
    }
}
