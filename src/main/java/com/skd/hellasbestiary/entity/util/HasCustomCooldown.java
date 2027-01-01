package com.skd.hellasbestiary.entity.util;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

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

    default void saveCustomCooldown(final ValueOutput compound) {
        compound.putInt(KEY_COOLDOWN, getCustomCooldown());
    }

    default void readCustomCooldown(final ValueInput compound) {
        if (compound.getInt(KEY_COOLDOWN).isPresent()) {
            setCustomCooldown(compound.getIntOr(KEY_COOLDOWN, 0));
        }
    }
}
