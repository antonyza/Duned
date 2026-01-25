package com.antonyza.duned.thirst;

import com.antonyza.duned.config.DunedClientConfig;
import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.effect.ModEffects;
import com.antonyza.duned.network.ModMessages;
import com.antonyza.duned.network.ThirstPacketHandler;
import com.antonyza.duned.util.StillsuitUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;

import static java.lang.Math.*;

public class ThirstData implements IThirst {
    private int thirstLevel = 20;
    private int lastThirstLevel = -1;

    private int sweatLevel = 0;
    private int lastSweatLevel = -1;
    private int sweatTickTimer = 0;
    private int sweatProcessTimer = 0;

    private float exhaustionLevel;
    private float lastExhaustionLevel = -1;

    private int fireTickTimer = 0;
    private int fireTime = 1;
    private boolean setOnFireInfinitely = false;

    public ThirstData() {
    }

    private void syncThirstData(Player player){
        sweatLevel = min(sweatLevel, 20 - thirstLevel); // Ensure sweat + thirst <= 20 when syncing with client
        if (player instanceof ServerPlayer serverplayer) {
            if (this.dataChanged()) {
                ModMessages.sendToPlayer(new ThirstPacketHandler(thirstLevel, sweatLevel, exhaustionLevel), serverplayer);
                this.updateLastData();
            }
        }
    }

    public void drink(int thirstValue, ServerPlayer player) {
        addThirstLevel(thirstValue);
        syncThirstData(player);
    }

    public void tick(Player player) {
        // When to not tick thirst
        Difficulty difficulty = player.level().getDifficulty();
        if ((player.isCreative() || player.isSpectator() || difficulty == Difficulty.PEACEFUL)) {
            exhaustionLevel = 0.0F;
            sweatTickTimer = 0;
            fireTickTimer = 0;
            fireTime = 1;
            setOnFireInfinitely = false;
            if (difficulty == Difficulty.PEACEFUL){
                thirstLevel = 20;
                sweatLevel = 0;
            }

            syncThirstData(player);
            return;
        }

        // Anything on a tick that causes exhaustion
        if (player.isSprinting()){
            exhaustionLevel += 0.01F;
        }
        if (player.level().isDay() && player.level().canSeeSky(player.blockPosition())) {
            exhaustionLevel += 0.001F;
        }

        // Process thirst
        float maxExhaustion = (float) DunedConfig.MAX_EXHAUSTION.get().doubleValue();
        if (exhaustionLevel > maxExhaustion) {
            exhaustionLevel -= maxExhaustion;
            if (thirstLevel > 0) addSweatLevel(1);
            addThirstLevel(-1);
        }

        // Process sweat
        if (sweatLevel > 0){
            sweatTickTimer++;
            int countEquippedStillsuitArmor = StillsuitUtils.countEquippedStillSuitArmor(player);

            // Evaporate sweat only if player is not wearing all stillsuit armor
            if (countEquippedStillsuitArmor != 4 && sweatTickTimer >= DunedConfig.SWEAT_EVAPORATION_TIME.get() * 20) {
                addSweatLevel(-1);
                sweatTickTimer = 0;
            }

            // Process to water
            if (countEquippedStillsuitArmor >= 1) {
                sweatProcessTimer++;
                int totalReductionTime = StillsuitUtils.getTotalTimeReduction(player);
                int totalProcessTimeInTicks = (DunedConfig.SWEAT_PROCESS_TIME.get() - totalReductionTime) * 20;

                if (sweatProcessTimer >= totalProcessTimeInTicks) {
                    sweatProcessTimer = 0;
                    addSweatLevel(-1);

                    int totalStillsuitPercentage = StillsuitUtils.getTotalRetentionPercentage(player);
                    StillsuitUtils.addStillsuitWater(player, totalStillsuitPercentage * 10); // totalStillsuitPercentage is [0,100] so * 10 for [0, 1000] mL added
                }
            }else{
                sweatProcessTimer = 0;
            }
        }else{
            sweatTickTimer = 0;
            sweatProcessTimer = 0;
        }



        // Effects based on thirst level
        // if (this.thirstLevel <= STOP_REGEN_LEVEL) stop regen (written in FoodDataMixin)

        // No sprinting
        if (this.thirstLevel <= DunedConfig.STOP_SPRINTING_LEVEL.get()){
            player.setSprinting(false); // Server side
            // Client side in SprintMixin
        }

        if (this.thirstLevel <= 8){
            addAndMaintainEffect(player, MobEffects.DIG_SLOWDOWN, 0);
        }

        // Dizziness and weakness
        if (this.thirstLevel <= 4 && this.thirstLevel > 2){
            if (DunedClientConfig.DIZZINESS_WHEN_THIRSTY.get()) addAndMaintainEffect(player, ModEffects.PHOSPHOR.get(), 0);
            addAndMaintainEffect(player, MobEffects.WEAKNESS, 0);
        }else if (this.thirstLevel <= 2){
            if (DunedClientConfig.DIZZINESS_WHEN_THIRSTY.get()) addAndMaintainEffect(player, ModEffects.PHOSPHOR.get(), 1);
            addAndMaintainEffect(player, MobEffects.WEAKNESS, 0);
        }
        if (!DunedClientConfig.DIZZINESS_WHEN_THIRSTY.get()) { // Remove if player had it before changing config
            if (player.hasEffect(ModEffects.PHOSPHOR.get())) {
                player.removeEffect(ModEffects.PHOSPHOR.get());
            }
        }

        // Heat stroke
        if (this.thirstLevel <= 0 && !player.isOnFire() && player.level().isDay()){
            fireTickTimer++;
            if (setOnFireInfinitely){
                player.setSecondsOnFire(1);
            }else if (fireTime <= 4 && fireTickTimer % 100 == 0) {
                player.setSecondsOnFire(fireTime++);
                if (fireTime > 4) setOnFireInfinitely = true;
            }
        }else if (this.thirstLevel > 0){
            fireTickTimer = 0;
            fireTime = 1;
            setOnFireInfinitely = false;
        }

        // Sync
        syncThirstData(player);
    }

