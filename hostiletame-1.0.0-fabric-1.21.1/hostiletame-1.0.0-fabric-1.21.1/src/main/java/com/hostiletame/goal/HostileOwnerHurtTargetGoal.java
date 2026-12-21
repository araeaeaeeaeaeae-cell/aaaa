package com.hostiletame.goal;

import com.hostiletame.api.TameMode;
import com.hostiletame.api.TameableHostile;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.TrackTargetGoal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;

import java.util.EnumSet;

public class HostileOwnerHurtTargetGoal extends TrackTargetGoal {
    private final TameableHostile tamed;
    private LivingEntity attacking;
    private int lastAttackTime;

    public HostileOwnerHurtTargetGoal(MobEntity mob) {
        super(mob, false);
        this.tamed = (TameableHostile) mob;
        this.setControls(EnumSet.of(Control.TARGET));
    }

    @Override
    public boolean canStart() {
        if (!tamed.hostiletame$isTamed() || tamed.hostiletame$getMode() == TameMode.STAY) {
            return false;
        }
        PlayerEntity owner = tamed.hostiletame$getOwnerPlayer();
        if (owner == null) return false;
        this.attacking = owner.getAttacking();
        int attackTime = owner.getLastAttackTime();
        return attackTime != this.lastAttackTime && tamed.hostiletame$canAttackTarget(attacking);
    }

    @Override
    public void start() {
        mob.setTarget(attacking);
        PlayerEntity owner = tamed.hostiletame$getOwnerPlayer();
        if (owner != null) {
            this.lastAttackTime = owner.getLastAttackTime();
        }
        super.start();
    }
}
