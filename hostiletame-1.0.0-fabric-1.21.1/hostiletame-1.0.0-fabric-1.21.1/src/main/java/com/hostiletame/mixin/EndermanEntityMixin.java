package com.hostiletame.mixin;

import com.hostiletame.api.TameableHostile;
import com.hostiletame.config.HostileTameConfig;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EndermanEntity.class)
public abstract class EndermanEntityMixin {
    @Inject(method = "isPlayerStaring", at = @At("HEAD"), cancellable = true)
    private void hostiletame$ignoreOwnerStare(PlayerEntity player, CallbackInfoReturnable<Boolean> cir) {
        EndermanEntity self = (EndermanEntity) (Object) this;
        if (self instanceof TameableHostile tamed && tamed.hostiletame$isOwnedBy(player)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "teleportRandomly", at = @At("HEAD"), cancellable = true)
    private void hostiletame$stopRandomWarp(CallbackInfoReturnable<Boolean> cir) {
        EndermanEntity self = (EndermanEntity) (Object) this;
        if (self instanceof TameableHostile tamed
                && tamed.hostiletame$isTamed()
                && HostileTameConfig.get().preventEndermanRandomTeleport) {
            cir.setReturnValue(false);
        }
    }
}
