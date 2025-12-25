package net.thanachot.fancydamageindicatormod.mixin;

import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.thanachot.fancydamageindicatormod.hologram.HologramManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerEntity.class)
public class ServerEntityMixin {

    @Shadow
    @Final
    private Entity entity;

    @Inject(method = "addPairing", at = @At("HEAD"), cancellable = true)
    private void onAddPairing(ServerPlayer player, CallbackInfo ci) {
        // Check if this entity is a damage indicator with a specific owner
        if (HologramManager.shouldHideFrom(entity.getId(), player.getUUID())) {
            ci.cancel();
        }
    }
}
