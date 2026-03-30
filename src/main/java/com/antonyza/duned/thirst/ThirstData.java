package com.antonyza.duned.thirst;

import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.effect.ModEffects;
import com.antonyza.duned.item.custom.StillsuitAttachmentItem;
import com.antonyza.duned.network.ModMessages;
import com.antonyza.duned.network.ThirstPacketHandler;
import com.antonyza.duned.stillsuit.StillsuitPlayer;
import com.antonyza.duned.util.GeneralUtils;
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
    private int sweatEvaporationTicks = 0;
    private int lastSweatEvaporationTicks = -1;

    private final StillsuitProcess stillsuitProcess;

    private float exhaustionLevel;
    private float lastExhaustionLevel = -1;

    private int fireTickTimer = 0; // IN TICKS
    private int fireTime = 1; // IN SECONDS
    private boolean setOnFireInfinitely = false;

    public ThirstData() {
        this.stillsuitProcess = new StillsuitProcess(this);
    }

    public void syncData(Player player){
        // Thirst/sweat data
        sweatLevel = min(sweatLevel, 20 - thirstLevel); // Ensure sweat + thirst <= 20 when syncing with client
        if (player instanceof ServerPlayer serverPlayer){
            // Thirst/sweat data
            if (dataChanged()){
                ModMessages.sendToPlayer(new ThirstPacketHandler(thirstLevel, sweatLevel, sweatEvaporationTicks,exhaustionLevel), serverPlayer);
                updateLastData();
            }

            // Stillsuit data
            stillsuitProcess.syncStillsuitProcessData(player);
        }
    }

    public void drink(ServerPlayer player, int thirstValue) {
        StillsuitPlayer sPlayer = StillsuitPlayer.of(player);

        // water filter stillsuit attachment (negate water loss)
        if (sPlayer.hasAttachment(StillsuitAttachmentItem.Attachment.WATER_FILTER)) {
            if (thirstValue < 0) thirstValue = 0;
        }


        // bonus quench upgrade (to stillsuit water tank)
        // only the thirst value that doesnt overfill water bar (0 added water for negative values)
        int value = Math.max(0, thirstLevel + thirstValue > 20 ? 20 - thirstLevel : thirstValue);
        float bonusQuenchPercentage = (float)sPlayer.getTotalBonusQuenchPercentage() / 100.0f; // 0.0 - 1.0
        int bonusStillsuitWater = (int) ((float)(value * 500) * bonusQuenchPercentage); // 0 if bonus quench is 0%
        sPlayer.addStillsuitWater(bonusStillsuitWater);

        // add to player (takes care of overfill by default)
        addThirstLevel(thirstValue);

        syncData(player);
    }

    public void tick(Player player) {
        if (player.level().isClientSide) return; // Dont tick on client, we send data packets

        // When to not tick thirst/sweat/stillsuit
        if (!shouldTick(player)) {
            exhaustionLevel = 0.0F;
            sweatEvaporationTicks = 0;
            fireTickTimer = 0;
            fireTime = 1;
            setOnFireInfinitely = false;
            if (player.level().getDifficulty() == Difficulty.PEACEFUL){
                thirstLevel = 20;
                sweatLevel = 0;
            }

            stillsuitProcess.resetAll();
            syncData(player);
            return;
        }

        handleExhaustion(player);
        processThirst(player);
        processSweatEvaporation(player);
        handleThirstEffects(player);

        stillsuitProcess.tick(player); // Process stillsuit if wearing

        syncData(player);
    }


    // HELPERS


    private boolean shouldTick(Player player){
        return !player.isCreative() && !player.isSpectator() && player.level().getDifficulty() != Difficulty.PEACEFUL;
    }


    // Exhaustion mechanics
    private void handleExhaustion(Player player){
        // Do not tick for the grace period of a player
        CompoundTag tag = player.getPersistentData();
        int ticks = tag.getInt("graceTicks");
        boolean hasDied = tag.getBoolean("hasDied");

        int maxGraceTicks = hasDied ? DunedConfig.RESPAWN_GRACE_PERIOD_TICKS.get() : DunedConfig.SPAWN_GRACE_PERIOD_TICKS.get();
        if (ticks < maxGraceTicks){
            if (player.tickCount % 20 == 0){
                tag.putInt("graceTicks", ticks + 20);
            }
            return;
        }

        // Anything on a tick that causes exhaustion
        // player jump exchaustion in ForgeEvents
        if (player.isSprinting()){
            exhaustionLevel += 0.01F;
        }
        if (player.level().isDay() && player.level().canSeeSky(player.blockPosition()) && !StillsuitPlayer.of(player).hasAttachment(StillsuitAttachmentItem.Attachment.STILLHOOD)) {
            exhaustionLevel += 0.001F;
        }
    }


    // Thirst mechanics
    private void processThirst(Player player){
        // Reduce thirst based on exhaustion (reduce exhaustion as well)
        float maxExhaustion = (float) DunedConfig.MAX_EXHAUSTION.get().doubleValue();
        if (exhaustionLevel >= maxExhaustion) {
            exhaustionLevel -= maxExhaustion;

            boolean shouldGiveSweat = this.thirstLevel > 0;
            addThirstLevel(-1);
            if (shouldGiveSweat) addSweatLevel(1);
        }
    }



    // Sweat mechanics
    private void processSweatEvaporation(Player player){
        // EVAPORATE
        if (willEvaporateSweat(player)) { // Evaporate sweat if it should
            sweatEvaporationTicks++;
            if (sweatEvaporationTicks >= DunedConfig.SWEAT_EVAPORATION_TIME.get() * 20) {
                addSweatLevel(-1);
                sweatEvaporationTicks = 0;
            }
        }else{
            sweatEvaporationTicks = 0;
        }
    }



    private void handleThirstEffects(Player player){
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
            if (DunedConfig.DIZZINESS_WHEN_THIRSTY.get()) addAndMaintainEffect(player, ModEffects.PHOSPHOR.get(), 0);
            addAndMaintainEffect(player, MobEffects.WEAKNESS, 0);
        }else if (this.thirstLevel <= 2){
            if (DunedConfig.DIZZINESS_WHEN_THIRSTY.get()) addAndMaintainEffect(player, ModEffects.PHOSPHOR.get(), 1);
            addAndMaintainEffect(player, MobEffects.WEAKNESS, 0);
        }
        if (!DunedConfig.DIZZINESS_WHEN_THIRSTY.get()) { // Remove if player had it before changing config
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
    }



    // Refreshes an effect
    private void addAndMaintainEffect(Player player, MobEffect effect, int amplifier){
        MobEffectInstance eff = player.getEffect(effect);

        if (eff == null || eff.getDuration() < 10 || eff.getAmplifier() != amplifier){
            player.addEffect(new MobEffectInstance(effect, 200, amplifier, false, false, false));
        }
    }

    private boolean dataChanged(){
        boolean exhaustionChanged = Math.abs(exhaustionLevel - lastExhaustionLevel) > 0.1F; // Change on mid-big changes to avoid lots of packet sending
        return (thirstLevel != lastThirstLevel || sweatLevel != lastSweatLevel || sweatEvaporationTicks != lastSweatEvaporationTicks || exhaustionChanged);
    }

    private void updateLastData(){
        lastThirstLevel = thirstLevel;
        lastSweatLevel = sweatLevel;
        lastExhaustionLevel = exhaustionLevel;
        lastSweatEvaporationTicks = sweatEvaporationTicks;
    }






    public void copyFrom(ThirstData data){
        thirstLevel = data.getThirstLevel();
        exhaustionLevel = data.getExhaustionLevel();
        sweatLevel = data.getSweatLevel();
        sweatEvaporationTicks = data.getSweatEvaporationTicks();
        fireTickTimer = data.fireTickTimer;
        fireTime = data.fireTime;
        setOnFireInfinitely = data.setOnFireInfinitely;

        stillsuitProcess.copyFrom(data.getStillsuitProcess());
    }

    public void loadNBTData(CompoundTag rootTag) {
        this.thirstLevel = rootTag.getInt("thirstLevel");
        this.exhaustionLevel = rootTag.getFloat("thirstExhaustionLevel");
        this.sweatLevel = rootTag.getInt("sweatLevel");
        this.sweatEvaporationTicks = rootTag.getInt("sweatEvaporationTicks");
        this.fireTickTimer = rootTag.getInt("fireTickTimer");
        this.fireTime = rootTag.getInt("fireTime");
        this.setOnFireInfinitely = rootTag.getBoolean("onFireInfinitely");

        if (rootTag.contains("StillsuitProcess")){
            stillsuitProcess.loadNBT(rootTag.getCompound("StillsuitProcess"));
        }
    }

    public void saveNBTData(CompoundTag rootTag) {
        rootTag.putInt("thirstLevel", this.thirstLevel);
        rootTag.putFloat("thirstExhaustionLevel", this.exhaustionLevel);
        rootTag.putInt("sweatLevel", this.sweatLevel);
        rootTag.putInt("sweatEvaporationTicks", this.sweatEvaporationTicks);
        rootTag.putInt("fireTickTimer", this.fireTickTimer);
        rootTag.putInt("fireTime", this.fireTime);
        rootTag.putBoolean("onFireInfinitely", this.setOnFireInfinitely);

        CompoundTag stillsuitTag = new CompoundTag();
        stillsuitProcess.saveNBT(stillsuitTag);
        rootTag.put("StillsuitProcess", stillsuitTag);
    }



    public void updateFromClientPacket(int thirst, int sweat, int sweatEvaporationTicks, float exhaustion){
        this.thirstLevel = thirst;
        this.sweatLevel = sweat;
        this.sweatEvaporationTicks = sweatEvaporationTicks;
        this.exhaustionLevel = exhaustion;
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

    public void addExhaustionLevel(float exhaustion) {
        setExhaustionLevel(this.exhaustionLevel + exhaustion);
    }

    public float getExhaustionLevel() {
        return this.exhaustionLevel;
    }

    public void addThirstLevel(int thirst){
        setThirstLevel(this.thirstLevel + thirst);
    }
    public void setThirstLevel(int thirstlevel) {
        this.thirstLevel = GeneralUtils.clamp(0, thirstlevel, 20);
        this.sweatLevel = Math.min(this.sweatLevel, 20 - thirstlevel); // Ensure thirst + sweat <= 20
    }


    public void setExhaustionLevel(float exhaustion) {
        this.exhaustionLevel = Math.max(0, exhaustion);
    }

    public void addSweatLevel(int sweat) {
        setSweatLevel(this.sweatLevel + sweat);
    }
    public void setSweatLevel(int sweatlevel) {
        this.sweatLevel = GeneralUtils.clamp(0, sweatlevel, 20);
        this.thirstLevel = Math.min(this.thirstLevel, 20 - sweatlevel); // Ensure sweat + thirst <= 20
    }

    public int getSweatEvaporationTicks() {
        return this.sweatEvaporationTicks;
    }
    public void setSweatEvaporationTicks(int sweatEvaporationTicks){
        this.sweatEvaporationTicks = GeneralUtils.clamp(0, sweatEvaporationTicks, DunedConfig.SWEAT_EVAPORATION_TIME.get() * 20);
    }
    public boolean willEvaporateSweat(Player player){
        return sweatLevel > 0 && StillsuitPlayer.of(player).countEquippedStillSuitArmor() != 4; // Evaporate sweat only if player is not wearing all stillsuit armor
    }

    public StillsuitProcess getStillsuitProcess() {
        return stillsuitProcess;
    }
}