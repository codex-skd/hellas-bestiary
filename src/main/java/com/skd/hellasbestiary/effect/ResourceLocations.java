package com.skd.hellasbestiary.effect;

import net.minecraft.resources.ResourceLocation;

/**
 * Shared {@link ResourceLocation} ids for effect attribute modifiers.
 */
final class ResourceLocations {

    static final ResourceLocation CURSE_OF_CIRCE_HEALTH = create("curse_of_circe_health");
    static final ResourceLocation CURSE_OF_CIRCE_ATTACK = create("curse_of_circe_attack");
    static final ResourceLocation CURSE_OF_CIRCE_KNOCKBACK = create("curse_of_circe_knockback");
    static final ResourceLocation CURSE_OF_CIRCE_ATTACK_RANGE = create("curse_of_circe_attack_range");
    static final ResourceLocation CURSE_OF_CIRCE_REACH = create("curse_of_circe_reach");
    static final ResourceLocation CURSE_OF_CIRCE_SWIM_SPEED = create("curse_of_circe_swim_speed");

    static final ResourceLocation SLOW_SWIM = create("slow_swim");

    static final ResourceLocation STUNNED_MOVEMENT_SPEED = create("stunned_movement_speed");
    static final ResourceLocation STUNNED_SWIM_SPEED = create("stunned_swim_speed");

    private ResourceLocations() {
    }

    private static ResourceLocation create(final String path) {
        return ResourceLocation.fromNamespaceAndPath(com.skd.hellasbestiary.HellasBestiary.MOD_ID, path);
    }
}
