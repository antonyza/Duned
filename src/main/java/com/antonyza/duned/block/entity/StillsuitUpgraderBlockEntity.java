package com.antonyza.duned.block.entity;

import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.item.custom.StillsuitAttachmentItem;
import com.antonyza.duned.item.custom.StillsuitUpgradeItem;
import com.antonyza.duned.menu.StillsuitUpgraderMenu;
import com.antonyza.duned.util.GeneralUtils;
import com.antonyza.duned.util.StillsuitUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.*;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.util.RenderUtils;

public class StillsuitUpgraderBlockEntity extends BlockEntity implements MenuProvider, GeoBlockEntity {

    private final ItemStackHandler itemHandler = new ItemStackHandler(8){
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null && !level.isClientSide) {
                level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3); // for rendering armor on block
            }

            if (slot == 0 || slot == 1){ // Reset upgrade ticks if armor/upgrade changed midway
                StillsuitUpgraderBlockEntity.this.resetUpgradeTicks();
            }
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack){
            if (slot == 0){
                return StillsuitUtils.isStillsuit(stack);
            }else if (slot == 1){
                return StillsuitUpgradeItem.isUpgradeItem(stack) || StillsuitAttachmentItem.isAttachmentItem(stack);
            }else{
                return false; // preview slots
            }
        }

        @Override
        public int getSlotLimit(int slot){
            if (slot == 0 || slot == 1){
                return 1;
            }else{
                return 0; // preview slots
            }
        }
    };
    private int upgradeTicks = 0;
    protected final ContainerData data;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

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
        ItemStack insertedItem = be.getItemHandler().getStackInSlot(1);
        if (StillsuitUtils.canUpgradeStillsuit(stillsuit, insertedItem)) { // FOR UPGRADES
            ItemStack upgrade = insertedItem;
            be.upgradeTicks++;

            if (be.upgradeTicks >= be.getTotalUpgradeTicks(upgrade)) {
                be.upgradeTicks = 0;

                // get old upgrade
                StillsuitUpgradeItem newUpgradeItem = (StillsuitUpgradeItem) upgrade.getItem();
                StillsuitUpgradeItem.Type type = newUpgradeItem.type;
                ItemStack oldUpgradeStack = StillsuitUtils.createUpgradeStack(type, StillsuitUtils.getUpgradeTier(stillsuit, type));

                // set new upgrade
                StillsuitUtils.setUpgrade(stillsuit, upgrade);
                upgrade.shrink(1);
                be.getItemHandler().setStackInSlot(1, upgrade);

                // move old upgrade to upgrade slot
                if (!oldUpgradeStack.isEmpty()) {
                    be.getItemHandler().setStackInSlot(1, oldUpgradeStack);
                }

                level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5F, 1.0F);
            }
            be.setChanged();
        }else if (StillsuitUtils.canAttachStillsuit(stillsuit, insertedItem)) { // FOR ATTACHMENTS
            ItemStack attachment = insertedItem;
            be.upgradeTicks++;

            if (be.upgradeTicks >= be.getTotalUpgradeTicks(attachment)) {
                be.upgradeTicks = 0;

                // put attachment
                StillsuitUtils.putAttachment(stillsuit, attachment);
                attachment.shrink(1);
                be.getItemHandler().setStackInSlot(1, attachment);

                level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5F, 1.0F);
            }
            be.setChanged();
        }else{
            be.resetUpgradeTicks();
        }
    }

    public ItemStackHandler getItemHandler() {
        return this.itemHandler;
    }

    public void resetUpgradeTicks(){
        if (upgradeTicks > 0){
            upgradeTicks = 0;
            setChanged();
        }
    }

    public int getTotalUpgradeTicks(ItemStack upgradeOrAttachment){
        if (StillsuitUpgradeItem.isUpgradeItem(upgradeOrAttachment)){
            return DunedConfig.STILLSUIT_UPGRADER_TIME.get() * 20;
        }else if (StillsuitAttachmentItem.isAttachmentItem(upgradeOrAttachment)){
            return 2 * DunedConfig.STILLSUIT_UPGRADER_TIME.get() * 20;
        }else{
            return 0;
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "upgrader_controller", 0, this::predicate));
    }

    private <T extends GeoAnimatable> PlayState predicate(AnimationState<T> tAnimationState){
        tAnimationState.getController().setAnimation(RawAnimation.begin().then("rods", Animation.LoopType.LOOP));
        return PlayState.CONTINUE;
    }


    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache(){
        return this.cache;
    }


    @Override
    public void saveAdditional(CompoundTag tag){
        tag.put("inventory", itemHandler.serializeNBT());
        tag.putInt("upgradeTicks", upgradeTicks);
        super.saveAdditional(tag);
    }

    @Override
    public void load(@NotNull CompoundTag tag){
        super.load(tag);
        itemHandler.deserializeNBT(tag.getCompound("inventory"));
        upgradeTicks = tag.getInt("upgradeTicks");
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
