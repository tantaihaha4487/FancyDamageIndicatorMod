package net.thanachot.fancydamageindicatormod.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.thanachot.fancydamageindicatormod.FancyDamageIndicator;
import net.thanachot.fancydamageindicatormod.config.ModConfig;

public class ModCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registryAccess,
            Commands.CommandSelection environment) {
        dispatcher.register(Commands.literal("fancydamageindicator")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("reload")
                        .executes(ModCommand::reloadConfig))
                .then(Commands.literal("config")
                        .executes(ModCommand::openConfigMsg)));

        // Alias
        dispatcher.register(Commands.literal("fdi")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("reload")
                        .executes(ModCommand::reloadConfig))
                .then(Commands.literal("config")
                        .executes(ModCommand::openConfigMsg)));
    }

    private static int reloadConfig(CommandContext<CommandSourceStack> context) {
        ModConfig.load();
        context.getSource().sendSuccess(() -> Component.literal("Fancy Damage Indicator config reloaded!"), true);
        FancyDamageIndicator.LOGGER.info("Config reloaded by command.");
        return 1;
    }

    private static int openConfigMsg(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSuccess(
                () -> Component.literal("To open config, please use ModMenu or /fdi-client config (if available)"),
                false);
        return 1;
    }
}
