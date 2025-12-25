package net.thanachot.fancydamageindicatormod.hologram;

import net.minecraft.world.entity.Display;

import com.mojang.math.Transformation;
import org.joml.Vector3f;
import org.joml.Quaternionf;

/**
 * Represents an individual damage indicator hologram with animation state.
 */
public class DamageHologram {

    private final Display.TextDisplay entity;

    private final HologramManager.IndicatorType type;
    private final int maxLifetime;
    private final boolean animated;
    private final boolean fadeEnabled;
    private final int fadeStartTick;
    private final float gravity;

    private int age = 0;

    private float currentX = 0;
    private float currentY = 0;
    private float currentZ = 0;
    private float velX;
    private float velY;
    private float velZ;
    private boolean removed = false;

    public DamageHologram(
            Display.TextDisplay entity,

            HologramManager.IndicatorType type,
            int maxLifetime,
            boolean animated,
            float bounceStrength,
            float gravity,
            float horizontalSpread,
            boolean fadeEnabled,
            int fadeStartTick) {
        this.entity = entity;

        this.type = type;
        this.maxLifetime = maxLifetime;
        this.animated = animated;
        this.fadeEnabled = fadeEnabled;
        this.fadeStartTick = fadeStartTick;
        this.gravity = gravity;

        // Initial velocity (Pop Impulse)
        // Default 0.05f * 6.0f = 0.3f
        this.velY = bounceStrength * 6.0f;

        // Random horizontal velocity (fountain effect)
        this.velX = (float) (Math.random() - 0.5f) * horizontalSpread;
        this.velZ = (float) (Math.random() - 0.5f) * horizontalSpread;
    }

    private static final float OVERSHOOT_AMOUNT = 1.70158f;
    private static final float ANIMATION_DURATION_TICKS = 6.0f;
    private static final float DRAG_FACTOR = 0.91f;
    private static final float TERMINAL_VELOCITY = -0.2f;
    private static final int INTERPOLATION_DURATION = 2; // Smooth out 20Hz ticks

    // ... inside class ...

    public void tick() {
        if (removed || !entity.isAlive()) {
            return;
        }

        age++;

        if (animated) {
            float scale = calculateScale();

            // Physics Update (Fountain/Bounce)
            currentX += velX;
            currentY += velY;
            currentZ += velZ;

            // Gravity
            velY -= gravity;

            // Drag (Air resistance)
            velX *= DRAG_FACTOR;
            velZ *= DRAG_FACTOR;

            // Terminal velocity
            if (velY < TERMINAL_VELOCITY) {
                velY = TERMINAL_VELOCITY;
            }

            // Use Transformation for smooth client-side interpolation
            entity.setTransformationInterpolationDuration(INTERPOLATION_DURATION);

            Vector3f translation = new Vector3f(currentX, currentY, currentZ);
            Vector3f scaleVec = new Vector3f(scale, scale, scale);
            Quaternionf leftRot = new Quaternionf();
            Quaternionf rightRot = new Quaternionf();

            entity.setTransformation(new Transformation(translation, leftRot, scaleVec, rightRot));
        }
    }

    private float calculateScale() {
        float scale = 1.0f;

        // Elastic Pop-in animation (Back/Overshoot easing)
        if (age <= ANIMATION_DURATION_TICKS) {
            float t = age / ANIMATION_DURATION_TICKS;
            float c3 = OVERSHOOT_AMOUNT + 1;
            scale = 1 + c3 * (float) Math.pow(t - 1, 3) + OVERSHOOT_AMOUNT * (float) Math.pow(t - 1, 2);

            // Ensure it starts at 0
            if (age == 0)
                scale = 0;
        }

        // Fade/Shrink out animation
        if (fadeEnabled && age > fadeStartTick) {
            float t = (float) (age - fadeStartTick) / (maxLifetime - fadeStartTick);
            t = Math.max(0, Math.min(1, t));
            scale *= (1.0f - t);
        }
        return scale;
    }

    /**
     * Checks if this hologram has exceeded its lifetime.
     */
    public boolean isExpired() {
        return age >= maxLifetime;
    }

    /**
     * Checks if the underlying entity is still valid.
     */
    public boolean isValid() {
        return entity != null && entity.isAlive() && !removed;
    }

    /**
     * Removes the hologram entity from the world.
     */
    public void remove() {
        if (!removed && entity != null && entity.isAlive()) {
            entity.discard();
            removed = true;
        }
    }

    public HologramManager.IndicatorType getType() {
        return type;
    }

    public int getAge() {
        return age;
    }

    public Display.TextDisplay getEntity() {
        return entity;
    }
}
