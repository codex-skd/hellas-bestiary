package com.skd.hellasbestiary.capability;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;

public interface IFriendlyGuardian {

    ResourceLocation REGISTRY_NAME = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "friendly_guardian");

    String KEY_ENABLED = "Enabled";

    void setEnabled(boolean enabled);

    boolean isEnabled();

    default boolean isNeutralTowardPlayer(final PathfinderMob mob, final Player player) {
        return isEnabled() && player != mob.getLastHurtByMob();
    }

    default CompoundTag serializeNBT() {
        final CompoundTag tag = new CompoundTag();
        tag.putBoolean(KEY_ENABLED, isEnabled());
        return tag;
    }

    default void deserializeNBT(final CompoundTag tag) {
        setEnabled(tag.getBoolean(KEY_ENABLED));
    }
}
