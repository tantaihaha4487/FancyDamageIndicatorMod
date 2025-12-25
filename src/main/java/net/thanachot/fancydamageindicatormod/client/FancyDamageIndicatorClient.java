package net.thanachot.fancydamageindicatormod.client;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.Commands; // Note: Client commands also use Commands class but slightly different registration
import net.minecraft.network.chat.Component;
import net.thanachot.fancydamageindicatormod.config.ConfigScreen;
import net.minecraft.client.Minecraft;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class FancyDamageIndicatorClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(literal("fdiconfig")
                    .executes(context -> {
                        // Open the screen on the next render tick to avoid threading issues
                        Minecraft.getInstance().execute(() -> {
                            Minecraft.getInstance().setScreen(new ConfigScreen(null));
                        });
                        return 1;
                    }));
        });
    }
}
