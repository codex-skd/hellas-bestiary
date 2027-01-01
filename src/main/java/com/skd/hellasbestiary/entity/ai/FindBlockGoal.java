package com.skd.hellasbestiary.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.LevelReader;

import java.util.EnumSet;

public abstract class FindBlockGoal extends Goal {

    protected final PathfinderMob creature;
    protected final int searchRadiusXZ;
    protected final int searchRadiusY;
    protected final int maxCooldown;
    protected int cooldown;
    protected BlockPos targetPos;

    public FindBlockGoal(final PathfinderMob entity, final int radius, final int cooldown) {
        this(entity, radius, radius / 2, cooldown);
    }

    public FindBlockGoal(final PathfinderMob entity, final int radiusXZ, final int radiusY, final int cooldownIn) {
        this.creature = entity;
        this.searchRadiusXZ = radiusXZ;
        this.searchRadiusY = radiusY;
        this.maxCooldown = cooldownIn;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        this.cooldown = this.maxCooldown;
        final LevelReader level = this.creature.level();
        final BlockPos center = this.creature.blockPosition();
        for (int i = 0; i < 20; i++) {
            final BlockPos pos = center.offset(
                    this.creature.getRandom().nextInt(this.searchRadiusXZ * 2 + 1) - this.searchRadiusXZ,
                    this.creature.getRandom().nextInt(this.searchRadiusY * 2 + 1) - this.searchRadiusY,
                    this.creature.getRandom().nextInt(this.searchRadiusXZ * 2 + 1) - this.searchRadiusXZ);
            if (isTargetBlock(level, pos)) {
                this.targetPos = pos;
                return true;
            }
        }
        return false;
    }

    @Override
    public void start() {
        if (this.targetPos != null) {
            this.onFoundBlock(this.creature.level(), this.targetPos);
        }
    }

    public abstract boolean isTargetBlock(final LevelReader worldIn, final BlockPos pos);

    public abstract void onFoundBlock(final LevelReader worldIn, final BlockPos target);
}
