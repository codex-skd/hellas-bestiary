package com.skd.hellasbestiary.entity.util;

import net.minecraft.nbt.CompoundTag;

public interface HasCustomCooldown {

    String KEY_COOLDOWN = "CustomCooldown";

    void setCustomCooldown(final int cooldown);

    int getCustomCooldown();

    default boolean hasNoCustomCooldown() {
        return getCustomCooldown() <= 0;
    }

    default void tickCustomCooldown() {
        final int cooldown = getCustomCooldown();
        if (cooldown > 0) {
            setCustomCooldown(cooldown - 1);
        }
    }

    default void saveCustomCooldown(final CompoundTag compound) {
        compound.putInt(KEY_COOLDOWN, getCustomCooldown());
    }

    default void readCustomCooldown(final CompoundTag compound) {
        if (compound.contains(KEY_COOLDOWN)) {
            setCustomCooldown(compound.getInt(KEY_COOLDOWN));
        }
    }
}
