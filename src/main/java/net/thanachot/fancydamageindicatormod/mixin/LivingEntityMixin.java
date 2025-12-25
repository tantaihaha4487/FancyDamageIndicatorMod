package net.thanachot.fancydamageindicatormod.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.thanachot.fancydamageindicatormod.listener.HealListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin to detect healing events on living entities.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    private float fancyDamageIndicator$previousHealth = -1;

    /**
     * Capture health before heal is applied.
     */
    @Inject(method = "heal", at = @At("HEAD"))
    private void onHealStart(float amount, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        this.fancyDamageIndicator$previousHealth = self.getHealth();
    }

    /**
     * After heal is applied, check if health actually increased.
     */
    @Inject(method = "heal", at = @At("RETURN"))
    private void onHealEnd(float amount, CallbackInfo ci) {
        if (amount <= 0 || this.fancyDamageIndicator$previousHealth < 0)
            return;

        LivingEntity self = (LivingEntity) (Object) this;
        HealListener.checkHealing(self, this.fancyDamageIndicator$previousHealth);
        this.fancyDamageIndicator$previousHealth = -1;
    }
}
