package com.skd.hellasbestiary.entity.ai;

import com.skd.hellasbestiary.entity.util.HasCustomCooldown;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

public class CooldownMeleeAttackGoal<T extends PathfinderMob & HasCustomCooldown> extends MeleeAttackGoal {

    protected final T entity;
    protected final int cooldown;

    public CooldownMeleeAttackGoal(final T entity, final double speedIn, final boolean useLongMemory, final int cooldown) {
        super(entity, speedIn, useLongMemory);
        this.entity = entity;
        this.cooldown = cooldown;
    }

    @Override
    protected void checkAndPerformAttack(final LivingEntity enemy) {
        if (this.entity.hasNoCustomCooldown()) {
            super.checkAndPerformAttack(enemy);
        }
    }

    @Override
    protected void resetAttackCooldown() {
        super.resetAttackCooldown();
        this.entity.setCustomCooldown(this.cooldown);
    }
}
