package net.thanachot.fancydamageindicatormod.config;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * Configuration screen for Mod Menu integration.
 * Provides a GUI to modify mod settings on the client.
 */
public class ConfigScreen extends Screen {
    private final Screen parent;
    private final ModConfig.ConfigData config;

    // Widgets
    private CycleButton<Boolean> enabledButton;
    private CycleButton<Boolean> animationButton;
    private CycleButton<Boolean> healIndicatorButton;
    private CycleButton<Boolean> damageIndicatorButton;
    private CycleButton<Boolean> criticalIndicatorButton;
    private CycleButton<Boolean> seeThroughButton;
    private CycleButton<Boolean> shadowButton;
    private EditBox lifetimeField;
    private EditBox scaleField;

    public ConfigScreen(Screen parent) {
        super(Component.translatable("config.fancydamageindicatormod.title"));
        this.parent = parent;
        this.config = ModConfig.get();
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int y = 40;
        int buttonWidth = 150;
        int spacing = 24;

        // Enabled toggle
        enabledButton = CycleButton.onOffBuilder(config.enabled)
                .create(centerX - buttonWidth - 5, y, buttonWidth, 20,
                        Component.translatable("config.fancydamageindicatormod.enabled"),
                        (button, value) -> config.enabled = value);
        this.addRenderableWidget(enabledButton);

        // Animation toggle
        animationButton = CycleButton.onOffBuilder(config.enableAnimation)
                .create(centerX + 5, y, buttonWidth, 20,
                        Component.translatable("config.fancydamageindicatormod.animation"),
                        (button, value) -> config.enableAnimation = value);
        this.addRenderableWidget(animationButton);

        y += spacing;

        // Heal indicator toggle
        healIndicatorButton = CycleButton.onOffBuilder(config.showHealIndicators)
                .create(centerX - buttonWidth - 5, y, buttonWidth, 20,
                        Component.translatable("config.fancydamageindicatormod.heal_indicator"),
                        (button, value) -> config.showHealIndicators = value);
        this.addRenderableWidget(healIndicatorButton);

        // Damage indicator toggle
        damageIndicatorButton = CycleButton.onOffBuilder(config.showDamageIndicators)
                .create(centerX + 5, y, buttonWidth, 20,
                        Component.translatable("config.fancydamageindicatormod.damage_indicator"),
                        (button, value) -> config.showDamageIndicators = value);
        this.addRenderableWidget(damageIndicatorButton);

        y += spacing;

        // Critical indicator toggle
        criticalIndicatorButton = CycleButton.onOffBuilder(config.showCriticalIndicators)
                .create(centerX - buttonWidth - 5, y, buttonWidth, 20,
                        Component.translatable("config.fancydamageindicatormod.critical_indicator"),
                        (button, value) -> config.showCriticalIndicators = value);
        this.addRenderableWidget(criticalIndicatorButton);

        // See through toggle
        seeThroughButton = CycleButton.onOffBuilder(config.seeThrough)
                .create(centerX + 5, y, buttonWidth, 20,
                        Component.translatable("config.fancydamageindicatormod.see_through"),
                        (button, value) -> config.seeThrough = value);
        this.addRenderableWidget(seeThroughButton);

        y += spacing;

        // Shadow toggle
        shadowButton = CycleButton.onOffBuilder(config.hasShadow)
                .create(centerX - buttonWidth - 5, y, buttonWidth, 20,
                        Component.translatable("config.fancydamageindicatormod.shadow"),
                        (button, value) -> config.hasShadow = value);
        this.addRenderableWidget(shadowButton);

        y += spacing;

        // Lifetime field
        this.addRenderableWidget(Button.builder(
                Component.literal("Lifetime: "),
                button -> {
                }).pos(centerX - buttonWidth - 5, y).size(60, 20).build());

        lifetimeField = new EditBox(this.font, centerX - buttonWidth + 60, y, 85, 20,
                Component.translatable("config.fancydamageindicatormod.lifetime"));
        lifetimeField.setValue(String.valueOf(config.indicatorLifetimeTicks));
        lifetimeField.setFilter(s -> s.isEmpty() || s.matches("\\d+"));
        this.addRenderableWidget(lifetimeField);

        // Scale field
        this.addRenderableWidget(Button.builder(
                Component.literal("Scale: "),
                button -> {
                }).pos(centerX + 5, y).size(50, 20).build());

        scaleField = new EditBox(this.font, centerX + 60, y, 95, 20,
                Component.translatable("config.fancydamageindicatormod.scale"));
        scaleField.setValue(String.valueOf(config.textScale));
        scaleField.setFilter(s -> s.isEmpty() || s.matches("\\d*\\.?\\d*"));
        this.addRenderableWidget(scaleField);

        // Done button
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> {
            saveConfig();
            this.minecraft.setScreen(parent);
        }).pos(centerX - 100, this.height - 28).size(200, 20).build());
    }

    private void saveConfig() {
        try {
            if (!lifetimeField.getValue().isEmpty()) {
                config.indicatorLifetimeTicks = Integer.parseInt(lifetimeField.getValue());
            }
            if (!scaleField.getValue().isEmpty()) {
                config.textScale = Float.parseFloat(scaleField.getValue());
            }
        } catch (NumberFormatException e) {
            // Ignore invalid numbers, keep previous values
        }
        ModConfig.save();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }
}
