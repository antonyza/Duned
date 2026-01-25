package com.antonyza.duned.command;

import com.antonyza.duned.capabilities.ModCapabilities;
import com.antonyza.duned.thirst.ThirstData;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class ThirstCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("thirst")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("set")
                        .then(Commands.argument("amount", IntegerArgumentType.integer(0, 20))
                                .executes(ThirstCommands::setThirst)))
                .then(Commands.literal("check")
                        .executes(ThirstCommands::checkThirst))
        );
        dispatcher.register(Commands.literal("sweat")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("set")
                        .then(Commands.argument("amount", IntegerArgumentType.integer(0, 20))
                                .executes(ThirstCommands::setSweat)))
                .then(Commands.literal("check")
                        .executes(ThirstCommands::checkSweat))
        );
    }

    private static int setThirst(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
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

    private static int checkThirst(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();

        player.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(thirst -> {
            if (thirst instanceof ThirstData thirstData){
                int current = thirstData.getThirstLevel();
                context.getSource().sendSuccess(() -> Component.literal("Current thirst: " + current), false);
            }
        });

        return 1;
    }


    private static int setSweat(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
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

    private static int checkSweat(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();

        player.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(thirst -> {
            if (thirst instanceof ThirstData thirstData){
                int current = thirstData.getSweatLevel();
                context.getSource().sendSuccess(() -> Component.literal("Current sweat: " + current), false);
            }
        });

        return 1;
    }
}