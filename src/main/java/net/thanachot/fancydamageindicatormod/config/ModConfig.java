package net.thanachot.fancydamageindicatormod.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.thanachot.fancydamageindicatormod.FancyDamageIndicator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir()
            .resolve("fancydamageindicator.json");

    private static ConfigData config = new ConfigData();

    public static class ConfigData {
        public boolean enabled = true;

        // Indicator settings
        public int indicatorLifetimeTicks = 30;
        public boolean showHealIndicators = true;
        public boolean showDamageIndicators = true;
        public boolean showCriticalIndicators = true;

        // Format settings (supports legacy color codes with &)
        public String damageFormat = "§c-{damage} §a[{currenthealth}/{maxhealth}❤]";
        public String criticalDamageFormat = "§6§l✧ §c-{damage} §a[{currenthealth}/{maxhealth}❤]";
        public String healFormat = "§b+{healamount} §a[{currenthealth}/{maxhealth}❤]";

        // Animation settings
        // Animation settings
        public boolean enableAnimation = true;
        public float bounceStrength = 0.05f; // Replaces riseSpeed
        public float gravity = 0.04f;
        public float horizontalSpread = 0.2f;
        public boolean enableFadeOut = true;
        public int fadeStartTick = 20;

        // Display settings
        public float textScale = 1.0f;
        public boolean seeThrough = false;
        public boolean hasShadow = true;
        public int backgroundColor = 0x00000000; // Fully transparent by default

        // Offset settings
        public float randomOffsetX = 0.5f;
        public float randomOffsetZ = 0.5f;
        public float heightOffset = 0.5f;

        // Blacklists
        public List<String> blacklistEntities = new ArrayList<>();
        public List<String> blacklistDimensions = new ArrayList<>();
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                config = GSON.fromJson(json, ConfigData.class);
                FancyDamageIndicator.LOGGER.info("Configuration loaded from {}", CONFIG_PATH);
            } catch (IOException e) {
                FancyDamageIndicator.LOGGER.error("Failed to load config, using defaults", e);
                config = new ConfigData();
                save();
            }
        } else {
            config = new ConfigData();
            // Add some default blacklist entries
            config.blacklistEntities.add("minecraft:item_frame");
            config.blacklistEntities.add("minecraft:glow_item_frame");
            config.blacklistEntities.add("minecraft:armor_stand");
            save();
            FancyDamageIndicator.LOGGER.info("Created default configuration at {}", CONFIG_PATH);
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(config));
        } catch (IOException e) {
            FancyDamageIndicator.LOGGER.error("Failed to save config", e);
        }
    }

    public static ConfigData get() {
        return config;
    }

    public static boolean isEnabled() {
        return config.enabled;
    }

    public static int getIndicatorLifetime() {
        return config.indicatorLifetimeTicks;
    }

    public static String getDamageFormat() {
        return config.damageFormat;
    }

    public static String getCriticalDamageFormat() {
        return config.criticalDamageFormat;
    }

    public static String getHealFormat() {
        return config.healFormat;
    }

    public static boolean isEntityBlacklisted(String entityId) {
        return config.blacklistEntities.contains(entityId);
    }

    public static boolean isDimensionBlacklisted(String dimensionId) {
        return config.blacklistDimensions.contains(dimensionId);
    }
}
