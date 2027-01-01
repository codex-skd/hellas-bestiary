package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry;

import java.util.List;

/**
 * A sword made from boar tusks with extra knockback.
 */
public class IvorySwordItem extends SwordItem {

    private static final ResourceLocation ATTACK_KNOCKBACK_ID = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "ivory_sword_knockback");
    private static final double ATTACK_KNOCKBACK_AMOUNT = 1.25D;

    public IvorySwordItem(final Tier tier, final int attackDamage, final float attackSpeed, final Item.Properties properties) {
        super(tier, properties.attributes(buildAttributes(tier, attackDamage, attackSpeed)));
    }

    private static ItemAttributeModifiers buildAttributes(final Tier tier, final int attackDamage, final float attackSpeed) {
        return SwordItem.createAttributes(tier, attackDamage, attackSpeed)
                .withModifierAdded(Attributes.ATTACK_KNOCKBACK,
                        new AttributeModifier(ATTACK_KNOCKBACK_ID, ATTACK_KNOCKBACK_AMOUNT, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND);
    }

    @Override
    public boolean hurtEnemy(final ItemStack stack, final LivingEntity target, final LivingEntity attacker) {
        super.hurtEnemy(stack, target, attacker);
        if (attacker instanceof Player player && !player.getCooldowns().isOnCooldown(this)) {
            float knockback = 0.0F;
            for (final Entry entry : stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).modifiers()) {
                if (entry.modifier().id().equals(ATTACK_KNOCKBACK_ID)) {
                    knockback += entry.modifier().amount();
                }
            }
            target.knockback(knockback * 0.75F,
                    Mth.sin(attacker.getYRot() * ((float) Math.PI / 180F)),
                    -Mth.cos(attacker.getYRot() * ((float) Math.PI / 180F)));
        }
        return true;
    }
}
