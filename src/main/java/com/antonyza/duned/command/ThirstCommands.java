package com.antonyza.duned.command;

import com.antonyza.duned.capabilities.ModCapabilities;
import com.antonyza.duned.stillsuit.StillsuitPlayer;
import com.antonyza.duned.thirst.ThirstData;
import com.antonyza.duned.util.GeneralUtils;
import com.antonyza.duned.util.StillsuitUtils;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public class ThirstCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("water")
                .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("set")
                            .then(Commands.argument("amount", IntegerArgumentType.integer(0, 20))
                                    .executes(ThirstCommands::setBodyWater)))
        );

        dispatcher.register(Commands.literal("stillsuit")
                .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("water")
                                .then(Commands.literal("set")
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                                .executes(ThirstCommands::setStillsuitWater))))
        );

        dispatcher.register(Commands.literal("sweat")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("set")
                        .then(Commands.argument("amount", IntegerArgumentType.integer(0, 20))
                                .executes(ThirstCommands::setBodySweat)))
        );
    }

    private static int setBodyWater(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        int amount = IntegerArgumentType.getInteger(context, "amount");

        player.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(thirst -> {
            if (thirst instanceof ThirstData thirstData){
                thirstData.setThirstLevel(amount);
            }
        });

        context.getSource().sendSuccess(() -> Component.literal("Set thirst to " + amount), true);
        return 1;
    }

    private static int setStillsuitWater(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        StillsuitPlayer sPlayer = StillsuitPlayer.of(player);
        int amount = IntegerArgumentType.getInteger(context, "amount");
        int maxCapacity = sPlayer.getTotalCapacity();

        String text;
        if (amount > maxCapacity) {
            amount = maxCapacity;
            text = "max capacity (" + amount + "mB)";
        }else{
            text = amount + "mB";
        }

        sPlayer.setStillsuitWater(amount);
        context.getSource().sendSuccess(() -> Component.literal("Set stillsuit water to " + text), true);
        return 1;
    }

    private static int setBodySweat(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        int amount = IntegerArgumentType.getInteger(context, "amount");

        player.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(thirst -> {
            if (thirst instanceof ThirstData thirstData){
                thirstData.setSweatLevel(amount);
            }
        });

        context.getSource().sendSuccess(() -> Component.literal("Set sweat to " + amount), true);
        return 1;
    }

}