    // Refreshes an effect
    private void addAndMaintainEffect(Player player, MobEffect effect, int amplifier){
        MobEffectInstance eff = player.getEffect(effect);

        if (eff == null || eff.getDuration() < 10 || eff.getAmplifier() != amplifier){
            player.addEffect(new MobEffectInstance(effect, 200, amplifier, false, false, false));
        }
    }

    private boolean dataChanged(){
        return (this.thirstLevel != this.lastThirstLevel || this.sweatLevel != this.lastSweatLevel || this.exhaustionLevel != this.lastExhaustionLevel);
    }

    private void updateLastData(){
        this.lastThirstLevel = this.thirstLevel;
        this.lastSweatLevel = this.sweatLevel;
        this.lastExhaustionLevel = this.exhaustionLevel;
    }

    public void copyFrom(ThirstData data){
        thirstLevel = data.getThirstLevel();
        exhaustionLevel = data.getExhaustionLevel();
        sweatLevel = data.getSweatLevel();
        sweatTickTimer = data.getSweatTickTimer();
        sweatProcessTimer = data.sweatProcessTimer;
        fireTickTimer = data.fireTickTimer;
        fireTime = data.fireTime;
        setOnFireInfinitely = data.setOnFireInfinitely;
    }

    public void loadNBTData(CompoundTag compound) {
        if (compound.contains("thirstLevel", 99)) {
            this.thirstLevel = compound.getInt("thirstLevel");
            this.exhaustionLevel = compound.getFloat("thirstExhaustionLevel");
            this.sweatLevel = compound.getInt("sweatLevel");
            this.sweatTickTimer = compound.getInt("sweatTickTimer");
            this.sweatProcessTimer = compound.getInt("sweatProcessTimer");
            this.fireTickTimer = compound.getInt("fireTickTimer");
            this.fireTime = compound.getInt("fireTime");
            this.setOnFireInfinitely = compound.getBoolean("onFireInfinitely");
        }

    }

    public void saveNBTData(CompoundTag compound) {
        compound.putInt("thirstLevel", this.thirstLevel);
        compound.putFloat("thirstExhaustionLevel", this.exhaustionLevel);
        compound.putInt("sweatLevel", this.sweatLevel);
        compound.putInt("sweatTickTimer", this.sweatTickTimer);
        compound.putInt("sweatProcessTimer", this.sweatProcessTimer);
        compound.putInt("fireTickTimer", this.fireTickTimer);
        compound.putInt("fireTime", this.fireTime);
        compound.putBoolean("onFireInfinitely", this.setOnFireInfinitely);
    }

    public int getThirstLevel() {
        return this.thirstLevel;
    }

    public int getLastThirstLevel() {
        return this.lastThirstLevel;
    }

    public boolean isThirstFull() {
        return this.thirstLevel >= 20;
    }
    public boolean isThirstEmpty() {
        return this.thirstLevel <= 0; }

    public int getSweatLevel(){
        return this.sweatLevel;
    }

    public int getLastSweatLevel() {
        return this.lastSweatLevel;
    }

    public void addExhaustionLevel(float exhaustion) {
        this.exhaustionLevel = Math.max(0, this.exhaustionLevel + exhaustion);
    }

    public float getExhaustionLevel() {
        return this.exhaustionLevel;
    }

    public void addThirstLevel(int thirst){
        this.thirstLevel = Math.max(0, Math.min(20, this.thirstLevel + thirst));
        this.sweatLevel = Math.min(this.sweatLevel, 20 - this.thirstLevel); // Ensure thirst + sweat <= 20
    }
    public void setThirstLevel(int thirstlevel) {
        this.thirstLevel = Math.max(0, Math.min(20, thirstlevel));
        this.sweatLevel = Math.min(this.sweatLevel, 20 - thirstlevel); // Ensure thirst + sweat <= 20
    }


    public void setExhaustionLevel(float exhaustion) {
        this.exhaustionLevel = Math.max(0, exhaustion);
    }

    public void addSweatLevel(int sweat) {
        this.sweatLevel = Math.max(0, Math.min(20, this.sweatLevel + sweat));
        this.thirstLevel = Math.min(this.thirstLevel, 20 - this.sweatLevel);
    }
    public void setSweatLevel(int sweatlevel) {
        this.sweatLevel = Math.max(0, Math.min(20, sweatlevel));
        this.thirstLevel = Math.min(this.thirstLevel, 20 - sweatlevel); // Ensure sweat + thirst <= 20
    }

    public int getSweatTickTimer() {
        return this.sweatTickTimer;
    }

    public int getSweatProcessTimer() {
        return this.sweatProcessTimer;
    }
}