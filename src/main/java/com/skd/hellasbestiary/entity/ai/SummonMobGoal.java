package com.skd.hellasbestiary.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;

import java.util.EnumSet;

public class SummonMobGoal<T extends Mob> extends Goal {

    protected final PathfinderMob summoner;
    protected final EntityType<? extends T> mobEntityType;
    protected final int maxDuration;
    protected final int maxCooldown;
    protected final int count;
    protected int progressTimer;
    protected int cooldown;

    public SummonMobGoal(final PathfinderMob entity, final int duration, final int cooldown, final EntityType<? extends T> entityType) {
        this(entity, duration, cooldown, entityType, 1);
    }

    public SummonMobGoal(final PathfinderMob entity, final int duration, final int cooldown, final EntityType<? extends T> entityType, final int mobCount) {
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        this.summoner = entity;
        this.mobEntityType = entityType;
        this.maxDuration = duration;
        this.maxCooldown = cooldown;
        this.count = mobCount;
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        if (this.summoner.getTarget() == null) {
            return false;
        }
        this.cooldown = this.maxCooldown;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.progressTimer > 0 && this.summoner.getTarget() != null;
    }

    @Override
    public void start() {
        this.progressTimer = 1;
    }

    @Override
    public void tick() {
        final LivingEntity target = this.summoner.getTarget();
        if (target == null) {
            return;
        }
        this.summoner.getNavigation().stop();
        this.summoner.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, target.position());
        if (this.progressTimer++ >= this.maxDuration) {
            for (int i = 0; i < this.count; i++) {
                final T mob = summonMob();
                if (mob != null) {
                    this.onSummonMob(mob);
                }
            }
            this.progressTimer = 0;
            this.cooldown = this.maxCooldown;
        }
    }

    protected T summonMob() {
        final Level level = this.summoner.level();
        final T mob = this.mobEntityType.create(level, EntitySpawnReason.MOB_SUMMONED);
        if (mob == null) {
            return null;
        }
        final BlockPos pos = this.summoner.blockPosition();
        mob.copyPosition(this.summoner);
        if (mob instanceof final PathfinderMob pathfinder) {
            pathfinder.setTarget(this.summoner.getTarget());
        }
        mob.setLastHurtByMob(this.summoner.getTarget());
        if (level instanceof ServerLevel serverLevel) {
            mob.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(pos), EntitySpawnReason.MOB_SUMMONED, null);
        }
        level.addFreshEntity(mob);
        return mob;
    }

    protected void onSummonMob(final T mobEntity) {
    }
}
