package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/**
 * A short blade with reduced attack range.
 */
public class KnifeItem extends Item {

    private static final Identifier ATTACK_RANGE_ID = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "knife_attack_range");

    public KnifeItem(final ToolMaterial m, final int baseAttackDamage, final float attackSpeed,
                     final float attackRange, final Item.Properties properties) {
        super(m.applySwordProperties(properties, baseAttackDamage, attackSpeed)
                .attributes(createAttributes(m, baseAttackDamage, attackSpeed, attackRange)));
    }

    private static ItemAttributeModifiers createAttributes(final ToolMaterial m, final int baseAttackDamage,
                                                           final float attackSpeed, final float attackRange) {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, baseAttackDamage + m.attackDamageBonus(), AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED,
                        new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, attackSpeed, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ENTITY_INTERACTION_RANGE,
                        new AttributeModifier(ATTACK_RANGE_ID, attackRange, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .build();
    }
}
