package com.hostiletame.mixin;

import com.hostiletame.api.TameableHostile;
import com.hostiletame.config.HostileTameConfig;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreeperEntity.class)
public abstract class CreeperEntityMixin {
    @Shadow private int currentFuseTime;
    @Shadow private int explosionRadius;
    @Shadow public abstract void setFuseSpeed(int fuseSpeed);

    @Inject(method = "explode", at = @At("HEAD"), cancellable = true)
    private void hostiletame$safeCompanionBlast(CallbackInfo ci) {
        CreeperEntity self = (CreeperEntity) (Object) this;
        if (self instanceof TameableHostile tamed && tamed.hostiletame$isTamed() && HostileTameConfig.get().safeCreeperExplosion) {
            if (!self.getWorld().isClient) {
                // Zero-grief blast: damages wild targets, spares owner & allies via LivingEntityMixin, keeps Creeper alive
                self.getWorld().createExplosion(
                        self,
                        self.getX(),
                        self.getY(),
                        self.getZ(),
                        (float) this.explosionRadius,
                        World.ExplosionSourceType.NONE
                );
                this.currentFuseTime = 0;
                this.setFuseSpeed(-1);
            }
            ci.cancel();
        }
    }
}
