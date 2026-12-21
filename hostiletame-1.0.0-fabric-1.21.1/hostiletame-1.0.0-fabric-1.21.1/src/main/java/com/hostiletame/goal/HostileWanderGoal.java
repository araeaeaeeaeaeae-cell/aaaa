package com.hostiletame.goal;

import com.hostiletame.api.TameMode;
import com.hostiletame.api.TameableHostile;
import com.hostiletame.config.HostileTameConfig;
import net.minecraft.entity.ai.NoPenaltyTargeting;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.util.math.Vec3d;

import java.util.EnumSet;

public class HostileWanderGoal extends Goal {
    private final PathAwareEntity mob;
    private final TameableHostile tamed;
    private final double speed;
    private double targetX;
    private double targetY;
    private double targetZ;

    public HostileWanderGoal(PathAwareEntity mob, double speed) {
        this.mob = mob;
        this.tamed = (TameableHostile) mob;
        this.speed = speed;
        this.setControls(EnumSet.of(Control.MOVE));
    }

    @Override
    public boolean canStart() {
        if (!tamed.hostiletame$isTamed() || tamed.hostiletame$getMode() != TameMode.WANDER) {
            return false;
        }
        if (mob.getRandom().nextInt(35) != 0) {
            return false;
        }
        int radius = HostileTameConfig.get().wanderRadius;
        Vec3d pos = NoPenaltyTargeting.find(mob, radius, 5);
        if (pos == null) {
            return false;
        }
        this.targetX = pos.x;
        this.targetY = pos.y;
        this.targetZ = pos.z;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        return tamed.hostiletame$isTamed()
                && tamed.hostiletame$getMode() == TameMode.WANDER
                && !mob.getNavigation().isIdle();
    }

    @Override
    public void start() {
        mob.getNavigation().startMovingTo(targetX, targetY, targetZ, speed);
    }

    @Override
    public void stop() {
        mob.getNavigation().stop();
    }
}
