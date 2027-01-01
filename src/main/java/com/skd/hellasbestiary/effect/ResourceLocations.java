package com.skd.hellasbestiary.effect;

import net.minecraft.resources.Identifier;

/**
 * Shared {@link Identifier} ids for effect attribute modifiers.
 */
final class ResourceLocations {

    static final Identifier CURSE_OF_CIRCE_HEALTH = create("curse_of_circe_health");
    static final Identifier CURSE_OF_CIRCE_ATTACK = create("curse_of_circe_attack");
    static final Identifier CURSE_OF_CIRCE_KNOCKBACK = create("curse_of_circe_knockback");
    static final Identifier CURSE_OF_CIRCE_ATTACK_RANGE = create("curse_of_circe_attack_range");
    static final Identifier CURSE_OF_CIRCE_REACH = create("curse_of_circe_reach");
    static final Identifier CURSE_OF_CIRCE_SWIM_SPEED = create("curse_of_circe_swim_speed");

    static final Identifier SLOW_SWIM = create("slow_swim");

    static final Identifier STUNNED_MOVEMENT_SPEED = create("stunned_movement_speed");
    static final Identifier STUNNED_SWIM_SPEED = create("stunned_swim_speed");

    private ResourceLocations() {
    }

    private static Identifier create(final String path) {
        return Identifier.fromNamespaceAndPath(com.skd.hellasbestiary.HellasBestiary.MOD_ID, path);
    }
}
