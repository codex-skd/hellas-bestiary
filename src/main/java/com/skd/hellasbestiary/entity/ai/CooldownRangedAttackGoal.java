package com.skd.hellasbestiary.entity.ai;

import com.skd.hellasbestiary.entity.util.HasCustomCooldown;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;

public class CooldownRangedAttackGoal<T extends PathfinderMob & HasCustomCooldown & RangedAttackMob> extends RangedAttackGoal {

    protected final T entity;
    protected final int cooldown;

    public CooldownRangedAttackGoal(final T entity, final int interval, final float attackDistance, final int cooldown) {
        super(entity, 1.0D, interval, attackDistance);
        this.entity = entity;
        this.cooldown = cooldown;
    }

    @Override
    public boolean canUse() {
        return this.entity.hasNoCustomCooldown() && super.canUse();
    }

    @Override
    public void start() {
        super.start();
        this.entity.setCustomCooldown(this.cooldown);
    }
}
