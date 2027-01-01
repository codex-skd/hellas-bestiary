package com.skd.hellasbestiary.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.ForgeMod;

public class CurseOfCirceEffect extends MobEffect {

    public static final double HEALTH_MODIFIER = -10.0D;

    public CurseOfCirceEffect() {
        super(MobEffectCategory.HARMFUL, 0xF19E98);
        this.addAttributeModifier(Attributes.MAX_HEALTH,
                ResourceLocations.CURSE_OF_CIRCE_HEALTH, HEALTH_MODIFIER, AttributeModifier.Operation.ADD_VALUE);
        this.addAttributeModifier(Attributes.ATTACK_DAMAGE,
                ResourceLocations.CURSE_OF_CIRCE_ATTACK, -0.5D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(Attributes.ATTACK_KNOCKBACK,
                ResourceLocations.CURSE_OF_CIRCE_KNOCKBACK, -0.8D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(Attributes.ENTITY_INTERACTION_RANGE,
                ResourceLocations.CURSE_OF_CIRCE_ATTACK_RANGE, -1.0D, AttributeModifier.Operation.ADD_VALUE);
        this.addAttributeModifier(Attributes.BLOCK_INTERACTION_RANGE,
                ResourceLocations.CURSE_OF_CIRCE_REACH, -1.0D, AttributeModifier.Operation.ADD_VALUE);
        this.addAttributeModifier(ForgeMod.SWIM_SPEED.getHolder().orElseThrow(),
                ResourceLocations.CURSE_OF_CIRCE_SWIM_SPEED, -0.5D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}
