package com.hostiletame.mixin;

import com.hostiletame.api.TameableHostile;
import com.hostiletame.config.HostileTameConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.util.hit.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PersistentProjectileEntity.class)
public abstract class PersistentProjectileEntityMixin {
    @Inject(method = "onEntityHit", at = @At("HEAD"), cancellable = true)
    private void hostiletame$skipFriendlyProjectileHit(EntityHitResult entityHitResult, CallbackInfo ci) {
        if (!HostileTameConfig.get().protectAlliesFromFriendlyFire) {
            return;
        }
        PersistentProjectileEntity projectile = (PersistentProjectileEntity) (Object) this;
        Entity owner = projectile.getOwner();
        Entity hitEntity = entityHitResult.getEntity();
        if (owner instanceof TameableHostile tamedOwner
                && tamedOwner.hostiletame$isTamed()
                && hitEntity instanceof LivingEntity livingTarget
                && !tamedOwner.hostiletame$canAttackTarget(livingTarget)) {
            ci.cancel();
        }
    }
}
