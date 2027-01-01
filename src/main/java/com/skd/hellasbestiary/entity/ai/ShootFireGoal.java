package com.skd.hellasbestiary.entity.ai;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class ShootFireGoal extends Goal {

    protected final Mob entity;
    private final int maxCooldown;
    private final int maxDuration;
    private final double range;
    private int progressTimer;
    private int cooldown;

    public ShootFireGoal(final Mob entity, final int duration, final int maxCooldown, final double range) {
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        this.entity = entity;
        this.maxCooldown = maxCooldown;
        this.maxDuration = duration;
        this.range = range;
    }

    protected LivingEntity getTarget() {
        return this.entity.getTarget();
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
        if (target == null || !target.isAlive() || target.distanceToSqr(this.entity) > this.range * this.range) {
            return false;
        }
        return this.entity.hasLineOfSight(target);
    }

    @Override
    public boolean canContinueToUse() {
        return this.progressTimer > 0 && this.entity.getTarget() != null && this.entity.getTarget().isAlive();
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
        this.entity.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (this.progressTimer++ >= this.maxDuration) {
            this.setFireToIntersectingEntities(this.entity.getEyePosition(1.0F), target.getEyePosition(1.0F), 0.5D, 4);
            this.progressTimer = 0;
        } else if (this.progressTimer > 18 && this.progressTimer % 7 == 0) {
            this.setFireToIntersectingEntities(this.entity.getEyePosition(1.0F), target.getEyePosition(1.0F), 0.5D, 3);
        }
    }

    @Override
    public void stop() {
        this.progressTimer = 0;
    }

    private void setFireToIntersectingEntities(final Vec3 startPos, final Vec3 endPos, final double radius, final int fireTime) {
        final Level level = this.entity.level();
        final Vec3 ray = endPos.subtract(startPos);
        final int steps = Mth.ceil(ray.length());
        final Vec3 step = ray.normalize().scale(0.5D);
        Vec3 pos = startPos;
        for (int i = 0; i < steps * 2; i++) {
            final AABB aabb = new AABB(pos, pos).inflate(radius);
            for (final Entity e : level.getEntities(this.entity, aabb, e -> e instanceof LivingEntity && e != this.entity)) {
                e.igniteForSeconds(fireTime);
            }
            pos = pos.add(step);
        }
    }
}
