package net.thanachot.fancydamageindicatormod.hologram;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.thanachot.fancydamageindicatormod.FancyDamageIndicator;
import net.thanachot.fancydamageindicatormod.config.ModConfig;
import com.mojang.math.Transformation;
import org.joml.Vector3f;
import org.joml.Quaternionf;

import java.util.UUID;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Manages damage indicator holograms using Text Display entities.
 * Text Display entities are server-side, don't persist on crash, and
 * support transparent backgrounds in vanilla Minecraft.
 */
public class HologramManager {

    private static final List<DamageHologram> activeHolograms = new CopyOnWriteArrayList<>();
    private static final Map<Integer, UUID> entityOwners = new ConcurrentHashMap<>();

    /**
     * Checks if the given player should be prevented from seeing the given entity.
     */
    public static boolean shouldHideFrom(int entityId, UUID playerId) {
        if (!entityOwners.containsKey(entityId)) {
            return false;
        }
        UUID owner = entityOwners.get(entityId);
        return owner != null && !owner.equals(playerId);
    }

    /**
     * Spawns a damage indicator hologram at the specified position.
     * 
     * @param level    The server level to spawn in
     * @param position The position to spawn at
     * @param text     The formatted text to display
     * @param type     The type of indicator (damage, critical, heal)
     * @param owner    The UUID of the player who should see this indicator (can be
     *                 null for everyone)
     */
    public static void spawnIndicator(ServerLevel level, Vec3 position, Component text, IndicatorType type,
            UUID owner) {
        ModConfig.ConfigData config = ModConfig.get();

        // Apply random offset
        double offsetX = (Math.random() - 0.5) * 2 * config.randomOffsetX;
        double offsetZ = (Math.random() - 0.5) * 2 * config.randomOffsetZ;
        Vec3 spawnPos = position.add(offsetX, config.heightOffset, offsetZ);

        // Create the Text Display entity
        Display.TextDisplay textDisplay = new Display.TextDisplay(EntityType.TEXT_DISPLAY, level);
        textDisplay.setPos(spawnPos.x, spawnPos.y, spawnPos.z);

        // Set text
        textDisplay.setText(text);

        // Configure display properties
        // Billboard mode: CENTER (always face player)
        textDisplay.setBillboardConstraints(Display.BillboardConstraints.CENTER);

        // Set scale using transformation
        textDisplay.setTransformationInterpolationDuration(0);
        // Start with scale 0 for pop-in animation
        textDisplay.setTransformation(new Transformation(
                new Vector3f(0f, 0f, 0f),
                new Quaternionf(),
                new Vector3f(0f, 0f, 0f),
                new Quaternionf()));

        // Set background color (fully transparent by default: 0x00000000)
        textDisplay.setBackgroundColor(config.backgroundColor);

        // Set shadow
        textDisplay.setFlags((byte) ((config.seeThrough ? Display.TextDisplay.FLAG_SEE_THROUGH : 0) |
                (config.hasShadow ? Display.TextDisplay.FLAG_SHADOW : 0)));

        // Set view range
        textDisplay.setViewRange(64.0f);

        // Spawn the entity
        level.addFreshEntity(textDisplay);

        // Track the hologram for animation and cleanup
        DamageHologram hologram = new DamageHologram(
                textDisplay,
                type,
                config.indicatorLifetimeTicks,
                config.enableAnimation,
                config.bounceStrength,
                config.gravity,
                config.horizontalSpread,
                config.enableFadeOut,
                config.fadeStartTick);
        activeHolograms.add(hologram);

        // Register visibility owner if present
        if (owner != null) {
            entityOwners.put(textDisplay.getId(), owner);
        }

        FancyDamageIndicator.LOGGER.debug("Spawned {} indicator at {} with text: {}",
                type, spawnPos, text.getString());
    }

    /**
     * Called every server tick to update hologram animations and cleanup expired
     * ones.
     */
    public static void tick() {
        Iterator<DamageHologram> iterator = activeHolograms.iterator();
        List<DamageHologram> toRemove = new ArrayList<>();

        while (iterator.hasNext()) {
            DamageHologram hologram = iterator.next();
            hologram.tick();

            if (hologram.isExpired() || !hologram.isValid()) {
                if (hologram.getEntity() != null) {
                    entityOwners.remove(hologram.getEntity().getId());
                }
                hologram.remove();
                toRemove.add(hologram);
            }
        }

        activeHolograms.removeAll(toRemove);
    }

    /**
     * Removes all active holograms. Called on server shutdown.
     */
    public static void removeAll() {
        for (DamageHologram hologram : activeHolograms) {
            if (hologram.getEntity() != null) {
                entityOwners.remove(hologram.getEntity().getId());
            }
            hologram.remove();
        }
        activeHolograms.clear();
        FancyDamageIndicator.LOGGER.info("Removed all damage indicator holograms");
    }

    /**
     * Gets the count of active holograms.
     */
    public static int getActiveCount() {
        return activeHolograms.size();
    }

    /**
     * Enum representing the type of damage indicator.
     */
    public enum IndicatorType {
        DAMAGE,
        CRITICAL,
        HEAL
    }
}
