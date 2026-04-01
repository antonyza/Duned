package com.antonyza.duned.event.stillsuit;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.item.custom.StillsuitAttachmentItem;
import com.antonyza.duned.stillsuit.StillsuitPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = DunedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeEvents {

    private static final UUID KINETIC_SOLES_SPEED_UUID = UUID.fromString("2308e877-b15a-4db8-a1e3-34f206a771f4");
    private static final AttributeModifier KINETIC_SOLES_SPEED_MODIFIER = new AttributeModifier(KINETIC_SOLES_SPEED_UUID, "Kinetic Soles Speed Boost", 0.15D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !event.player.level().isClientSide){
            Player player = event.player;
            StillsuitPlayer sPlayer = StillsuitPlayer.of(player);

            AttributeInstance speedAttribute = player.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speedAttribute == null) return;

            boolean hasKineticSoles = sPlayer.hasAttachment(StillsuitAttachmentItem.Attachment.KINETIC_SOLES);
            boolean onSand = player.getBlockStateOn().is(BlockTags.SAND);

            if (hasKineticSoles && onSand) {
                if (!speedAttribute.hasModifier(KINETIC_SOLES_SPEED_MODIFIER)) {
                    speedAttribute.addTransientModifier(KINETIC_SOLES_SPEED_MODIFIER);
                }
            } else {
                if (speedAttribute.hasModifier(KINETIC_SOLES_SPEED_MODIFIER)) {
                    speedAttribute.removeModifier(KINETIC_SOLES_SPEED_MODIFIER);
                }
            }
        }
    }
}
