package com.hostiletame.goal;

import com.hostiletame.api.TameMode;
import com.hostiletame.api.TameableHostile;
import com.hostiletame.config.HostileTameConfig;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;

import java.util.EnumSet;

public class HostileFollowOwnerGoal extends Goal {
    private final MobEntity mob;
    private final TameableHostile tamed;
    private final double speed;
    private PlayerEntity owner;
    private int updateCountdownTicks;

    public HostileFollowOwnerGoal(MobEntity mob, double speed) {
        this.mob = mob;
        this.tamed = (TameableHostile) mob;
        this.speed = speed;
        this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
    }

    @Override
    public boolean canStart() {
        if (!tamed.hostiletame$isTamed() || tamed.hostiletame$getMode() != TameMode.FOLLOW) {
            return false;
        }
        PlayerEntity player = tamed.hostiletame$getOwnerPlayer();
        if (player == null || player.isSpectator()) {
            return false;
        }
        double startDist = HostileTameConfig.get().followStartDistance;
        if (mob.squaredDistanceTo(player) < startDist * startDist) {
            return false;
        }
        this.owner = player;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        if (!tamed.hostiletame$isTamed() || tamed.hostiletame$getMode() != TameMode.FOLLOW || owner == null || !owner.isAlive()) {
            return false;
        }
        double stopDist = HostileTameConfig.get().followStopDistance;
        return mob.squaredDistanceTo(owner) > stopDist * stopDist;
    }

    @Override
    public void start() {
        this.updateCountdownTicks = 0;
    }

    @Override
    public void stop() {
        this.owner = null;
        mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (owner == null) return;
        mob.getLookControl().lookAt(owner, 10.0f, (float) mob.getMaxLookPitchChange());

        if (--this.updateCountdownTicks > 0) {
            return;
        }
        this.updateCountdownTicks = 10;

        double teleportDist = HostileTameConfig.get().teleportDistance;
        if (!mob.hasVehicle() && mob.squaredDistanceTo(owner) >= teleportDist * teleportDist) {
            tryTeleportNearOwner(owner);
        } else {
            mob.getNavigation().startMovingTo(owner, speed);
        }
    }

    private void tryTeleportNearOwner(LivingEntity targetOwner) {
        BlockPos base = targetOwner.getBlockPos();
        for (int attempt = 0; attempt < 10; attempt++) {
            int dx = mob.getRandom().nextBetween(-3, 3);
            int dy = mob.getRandom().nextBetween(-1, 1);
            int dz = mob.getRandom().nextBetween(-3, 3);
            if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) continue;
            BlockPos candidate = base.add(dx, dy, dz);
            if (mob.getWorld().getBlockState(candidate).isAir()
                    && mob.getWorld().getBlockState(candidate.up()).isAir()
                    && mob.getWorld().getBlockState(candidate.down()).isSolidBlock(mob.getWorld(), candidate.down())) {
                mob.refreshPositionAndAngles(candidate.getX() + 0.5, candidate.getY(), candidate.getZ() + 0.5, mob.getYaw(), mob.getPitch());
                mob.getNavigation().stop();
                return;
            }
        }
    }
}
