package com.hostiletame.goal;

import com.hostiletame.api.TameMode;
import com.hostiletame.api.TameableHostile;
import com.hostiletame.config.HostileTameConfig;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;

public class HostileDefendTargetGoal extends ActiveTargetGoal<HostileEntity> {
    private final TameableHostile tamed;

    public HostileDefendTargetGoal(MobEntity mob) {
        super(
                mob,
                HostileEntity.class,
                10,
                true,
                false,
                candidate -> mob instanceof TameableHostile ownerTamed
                        && ownerTamed.hostiletame$canAttackTarget(candidate)
                        && !(candidate instanceof TameableHostile other && other.hostiletame$isTamed()
                        && ownerTamed.hostiletame$sharesOwnerWith(candidate))
        );
        this.tamed = (TameableHostile) mob;
    }

    @Override
    public boolean canStart() {
        if (!HostileTameConfig.get().proactiveHostileTargeting) {
            return false;
        }
        if (!tamed.hostiletame$isTamed() || tamed.hostiletame$getMode() == TameMode.STAY) {
            return false;
        }
        return super.canStart();
    }
}
