package com.skd.hellasbestiary.item;

import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;


/**
 * Copper/bronze armor with Achilles-heel mechanics.
 */
public class HellenicArmorItem extends Item {

    private static final Identifier TEXTURE_1 = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/models/armor/hellenic_layer_1.png");
    private static final Identifier TEXTURE_2 = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/models/armor/hellenic_layer_2.png");
    private static final Identifier TEXTURE_3 = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/models/armor/hellenic_layer_3.png");

    private static final Identifier ACHILLES_HEEL = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "achilles_heel");

    private static final EquipmentSlot[] ARMOR_SLOTS = {
        EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD
    };

    public HellenicArmorItem(final ArmorMaterial material, final ArmorType type, final Properties properties) {
        super(properties.humanoidArmor(material, type));
    }

    /**
     * @param entity an entity
     * @return the number of Achilles Heel items worn by the entity
     */
    public static int getAchillesCount(final LivingEntity entity) {
        int armorCount = 0;
        for (final EquipmentSlot slot : ARMOR_SLOTS) {
            final ItemStack itemStack = entity.getItemBySlot(slot);
            if (itemStack.is(ItemTags.create(ACHILLES_HEEL))) {
                armorCount++;
            }
        }
        return armorCount;
    }

    /**
     * @param entity       the entity that is wearing this armor
     * @param projectile   the projectile that hit this entity
     * @param dotProduct   the dot product of the facing directions between the entity and projectile
     * @param armorCount   the number of Achilles Heel armor pieces the entity is wearing
     * @return true if the projectile hit is ignored
     */
    public static boolean isImmune(final LivingEntity entity, final Projectile projectile,
                                   final double dotProduct, final int armorCount) {
        return dotProduct < -0.70D && armorCount > 0 && (entity.getRandom().nextInt(4) + 1) < armorCount;
    }

    public static boolean damageArmor(final LivingEntity entity, final int amount) {
        for (final EquipmentSlot slot : ARMOR_SLOTS) {
            final ItemStack itemStack = entity.getItemBySlot(slot);
            if (itemStack.is(ItemTags.create(ACHILLES_HEEL))) {
                itemStack.hurtAndBreak(amount, entity, slot);
                return true;
            }
        }
        return false;
    }

    /**
     * @param entity       the entity that is wearing this armor
     * @param projectile   the projectile that hit this entity
     * @param dotProduct   the dot product of the facing directions between the entity and projectile
     * @param armorCount   the number of Achilles Heel armor pieces the entity is wearing
     * @return true if the projectile hit is critical
     */
    public static boolean isCritical(final LivingEntity entity, final AbstractArrow projectile,
                                     final double dotProduct, final int armorCount) {
        return dotProduct > 0.64D && armorCount > 0 && projectile.getY() < (entity.getY() + entity.getBbHeight() * 0.5D);
    }

    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final TooltipDisplay display,
                                final Consumer<Component> tooltip, final TooltipFlag flag) {
        tooltip.accept(Component.translatable("item." + HellasBestiary.MOD_ID + ".hellenic_armor.tooltip.resist").withStyle(ChatFormatting.GOLD));
        tooltip.accept(Component.translatable("item." + HellasBestiary.MOD_ID + ".hellenic_armor.tooltip.weak").withStyle(ChatFormatting.RED));
    }

    public static Identifier getArmorTexture(final EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> TEXTURE_3;
            case LEGS -> TEXTURE_2;
            default -> TEXTURE_1;
        };
    }
}
