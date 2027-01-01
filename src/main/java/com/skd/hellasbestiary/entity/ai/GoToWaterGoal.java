package com.skd.hellasbestiary.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import java.util.EnumSet;

public class GoToWaterGoal extends Goal {

    private final PathfinderMob mob;
    private double wantedX;
    private double wantedY;
    private double wantedZ;
    private final double speedModifier;
    private final boolean nightOnly;
    private final Level level;

    public GoToWaterGoal(final PathfinderMob mob, final double speed, final boolean nightOnly) {
        this.mob = mob;
        this.speedModifier = speed;
        this.nightOnly = nightOnly;
        this.level = mob.level();
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.nightOnly && !this.level.isDay()) {
            return false;
        }
        if (this.mob.isInWaterOrBubble()) {
            return false;
        }
        final BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 10; i++) {
            final int x = this.mob.getBlockX() + this.mob.getRandom().nextInt(20) - 10;
            final int y = this.mob.getBlockY() + this.mob.getRandom().nextInt(6) - 3;
            final int z = this.mob.getBlockZ() + this.mob.getRandom().nextInt(20) - 10;
            mutable.set(x, y, z);
            if (this.level.getBlockState(mutable).is(Blocks.WATER)) {
                this.wantedX = x;
                this.wantedY = y;
                this.wantedZ = z;
                return true;
            }
        }
        return false;
    }

    @Override
    public void start() {
        this.mob.getNavigation().moveTo(this.wantedX, this.wantedY, this.wantedZ, this.speedModifier);
    }

    @Override
    public boolean canContinueToUse() {
        return !this.mob.getNavigation().isDone() && !this.mob.isInWaterOrBubble();
    }
}
