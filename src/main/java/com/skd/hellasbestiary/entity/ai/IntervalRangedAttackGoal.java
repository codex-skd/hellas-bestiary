package com.skd.hellasbestiary.entity.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;

import java.util.EnumSet;

public class IntervalRangedAttackGoal<T extends Mob & RangedAttackMob> extends Goal {

    protected final T entity;
    protected final int maxDuration;
    protected final int maxCooldown;
    protected final int interval;
    protected final float minRangeSq;
    protected final float maxRangeSq;
    protected int progressTimer;
    protected int cooldown;

    public IntervalRangedAttackGoal(final T entityIn, final int interval, final int count, final int maxCooldownIn, final float maxRange) {
        this(entityIn, interval, count, maxCooldownIn, 0.0F, maxRange);
    }

    public IntervalRangedAttackGoal(final T entityIn, final int interval, final int count, final int maxCooldownIn, final float minRange, final float maxRange) {
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        this.entity = entityIn;
        this.maxDuration = interval * count;
        this.maxCooldown = maxCooldownIn;
        this.interval = interval;
        this.minRangeSq = minRange * minRange;
        this.maxRangeSq = maxRange * maxRange;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        final LivingEntity target = this.entity.getTarget();
        if (target == null || !target.isAlive() || !this.entity.hasLineOfSight(target)) {
            return false;
        }
        return isWithinRange(target);
    }

    @Override
    public boolean canContinueToUse() {
        return this.progressTimer > 0 && this.entity.getTarget() != null && this.entity.getTarget().isAlive()
                && isWithinRange(this.entity.getTarget());
    }

    @Override
    public void start() {
        this.progressTimer = 1;
        this.cooldown = this.maxCooldown;
    }

    @Override
    public void tick() {
        final LivingEntity target = this.entity.getTarget();
        if (target == null) {
            return;
        }
        this.entity.getNavigation().stop();
        this.entity.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (this.progressTimer++ >= this.maxDuration) {
            this.progressTimer = 0;
            this.cooldown = this.maxCooldown;
            return;
        }
        if (this.progressTimer % this.interval == 0) {
            this.entity.performRangedAttack(target, 0.1F);
        }
    }

    protected boolean isWithinRange(final LivingEntity target) {
        final double distanceSq = this.entity.distanceToSqr(target);
        return distanceSq >= this.minRangeSq && distanceSq <= this.maxRangeSq;
    }
}
