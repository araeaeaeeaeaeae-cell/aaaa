package com.hostiletame.mixin;

import com.hostiletame.api.TameMode;
import com.hostiletame.api.TameableHostile;
import com.hostiletame.config.HostileTameConfig;
import com.hostiletame.goal.HostileDefendTargetGoal;
import com.hostiletame.goal.HostileFollowOwnerGoal;
import com.hostiletame.goal.HostileOwnerHurtByTargetGoal;
import com.hostiletame.goal.HostileOwnerHurtTargetGoal;
import com.hostiletame.goal.HostileSitGoal;
import com.hostiletame.goal.HostileWanderGoal;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(MobEntity.class)
public abstract class MobEntityMixin extends LivingEntity implements TameableHostile {
    @Shadow @Final protected GoalSelector goalSelector;
    @Shadow @Final protected GoalSelector targetSelector;

    @Unique @Nullable private UUID hostiletame$ownerUuid;
    @Unique private TameMode hostiletame$mode = TameMode.FOLLOW;
    @Unique private boolean hostiletame$goalsAdded = false;

    protected MobEntityMixin(EntityType<? extends LivingEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    public boolean hostiletame$isTamed() {
        return this.hostiletame$ownerUuid != null;
    }

    @Override
    @Nullable
    public UUID hostiletame$getOwnerUuid() {
        return this.hostiletame$ownerUuid;
    }

    @Override
    public void hostiletame$setOwner(@Nullable UUID ownerUuid) {
        this.hostiletame$ownerUuid = ownerUuid;
        if (ownerUuid != null) {
            this.hostiletame$initCompanionGoals();
        }
    }

    @Override
    public TameMode hostiletame$getMode() {
        return this.hostiletame$mode;
    }

    @Override
    public void hostiletame$setMode(TameMode mode) {
        this.hostiletame$mode = mode != null ? mode : TameMode.FOLLOW;
    }

    @Override
    public void hostiletame$initCompanionGoals() {
        if (this.hostiletame$goalsAdded || this.getWorld().isClient) {
            return;
        }
        MobEntity self = (MobEntity) (Object) this;
        this.goalSelector.add(0, new HostileSitGoal(self));
        this.goalSelector.add(1, new HostileFollowOwnerGoal(self, 1.15));
        if (self instanceof PathAwareEntity pathAware) {
            this.goalSelector.add(3, new HostileWanderGoal(pathAware, 0.95));
        }
        this.targetSelector.add(0, new HostileOwnerHurtByTargetGoal(self));
        this.targetSelector.add(1, new HostileOwnerHurtTargetGoal(self));
        this.targetSelector.add(2, new HostileDefendTargetGoal(self));
        this.hostiletame$goalsAdded = true;
    }

    @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
    private void hostiletame$preventFriendlyTarget(@Nullable LivingEntity target, CallbackInfo ci) {
        if (this.hostiletame$isTamed() && target != null && !this.hostiletame$canAttackTarget(target)) {
            ci.cancel();
        }
    }

    @Inject(method = "isAffectedByDaylight", at = @At("HEAD"), cancellable = true)
    private void hostiletame$protectTamedFromSunlight(CallbackInfoReturnable<Boolean> cir) {
        if (this.hostiletame$isTamed() && HostileTameConfig.get().undeadSunlightProtection) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void hostiletame$writeNbt(NbtCompound nbt, CallbackInfo ci) {
        if (this.hostiletame$ownerUuid != null) {
            nbt.putUuid("HostileTameOwner", this.hostiletame$ownerUuid);
            nbt.putString("HostileTameMode", this.hostiletame$mode.name());
        }
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void hostiletame$readNbt(NbtCompound nbt, CallbackInfo ci) {
        if (nbt.containsUuid("HostileTameOwner")) {
            this.hostiletame$ownerUuid = nbt.getUuid("HostileTameOwner");
            this.hostiletame$mode = TameMode.fromString(nbt.getString("HostileTameMode"));
            this.hostiletame$initCompanionGoals();
        }
    }
}
