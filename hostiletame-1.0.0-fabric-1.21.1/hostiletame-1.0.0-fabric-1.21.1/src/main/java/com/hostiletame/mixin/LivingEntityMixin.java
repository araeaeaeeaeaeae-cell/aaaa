package com.hostiletame.mixin;

import com.hostiletame.api.TameableHostile;
import com.hostiletame.config.HostileTameConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void hostiletame$cancelFriendlyFire(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        Entity attacker = source.getAttacker();
        LivingEntity victim = (LivingEntity) (Object) this;
        HostileTameConfig cfg = HostileTameConfig.get();

        // Owner cannot accidentally hurt their own tamed mob
        if (cfg.protectFromOwnerDamage && victim instanceof TameableHostile tamedVictim && tamedVictim.hostiletame$isTamed()) {
            if (attacker instanceof LivingEntity livingAttacker && tamedVictim.hostiletame$isOwnedBy(livingAttacker)) {
                cir.setReturnValue(false);
                return;
            }
        }

        // Tamed mob cannot hurt its owner or fellow tamed allies
        if (cfg.protectAlliesFromFriendlyFire && attacker instanceof TameableHostile tamedAttacker && tamedAttacker.hostiletame$isTamed()) {
            if (!tamedAttacker.hostiletame$canAttackTarget(victim)) {
                cir.setReturnValue(false);
            }
        }
    }
}
