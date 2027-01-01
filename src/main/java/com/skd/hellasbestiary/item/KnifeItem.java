package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/**
 * A short blade with reduced attack range.
 */
public class KnifeItem extends SwordItem {

    private static final ResourceLocation ATTACK_RANGE_ID = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "knife_attack_range");

    public KnifeItem(final Tier tier, final int baseAttackDamage, final float attackSpeed,
                     final float attackRange, final Item.Properties properties) {
        super(tier, properties.attributes(createAttributes(tier, baseAttackDamage, attackSpeed, attackRange)));
    }

    private static ItemAttributeModifiers createAttributes(final Tier tier, final int baseAttackDamage,
                                                           final float attackSpeed, final float attackRange) {
        return SwordItem.createAttributes(tier, baseAttackDamage, attackSpeed)
                .withModifierAdded(Attributes.ENTITY_INTERACTION_RANGE,
                        new AttributeModifier(ATTACK_RANGE_ID, attackRange, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND);
    }
}
