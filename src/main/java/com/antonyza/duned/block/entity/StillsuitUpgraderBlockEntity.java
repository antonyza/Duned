package com.antonyza.duned.block.entity;

import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.item.custom.StillsuitUpgradeItem;
import com.antonyza.duned.menu.StillsuitUpgraderMenu;
import com.antonyza.duned.util.StillsuitUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class StillsuitUpgraderBlockEntity extends BlockEntity implements MenuProvider {

    private final ItemStackHandler itemHandler = new ItemStackHandler(8){
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null && !level.isClientSide) {
                level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
            }
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack){
            if (slot == 0){
                return StillsuitUtils.isStillsuit(stack);
            }else{
                return StillsuitUpgradeItem.isUpgradeItem(stack);
            }
        }

        @Override
        public int getSlotLimit(int slot){
            if (slot == 0){
                return 1;
            }else{
                return 1;
            }
        }
    };
    private int upgradeTicks = 0;
    protected final ContainerData data;

    public StillsuitUpgraderBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STILLSUIT_UPGRADER_BE.get(), pos, state);

        this.data = new ContainerData(){
            @Override
            public int get(int index){
                if (index == 0){
                    return StillsuitUpgraderBlockEntity.this.upgradeTicks;
                }
                return 0;
            }

            @Override
            public void set(int index, int value){
                if (index == 0){
                    StillsuitUpgraderBlockEntity.this.upgradeTicks = value;
                }
            }

            @Override
            public int getCount(){
                return 1;
            }
        };
    }


    public static void tick(Level level, BlockPos pos, BlockState state, StillsuitUpgraderBlockEntity be) {
        if (level.isClientSide) return;

        ItemStack stillsuit = be.getItemHandler().getStackInSlot(0);
        ItemStack upgrade = be.getItemHandler().getStackInSlot(1);
        if (StillsuitUtils.canUpgradeStillsuit(stillsuit, upgrade)) {
            be.upgradeTicks++;

            if (be.upgradeTicks >= DunedConfig.STILLSUIT_UPGRADER_TIME.get() * 20){
                be.upgradeTicks = 0;

                StillsuitUtils.setUpgrade(stillsuit, upgrade);
                upgrade.shrink(1);
                be.getItemHandler().setStackInSlot(1, upgrade);
            }
            be.setChanged();
        }else{
            if (be.upgradeTicks > 0){
                be.upgradeTicks = 0;
                be.setChanged();
            }
        }
    }

    public ItemStackHandler getItemHandler() {
        return this.itemHandler;
    }

    @Override
    public void saveAdditional(CompoundTag tag){
        tag.put("inventory", itemHandler.serializeNBT());
        super.saveAdditional(tag);
    }

    @Override
    public void load(@NotNull CompoundTag tag){
        super.load(tag);
        itemHandler.deserializeNBT(tag.getCompound("inventory"));
    }

    @Override
    public @NotNull CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket(){
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("block.duned.stillsuit_upgrader");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, @NotNull Inventory inventory, @NotNull Player player) {
        return new StillsuitUpgraderMenu(containerId, inventory, this, this.data);
    }
}
