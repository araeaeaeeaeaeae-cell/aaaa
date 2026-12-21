package com.hostiletame.api;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public interface TameableHostile {
    boolean hostiletame$isTamed();

    @Nullable
    UUID hostiletame$getOwnerUuid();

    void hostiletame$setOwner(@Nullable UUID ownerUuid);

    TameMode hostiletame$getMode();

    void hostiletame$setMode(TameMode mode);

    void hostiletame$initCompanionGoals();

    @Nullable
    default PlayerEntity hostiletame$getOwnerPlayer() {
        UUID owner = hostiletame$getOwnerUuid();
        if (owner == null || !(this instanceof Entity entity)) {
            return null;
        }
        if (entity.getWorld() instanceof ServerWorld serverWorld) {
            return serverWorld.getServer().getPlayerManager().getPlayer(owner);
        }
        return entity.getWorld().getPlayerByUuid(owner);
    }

    default boolean hostiletame$isOwnedBy(@Nullable LivingEntity entity) {
        if (entity == null) return false;
        UUID owner = hostiletame$getOwnerUuid();
        return owner != null && owner.equals(entity.getUuid());
    }

    default boolean hostiletame$sharesOwnerWith(@Nullable LivingEntity other) {
        if (other instanceof TameableHostile otherTamed && otherTamed.hostiletame$isTamed()) {
            UUID myOwner = hostiletame$getOwnerUuid();
            UUID theirOwner = otherTamed.hostiletame$getOwnerUuid();
            return myOwner != null && myOwner.equals(theirOwner);
        }
        return false;
    }

    default boolean hostiletame$canAttackTarget(@Nullable LivingEntity target) {
        if (target == null || !target.isAlive()) return false;
        if (hostiletame$isOwnedBy(target)) return false;
        if (hostiletame$sharesOwnerWith(target)) return false;
        if (target instanceof net.minecraft.entity.passive.TameableEntity vanillaPet) {
            UUID owner = hostiletame$getOwnerUuid();
            if (owner != null && owner.equals(vanillaPet.getOwnerUuid())) {
                return false;
            }
        }
        return true;
    }
}
