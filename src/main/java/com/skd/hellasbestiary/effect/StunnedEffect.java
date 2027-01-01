package com.skd.hellasbestiary.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.ForgeMod;

public class StunnedEffect extends MobEffect {

    public StunnedEffect() {
        super(MobEffectCategory.HARMFUL, 0xC0C0C0);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED,
                ResourceLocations.STUNNED_MOVEMENT_SPEED, -1.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(ForgeMod.SWIM_SPEED.getHolder().orElseThrow(),
                ResourceLocations.STUNNED_SWIM_SPEED, -1.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}
