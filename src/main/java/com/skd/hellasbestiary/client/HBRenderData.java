package com.skd.hellasbestiary.client;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;

/**
 * Data of the entity that is added to its render state, for the parts that are drawn on entities of other renderers.
 */
public final class HBRenderData {

    /** The entity wears the Helm of Darkness and is not drawn. */
    public static final ContextKey<Boolean> IS_HIDDEN = key("is_hidden");
    /** The entity is under the Curse of Circe and is drawn as a pig. */
    public static final ContextKey<Boolean> IS_PIG = key("is_pig");
    /** The entity wears the winged sandals. */
    public static final ContextKey<Wearer> WEARER = key("wearer");

    private HBRenderData() {
    }

    private static <T> ContextKey<T> key(final String name) {
        return new ContextKey<>(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, name));
    }

    public record Wearer(int id, boolean onGround) {
        public static final Wearer DEFAULT = new Wearer(0, true);
    }
}
