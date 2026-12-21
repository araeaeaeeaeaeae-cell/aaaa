package com.hostiletame.goal;

import com.hostiletame.api.TameMode;
import com.hostiletame.api.TameableHostile;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.MobEntity;

import java.util.EnumSet;

public class HostileSitGoal extends Goal {
    private final MobEntity mob;
    private final TameableHostile tamed;

    public HostileSitGoal(MobEntity mob) {
        this.mob = mob;
        this.tamed = (TameableHostile) mob;
        this.setControls(EnumSet.of(Control.MOVE, Control.JUMP));
    }

    @Override
    public boolean canStart() {
        return tamed.hostiletame$isTamed() && tamed.hostiletame$getMode() == TameMode.STAY;
    }

    @Override
    public boolean shouldContinue() {
        return tamed.hostiletame$isTamed() && tamed.hostiletame$getMode() == TameMode.STAY;
    }

    @Override
    public void start() {
        mob.getNavigation().stop();
        mob.setVelocity(0, mob.getVelocity().y, 0);
    }

    @Override
    public void tick() {
        mob.getNavigation().stop();
    }
}
