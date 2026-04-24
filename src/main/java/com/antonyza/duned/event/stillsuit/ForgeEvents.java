package com.antonyza.duned.event.stillsuit;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.datagen.ModTags;
import com.antonyza.duned.item.custom.StillsuitAttachmentItem;
import com.antonyza.duned.stillsuit.StillsuitPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = DunedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeEvents {

    // kinetic soles and crampons attachment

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
    // check if the player's hitbox is against a crampon climbable block
    private static boolean isTouchingClimableWall(Player player){
        AABB box = player.getBoundingBox().inflate(0.05, 0.0, 0.05);

        int minX = Mth.floor(box.minX);
        int minY = Mth.floor(box.minY);
        int minZ = Mth.floor(box.minZ);
        int maxX = Mth.floor(box.maxX);
        int maxY = Mth.floor(box.maxY);
        int maxZ = Mth.floor(box.maxZ);

        for (BlockPos pos : BlockPos.betweenClosed(minX, minY, minZ, maxX, maxY, maxZ)){
            if (player.level().getBlockState(pos).is(ModTags.Blocks.CRAMPON_CLIMBABLE)){
                return true;
            }
        }
        return false;
    }
    private static void addClimbingEffects(Player player){
        // climbing sound
        float randomPitch = 0.8F + (player.getRandom().nextFloat() * 0.4F);
        player.playSound(SoundEvents.SAND_STEP, 0.4F, randomPitch);

        // falling sand particles
        if (player.level().isClientSide) {
            player.level().addParticle(
                    new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()),
                    player.getX() + (player.getRandom().nextDouble() - 0.5) * 0.5, // random X spread
                    player.getY() + player.getBbHeight() * 0.5,                    // middle of the players body
                    player.getZ() + (player.getRandom().nextDouble() - 0.5) * 0.5, // random Z spread
                    0.0D, -0.1D, 0.0D                                              // movement vector (falling slightly down)
            );
        }
    }
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END){
            Player player = event.player;
            StillsuitPlayer sPlayer = StillsuitPlayer.of(player);


            // kinetic soles attachment (server side)
            if (!player.level().isClientSide) {
                AttributeInstance speedAttribute = player.getAttribute(Attributes.MOVEMENT_SPEED);
                if (speedAttribute == null) return;


                boolean hasKineticSoles = sPlayer.hasAttachment(StillsuitAttachmentItem.Attachment.KINETIC_SOLES);
                boolean hasModifierApplied = speedAttribute.getModifier(KINETIC_SOLES_SPEED_UUID) != null;
                if (hasKineticSoles) {
                    if (player.onGround()) { // keeps speed boost when jumping on sand
                        boolean onSand = player.getBlockStateOn().is(ModTags.Blocks.ALL_SAND_BLOCKS);
                        if (onSand) {
                            if (!hasModifierApplied) {
                                speedAttribute.addTransientModifier(getSolesModifier());
                            }
                        } else {
                            if (hasModifierApplied) {
                                speedAttribute.removeModifier(KINETIC_SOLES_SPEED_UUID);
                            }
                        }
                    }
                } else {
                    if (hasModifierApplied) {
                        speedAttribute.removeModifier(KINETIC_SOLES_SPEED_UUID);
                    }
                }
            }


            // crampons (both sides)
            boolean hasCrampons = sPlayer.hasAttachment(StillsuitAttachmentItem.Attachment.CRAMPONS);
            if (hasCrampons) {
                double climbingSpeed = DunedConfig.STILLSUIT_CRAMPONS_CLIMBING_SPEED.get();
                if (climbingSpeed != 0.0 && player.horizontalCollision && isTouchingClimableWall(player)){
                    player.resetFallDistance();

                    Vec3 delta = player.getDeltaMovement();
                    double yMotion;
                    if (player.isShiftKeyDown()){ // stationary
                        yMotion = 0.0;
                    }else{ // climbing
                        yMotion = climbingSpeed;

                        int effectInterval = Math.max(1, (int) (1.0/climbingSpeed));
                        if (player.tickCount % effectInterval == 0){
                            addClimbingEffects(player);
                        }
                    }

                    player.setDeltaMovement(delta.x, yMotion, delta.z);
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
