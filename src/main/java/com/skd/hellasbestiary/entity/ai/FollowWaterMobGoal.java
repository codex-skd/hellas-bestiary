package com.skd.hellasbestiary.entity.ai;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;

public class FollowWaterMobGoal extends Goal {

    private final Mob mob;
    private final Predicate<Mob> followPredicate;
    @Nullable
    private Mob followingMob;
    private final double speedModifier;
    private final PathNavigation navigation;
    private int timeToRecalcPath;
    private final float stopDistance;
    private final float areaSize;

    public FollowWaterMobGoal(final Mob mob, final Class<? extends Mob> clazz, final double speedMultiplier,
                              final float stopDistance, final float areaSize) {
        this.mob = mob;
        this.followPredicate = e -> e != mob && e.getClass() == clazz && !e.isInvisible();
        this.speedModifier = speedMultiplier;
        this.navigation = mob.getNavigation();
        this.stopDistance = stopDistance;
        this.areaSize = areaSize;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        final List<Mob> list = this.mob.level().getEntitiesOfClass(Mob.class,
                this.mob.getBoundingBox().inflate(this.areaSize, this.areaSize / 2.0F, this.areaSize), this.followPredicate);
        if (list.isEmpty()) {
            return false;
        }
        this.followingMob = list.get(0);
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.followingMob != null && this.followingMob.isAlive()
                && this.followingMob.distanceToSqr(this.mob) > this.stopDistance * this.stopDistance;
    }

    @Override
    public void start() {
        this.timeToRecalcPath = 0;
    }

    @Override
    public void stop() {
        this.followingMob = null;
        this.navigation.stop();
    }

    @Override
    public void tick() {
        if (this.followingMob == null || this.mob.isLeashed()) {
            return;
        }
        this.mob.getLookControl().setLookAt(this.followingMob, 10.0F, (float) this.mob.getMaxHeadXRot());
        if (--this.timeToRecalcPath > 0) {
            return;
        }
        this.timeToRecalcPath = this.adjustedTickDelay(10);
        if (this.mob.distanceToSqr(this.followingMob) > this.stopDistance * 4.0F) {
            this.navigation.moveTo(this.followingMob, this.speedModifier);
        } else {
            this.navigation.stop();
            final double dx = this.followingMob.getX() - this.mob.getX();
            final double dz = this.followingMob.getZ() - this.mob.getZ();
            final double distance = Math.sqrt(dx * dx + dz * dz);
            if (distance > 0.01D) {
                this.mob.setDeltaMovement(this.mob.getDeltaMovement().add(dx / distance * 0.02D, 0.0D, dz / distance * 0.02D));
            }
        }
    }
}
