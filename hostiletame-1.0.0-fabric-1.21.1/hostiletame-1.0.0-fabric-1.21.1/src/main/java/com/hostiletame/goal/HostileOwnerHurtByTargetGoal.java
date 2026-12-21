package com.hostiletame.goal;

import com.hostiletame.api.TameMode;
import com.hostiletame.api.TameableHostile;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.TrackTargetGoal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;

import java.util.EnumSet;

public class HostileOwnerHurtByTargetGoal extends TrackTargetGoal {
    private final TameableHostile tamed;
    private LivingEntity attacker;
    private int lastAttackedTime;

    public HostileOwnerHurtByTargetGoal(MobEntity mob) {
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
        this.attacker = owner.getAttacker();
        int attackedTime = owner.getLastAttackedTime();
        return attackedTime != this.lastAttackedTime && tamed.hostiletame$canAttackTarget(attacker);
    }

    @Override
    public void start() {
        mob.setTarget(attacker);
        PlayerEntity owner = tamed.hostiletame$getOwnerPlayer();
        if (owner != null) {
            this.lastAttackedTime = owner.getLastAttackedTime();
        }
        super.start();
    }
}
