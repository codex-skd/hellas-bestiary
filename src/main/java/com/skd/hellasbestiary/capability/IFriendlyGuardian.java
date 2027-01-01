package com.skd.hellasbestiary.capability;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;

public interface IFriendlyGuardian {

    void setEnabled(boolean enabled);

    boolean isEnabled();

    default boolean isNeutralTowardPlayer(final PathfinderMob mob, final Player player) {
        return isEnabled() && player != mob.getLastHurtByMob();
    }
}
