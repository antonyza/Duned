package com.antonyza.duned.event.thirst;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.capabilities.ModCapabilities;
import com.antonyza.duned.capabilities.ThirstProvider;
import com.antonyza.duned.command.ThirstCommands;
import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.item.ModItems;
import com.antonyza.duned.network.ModMessages;
import com.antonyza.duned.network.StillsuitPacketHandler;
import com.antonyza.duned.network.ThirstPacketHandler;
import com.antonyza.duned.thirst.ThirstData;
import com.antonyza.duned.util.ThirstUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;

import java.util.concurrent.atomic.AtomicBoolean;

@Mod.EventBusSubscriber(modid = DunedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeEvents {

    @SubscribeEvent
    public static void attachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            if (!event.getObject().getCapability(ModCapabilities.PLAYER_THIRST).isPresent()) {
                event.addCapability(ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "thirst"), new ThirstProvider());
            }
        }
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        ThirstCommands.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.side == LogicalSide.SERVER && event.phase == TickEvent.Phase.END) {
            event.player.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(thirst -> {
                if (thirst instanceof ThirstData thirstData){
                    thirstData.tick(event.player);
                }
            });
        }
    }

    @SubscribeEvent
    public static void onPlayerJump(LivingEvent.LivingJumpEvent event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide()) {
            player.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(thirst -> {
                if (thirst instanceof ThirstData thirstData){
                    CompoundTag tag = player.getPersistentData();
                    int ticks = tag.getInt("graceTicks");
                    boolean hasDied = tag.getBoolean("hasDied");

                    int maxGraceTicks = hasDied ? DunedConfig.RESPAWN_GRACE_PERIOD_TICKS.get() : DunedConfig.SPAWN_GRACE_PERIOD_TICKS.get();
                    if (ticks < maxGraceTicks){
                        return;
                    }

                    if (player.isSprinting()){
                        thirstData.addExhaustionLevel(0.03f);
                    }else{
                        thirstData.addExhaustionLevel(0.005f);
                    }
                }
            });
        }
    }

    @SubscribeEvent
    public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player){
            player.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(thirst -> {
                ModMessages.sendToPlayer(new ThirstPacketHandler(thirst.getThirstLevel(), thirst.getSweatLevel(), thirst.getSweatEvaporationTicks(), thirst.getExhaustionLevel()), player);
                ModMessages.sendToPlayer(new StillsuitPacketHandler(thirst.getStillsuitProcess().getSweatProcessStatus().ordinal(), thirst.getStillsuitProcess().getSweatProcessTicks(), thirst.getStillsuitProcess().isDrinking(), thirst.getStillsuitProcess().getDrinkingTicks()), player);
            });
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event){
        event.getEntity().getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(thirst -> {
            if (thirst instanceof ThirstData thirstData){
                Player player = event.getEntity();
                if (player == null) return;
                thirstData.getStillsuitProcess().setScreenOpen(player, false); // Force close when player leaves. Variable may remain true even after closing game due to crash
            }
        });
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event){
        // Use drink animation for normally not drinkable items when food is full (if they should be drinkable)
        Player player = event.getEntity();
        ItemStack item = event.getItemStack();
        if (player.isSpectator() || item.getItem() == Items.POTION || player.getFoodData().needsFood() || !ThirstUtils.isDrinkable(item)) {
            return;
        }

        // Don't use item if thirst value is positive and thirst is full OR if thirst value is negative and thirst is empty (and not in creative mode)
        AtomicBoolean shouldDrink = new AtomicBoolean(true);
        player.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(thirst -> {
            if (thirst instanceof ThirstData thirstData) {

                int thirstValue = ThirstUtils.getPlayerThirstValue(player, item);
                if ((thirstValue > 0 && thirstData.isThirstFull()) || (thirstValue < 0 && thirstData.isThirstEmpty())) {
                    shouldDrink.set(false);
                }
            }
        });
        if (!shouldDrink.get() && !player.isCreative()) {
            return;
        }

        player.startUsingItem(event.getHand());
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.CONSUME);
    }


    @SubscribeEvent
    public static void onPlayerFinishUsingItem(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (player.isSpectator()) return;

            ItemStack item = event.getItem();
            if (ThirstUtils.isDrinkable(item)){
                int thirstValue = ThirstUtils.getPlayerThirstValue(player, item);

                player.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(thirst -> {
                    if (thirst instanceof ThirstData thirstData) {
                        thirstData.drink(player, thirstValue);

                        // Remove item manually if not a FoodItem or potion/bottle (in survival mode only)
                        if (item.getItem() != Items.POTION && item.getItem() != ModItems.BOILED_WATER_BOTTLE.get() && !item.isEdible() && !player.getAbilities().instabuild) {
                            item.shrink(1);
                            event.setResultStack(item);
                        }
                    }
                });
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.getEntity() instanceof ServerPlayer) {
            Player oldPlayer = event.getOriginal();
            Player newPlayer = event.getEntity();
            oldPlayer.reviveCaps();

            oldPlayer.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(oldThirst -> {
                newPlayer.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(newThirst -> {
                    if (oldThirst instanceof ThirstData oldData && newThirst instanceof ThirstData newData) {
                        CompoundTag oldTag = oldPlayer.getPersistentData();
                        CompoundTag newTag = newPlayer.getPersistentData();


                        // If dimension change then copy old to new player data
                        if (!event.isWasDeath()) {
                            newData.copyFrom(oldData);
                            if (oldTag.contains("graceTicks")) newTag.putInt("graceTicks", oldTag.getInt("graceTicks"));
                            if (oldTag.contains("hasDied")) newTag.putBoolean("hasDied", oldTag.getBoolean("hasDied"));
                        }else{ // If death flag it (respawnGraceTicks reset to 0)
                            newTag.putBoolean("hasDied", true);
                        }

                        // Send data on client side instantly
                        if (newPlayer instanceof ServerPlayer serverPlayer){
                            ModMessages.sendToPlayer(new ThirstPacketHandler(
                                    newData.getThirstLevel(),
                                    newData.getSweatLevel(),
                                    newData.getSweatEvaporationTicks(),
                                    newData.getExhaustionLevel()
                            ), serverPlayer);

                            ModMessages.sendToPlayer(new StillsuitPacketHandler(
                                    newData.getStillsuitProcess().getSweatProcessStatus().ordinal(),
                                    newData.getStillsuitProcess().getSweatProcessTicks(),
                                    newData.getStillsuitProcess().isDrinking(),
                                    newData.getStillsuitProcess().getDrinkingTicks()
                            ), serverPlayer);
                        }
                    }
                });
            });

            oldPlayer.invalidateCaps();
        }
    }
}
