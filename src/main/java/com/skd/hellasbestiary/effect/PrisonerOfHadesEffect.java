package com.skd.hellasbestiary.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * Indicates that the player should not use portals while in the Nether.
 * The actual code for this is executed in the player tick (F4c).
 */
public class PrisonerOfHadesEffect extends MobEffect {

    public PrisonerOfHadesEffect() {
        super(MobEffectCategory.NEUTRAL, 0x9e1739);
    }
}
