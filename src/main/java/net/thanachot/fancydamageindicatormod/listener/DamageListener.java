package net.thanachot.fancydamageindicatormod.listener;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.thanachot.fancydamageindicatormod.FancyDamageIndicator;
import net.thanachot.fancydamageindicatormod.config.ModConfig;
import net.thanachot.fancydamageindicatormod.hologram.HologramManager;
import net.thanachot.fancydamageindicatormod.util.TextFormatter;

/**
 * Listens to damage events and spawns damage indicator holograms.
 */
public class DamageListener {

    public static void register() {
        // Register for damage events
        ServerLivingEntityEvents.AFTER_DAMAGE.register(DamageListener::onEntityDamage);

        FancyDamageIndicator.LOGGER.info("Damage listener registered");
    }

    /**
     * Called after an entity takes damage.
     */
    private static void onEntityDamage(LivingEntity entity, DamageSource source,
            float baseDamage, float damageTaken, boolean blocked) {

        if (!ModConfig.isEnabled())
            return;
        if (damageTaken <= 0)
            return;
        if (!(entity.level() instanceof ServerLevel serverLevel))
            return;

        // Check if entity type should be ignored
        if (shouldIgnoreEntity(entity))
            return;

        // Check dimension blacklist
        String dimensionId = serverLevel.dimension().location().toString();
        if (ModConfig.isDimensionBlacklisted(dimensionId))
            return;

        // Determine if this is a critical hit (player attacking)
        boolean isCritical = false;
        Entity attacker = source.getEntity();
        if (attacker instanceof Player player && ModConfig.get().showCriticalIndicators) {
            isCritical = isCriticalHit(player, source);
        }

        // Determine indicator type
        HologramManager.IndicatorType indicatorType;
        String format;

        if (isCritical && ModConfig.get().showCriticalIndicators) {
            indicatorType = HologramManager.IndicatorType.CRITICAL;
            format = ModConfig.getCriticalDamageFormat();
        } else if (ModConfig.get().showDamageIndicators) {
            indicatorType = HologramManager.IndicatorType.DAMAGE;
            format = ModConfig.getDamageFormat();
        } else {
            return; // Damage indicators disabled
        }

        // Format the damage text
        float currentHealth = entity.getHealth();
        float maxHealth = entity.getMaxHealth();
        String entityName = entity.getName().getString();

        Component text = TextFormatter.formatDamage(format, damageTaken, currentHealth, maxHealth, entityName);

        // Spawn the indicator
        // Only show to attacker if attacker is a player
        java.util.UUID owner = (attacker instanceof Player) ? attacker.getUUID() : null;
        Vec3 position = entity.position().add(0, entity.getBbHeight(), 0);
        HologramManager.spawnIndicator(serverLevel, position, text, indicatorType, owner);
    }

    /**
     * Checks if a player attack is a critical hit.
     * Based on vanilla critical hit mechanics.
     */
    private static boolean isCriticalHit(Player player, DamageSource source) {
        // Check vanilla critical hit conditions
        return player.fallDistance > 0.0F
                && !player.onGround()
                && !player.onClimbable()
                && !player.isInWater()
                && !player.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS)
                && !player.isPassenger()
                && !player.isSprinting();
    }

    /**
     * Determines if an entity should be ignored for damage indicators.
     */
    private static boolean shouldIgnoreEntity(Entity entity) {
        // Always ignore players
        // Check blacklist
        String entityId = EntityType.getKey(entity.getType()).toString();
        if (ModConfig.isEntityBlacklisted(entityId))
            return true;

        // Ignore non-damageable entity types
        EntityType<?> type = entity.getType();
        return isIgnoredEntityType(type);
    }

    /**
     * Checks if an entity type should be ignored.
     */
    private static boolean isIgnoredEntityType(EntityType<?> type) {
        // Non-damageable and special entities to ignore
        return type == EntityType.ITEM_DISPLAY
                || type == EntityType.BLOCK_DISPLAY
                || type == EntityType.TEXT_DISPLAY
                || type == EntityType.INTERACTION
                || type == EntityType.PAINTING
                || type == EntityType.LEASH_KNOT
                || type == EntityType.ITEM
                || type == EntityType.ITEM_FRAME
                || type == EntityType.GLOW_ITEM_FRAME
                || type == EntityType.COMMAND_BLOCK_MINECART
                || type == EntityType.TNT_MINECART
                || type == EntityType.SPAWNER_MINECART
                || type == EntityType.HOPPER_MINECART
                || type == EntityType.FURNACE_MINECART
                || type == EntityType.CHEST_MINECART
                || type == EntityType.MINECART
                || type == EntityType.ARMOR_STAND
                || type == EntityType.FIREWORK_ROCKET
                || type == EntityType.FIREBALL
                || type == EntityType.SMALL_FIREBALL
                || type == EntityType.DRAGON_FIREBALL
                || type == EntityType.SPLASH_POTION
                || type == EntityType.LINGERING_POTION
                || type == EntityType.EGG
                || type == EntityType.ENDER_PEARL
                || type == EntityType.END_CRYSTAL
                || type == EntityType.EYE_OF_ENDER
                || type == EntityType.AREA_EFFECT_CLOUD
                || type == EntityType.SPECTRAL_ARROW
                || type == EntityType.ARROW
                || type == EntityType.FALLING_BLOCK
                || type == EntityType.SHULKER_BULLET
                || type == EntityType.FISHING_BOBBER
                || type == EntityType.LIGHTNING_BOLT
                || type == EntityType.TRIDENT
                || type == EntityType.SNOWBALL
                || type == EntityType.WITHER_SKULL
                || type == EntityType.TNT
                || type == EntityType.MARKER
                || type == EntityType.EVOKER_FANGS
                || type == EntityType.EXPERIENCE_BOTTLE
                || type == EntityType.EXPERIENCE_ORB;
    }
}
