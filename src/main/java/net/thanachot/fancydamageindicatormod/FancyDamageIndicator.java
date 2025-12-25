package net.thanachot.fancydamageindicatormod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.thanachot.fancydamageindicatormod.command.ModCommand;
import net.thanachot.fancydamageindicatormod.config.ModConfig;
import net.thanachot.fancydamageindicatormod.hologram.HologramManager;
import net.thanachot.fancydamageindicatormod.listener.DamageListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FancyDamageIndicator implements ModInitializer {
    public static final String MOD_ID = "fancydamageindicatormod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("FancyDamageIndicator is initializing...");

        // Load configuration
        ModConfig.load();

        // Register damage listener callback
        DamageListener.register();

        // Register commands
        CommandRegistrationCallback.EVENT.register(ModCommand::register);

        // Register tick event for hologram animation/cleanup
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (ModConfig.isEnabled()) {
                HologramManager.tick();
            }
        });

        // Cleanup on server stop
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            LOGGER.info("Cleaning up damage indicator holograms...");
            HologramManager.removeAll();
        });

        LOGGER.info("FancyDamageIndicator initialized successfully!");
    }
}
