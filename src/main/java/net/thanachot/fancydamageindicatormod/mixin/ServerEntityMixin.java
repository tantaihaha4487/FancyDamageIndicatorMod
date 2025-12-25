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

import java.util.UUID;

@Mixin(ServerEntity.class)
public class ServerEntityMixin {

    @Shadow
    @Final
    private Entity entity;

    @Inject(method = "addPairing", at = @At("HEAD"), cancellable = true)
    private void onAddPairing(ServerPlayer player, CallbackInfo ci) {
        // Check if this entity is a damage indicator with a specific owner
        if (HologramManager.entityOwners.containsKey(entity.getId())) {
            UUID owner = HologramManager.entityOwners.get(entity.getId());
            // If owner is set, and this player is NOT the owner, cancel sending the packet
            // This effectively hides the entity from this player
            if (owner != null && !player.getUUID().equals(owner)) {
                ci.cancel();
            }
        }
    }
}
