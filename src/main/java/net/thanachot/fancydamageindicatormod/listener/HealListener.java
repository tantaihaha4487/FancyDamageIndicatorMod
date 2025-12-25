package net.thanachot.fancydamageindicatormod.listener;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.thanachot.fancydamageindicatormod.FancyDamageIndicator;
import net.thanachot.fancydamageindicatormod.config.ModConfig;
import net.thanachot.fancydamageindicatormod.hologram.HologramManager;
import net.thanachot.fancydamageindicatormod.util.TextFormatter;

/**
 * Listens to healing events and spawns heal indicator holograms.
 */
public class HealListener {

    private static float[] lastHealthValues = new float[0];

    public static void register() {
        // Using tick-based health tracking since there's no direct healing event
        // This will be called from the main mod tick handler
        FancyDamageIndicator.LOGGER.info("Heal listener registered");
    }

    /**
     * Check for healing on a living entity.
     * Call this from a tick handler with the entity's previous health.
     */
    public static void checkHealing(LivingEntity entity, float previousHealth) {
        if (!ModConfig.isEnabled() || !ModConfig.get().showHealIndicators)
            return;
        if (!(entity.level() instanceof ServerLevel serverLevel))
            return;

        float currentHealth = entity.getHealth();
        float healAmount = currentHealth - previousHealth;

        // Only show for positive healing
        if (healAmount <= 0.1f)
            return;

        // Format the heal text
        float maxHealth = entity.getMaxHealth();
        String entityName = entity.getName().getString();

        Component text = TextFormatter.formatHeal(
                ModConfig.getHealFormat(),
                healAmount,
                currentHealth,
                maxHealth,
                entityName);

        // Spawn the indicator
        // Spawn the indicator
        // Only show to the entity itself if it is a player
        java.util.UUID owner = (entity instanceof net.minecraft.world.entity.player.Player) ? entity.getUUID() : null;
        Vec3 position = entity.position().add(0, entity.getBbHeight(), 0);
        HologramManager.spawnIndicator(serverLevel, position, text, HologramManager.IndicatorType.HEAL, owner);
    }
}
