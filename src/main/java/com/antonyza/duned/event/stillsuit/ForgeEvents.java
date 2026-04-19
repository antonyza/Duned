package com.antonyza.duned.event.stillsuit;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.item.custom.StillsuitAttachmentItem;
import com.antonyza.duned.stillsuit.StillsuitPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = DunedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeEvents {

    // kinetic soles attachment
    // cache from config the latest value
    private static final UUID KINETIC_SOLES_SPEED_UUID = UUID.fromString("2308e877-b15a-4db8-a1e3-34f206a771f4");
    private static AttributeModifier cachedSolesModifier = null;
    private static AttributeModifier getSolesModifier() {
        double currentConfigValue = DunedConfig.STILLSUIT_KINETIC_SOLES_BOOST.get() - 1.0;

        // Only create a new object if it's null (startup) or if the config was changed mid-game
        if (cachedSolesModifier == null || cachedSolesModifier.getAmount() != currentConfigValue) {
            cachedSolesModifier = new AttributeModifier(KINETIC_SOLES_SPEED_UUID, "Kinetic Soles Speed Boost", currentConfigValue, AttributeModifier.Operation.MULTIPLY_BASE);
        }
        return cachedSolesModifier;
    }
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !event.player.level().isClientSide){
            Player player = event.player;
            StillsuitPlayer sPlayer = StillsuitPlayer.of(player);

            AttributeInstance speedAttribute = player.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speedAttribute == null) return;


            boolean hasKineticSoles = sPlayer.hasAttachment(StillsuitAttachmentItem.Attachment.KINETIC_SOLES);
            boolean hasModifierApplied = speedAttribute.getModifier(KINETIC_SOLES_SPEED_UUID) != null;
            if (hasKineticSoles) {
                if (player.onGround()){ // keeps speed boost when jumping on sand
                    boolean onSand = player.getBlockStateOn().is(BlockTags.SAND);
                    if (onSand){
                        if (!hasModifierApplied) {
                            speedAttribute.addTransientModifier(getSolesModifier());
                        }
                    }else{
                        if (hasModifierApplied){
                            speedAttribute.removeModifier(KINETIC_SOLES_SPEED_UUID);
                        }
                    }
                }
            } else {
                if (hasModifierApplied){
                    speedAttribute.removeModifier(KINETIC_SOLES_SPEED_UUID);
                }
            }
        }
    }




    // stillaid attachment
    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent event){
        if (event.getEntity() instanceof ServerPlayer serverPlayer){
            StillsuitPlayer sPlayer = StillsuitPlayer.of(serverPlayer);
            if (sPlayer.hasAttachment(StillsuitAttachmentItem.Attachment.STILLAID) && event.getAmount() > 0) { // has attachment & actually got damaged
                double chance = DunedConfig.STILLSUIT_STILLAID_CHANCE.get();
                int waterCost = DunedConfig.STILLSUIT_STILLAID_WATER.get();
                if (sPlayer.getTotalWaterStored() >= waterCost && serverPlayer.getRandom().nextDouble() < chance){
                    event.setCanceled(true);
                    sPlayer.removeStillsuitWater(waterCost);

                    serverPlayer.playNotifySound(SoundEvents.GUARDIAN_DEATH, SoundSource.PLAYERS, 2.0F, 1.0F);
                    ServerLevel serverLevel = (ServerLevel) serverPlayer.level();
                    serverLevel.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                            serverPlayer.getX(), serverPlayer.getY() + 1.0, serverPlayer.getZ(),
                            30, 0.5, 0.5, 0.5, 0.2
                    );
                }
            }
        }
    }
}
