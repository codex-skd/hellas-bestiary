package com.skd.hellasbestiary.entity.ai;

import com.skd.hellasbestiary.entity.util.TradingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.EnumSet;

public class TradeWithPlayerGoal<T extends PathfinderMob & TradingMob> extends Goal {

    protected final T entity;
    protected final int maxThinkingTime;
    protected int thinkingTime;

    public TradeWithPlayerGoal(final T entity, final int maxThinkingTimeIn) {
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        this.entity = entity;
        this.maxThinkingTime = maxThinkingTimeIn;
    }

    @Override
    public boolean canUse() {
        return !entity.isAggressive()
                && !entity.getOffhandItem().isEmpty()
                && entity.getOffhandItem().is(entity.getTradeTag());
    }

    @Override
    public void start() {
        this.thinkingTime = 0;
        this.entity.getNavigation().stop();
    }

    @Override
    public boolean canContinueToUse() {
        return this.thinkingTime < this.maxThinkingTime;
    }

    @Override
    public void tick() {
        final LivingEntity lookTarget = this.entity.getTradingPlayer();
        if (lookTarget != null) {
            this.entity.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, lookTarget.position());
        } else {
            this.entity.setXRot(45.0F);
        }
        if (++this.thinkingTime >= this.maxThinkingTime) {
            final Player player = entity.getTradingPlayer();
            entity.trade(entity, player, entity.getOffhandItem());
        }
    }
}
