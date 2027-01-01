package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A slow, heavy weapon with extra knockback and a movement-speed penalty.
 */
public class ClubItem extends Item {

    private static final Identifier ATTACK_KNOCKBACK_ID = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "club_attack_knockback");
    private static final Identifier MOVE_SPEED_ID = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "club_move_speed");

    private static final double ATTACK_KNOCKBACK_AMOUNT = 1.5D;
    private static final double MOVE_SPEED_AMOUNT = -0.1D;

    public ClubItem(final ToolMaterial m, final Item.Properties properties) {
        super(properties.durability(m.durability()).enchantable(m.enchantmentValue()).repairable(m.repairItems()).component(DataComponents.WEAPON, new Weapon(1)).attributes(createAttributes(m)));
    }

    private static ItemAttributeModifiers createAttributes(final ToolMaterial m) {
        final double attackDamage = 5.5D + m.attackDamageBonus();
        final double attackSpeed = -3.5D;
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, attackDamage, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED,
                        new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, attackSpeed, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_KNOCKBACK,
                        new AttributeModifier(ATTACK_KNOCKBACK_ID, ATTACK_KNOCKBACK_AMOUNT, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.MOVEMENT_SPEED,
                        new AttributeModifier(MOVE_SPEED_ID, MOVE_SPEED_AMOUNT, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL),
                        EquipmentSlotGroup.MAINHAND)
                .build();
    }

    @Override
    public boolean mineBlock(final ItemStack stack, final Level level, final BlockState state,
                             final BlockPos pos, final LivingEntity entity) {
        if (state.getDestroySpeed(level, pos) != 0.0F) {
            stack.hurtAndBreak(1, entity, EquipmentSlot.MAINHAND);
        }
        return true;
    }
}
