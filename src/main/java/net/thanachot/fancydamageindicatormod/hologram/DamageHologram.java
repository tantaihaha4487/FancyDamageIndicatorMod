package net.thanachot.fancydamageindicatormod.hologram;

import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.Vec3;
import com.mojang.math.Transformation;
import org.joml.Vector3f;
import org.joml.Quaternionf;

/**
 * Represents an individual damage indicator hologram with animation state.
 */
public class DamageHologram {

    private final Display.TextDisplay entity;
    private final Vec3 startPosition;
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
            Vec3 startPosition,
            HologramManager.IndicatorType type,
            int maxLifetime,
            boolean animated,
            float bounceStrength,
            float gravity,
            float horizontalSpread,
            boolean fadeEnabled,
            int fadeStartTick) {
        this.entity = entity;
        this.startPosition = startPosition;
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

    /**
     * Called every tick to update animation.
     */
    public void tick() {
        if (removed || !entity.isAlive()) {
            return;
        }

        age++;

        if (animated) {
            // Calculate animation progress factors
            float scale = 1.0f;

            // Elastic Pop-in animation (Back/Overshoot easing)
            if (age <= 4) {
                float t = age / 4.0f;
                // Overshoot function: returns > 1.0 then settles to 1.0
                // c1 = 1.70158 (amount of overshoot)
                float c1 = 1.70158f;
                float c3 = c1 + 1;
                scale = 1 + c3 * (float) Math.pow(t - 1, 3) + c1 * (float) Math.pow(t - 1, 2);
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

            // Physics Update (Fountain/Bounce)
            currentX += velX;
            currentY += velY;
            currentZ += velZ;

            // Gravity
            velY -= gravity; // Configurable gravity

            // Drag (Air resistance)
            velX *= 0.91f;
            velZ *= 0.91f;

            // Terminal velocity
            if (velY < -0.2f) {
                velY = -0.2f;
            }

            // Use Transformation for smooth client-side interpolation
            // We set the interpolation duration to 1 tick so it smoothly transitions to
            // this new state
            entity.setTransformationInterpolationDuration(1);

            Vector3f translation = new Vector3f(currentX, currentY, currentZ);
            Vector3f scaleVec = new Vector3f(scale, scale, scale);
            Quaternionf leftRot = new Quaternionf();
            Quaternionf rightRot = new Quaternionf();

            entity.setTransformation(new Transformation(translation, leftRot, scaleVec, rightRot));
        }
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
