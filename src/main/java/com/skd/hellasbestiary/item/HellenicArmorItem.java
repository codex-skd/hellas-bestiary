package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Copper/bronze armor with Achilles-heel mechanics.
 */
public class HellenicArmorItem extends ArmorItem {

    private static final ResourceLocation TEXTURE_1 = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/models/armor/hellenic_layer_1.png");
    private static final ResourceLocation TEXTURE_2 = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/models/armor/hellenic_layer_2.png");
    private static final ResourceLocation TEXTURE_3 = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/models/armor/hellenic_layer_3.png");

    private static final ResourceLocation ACHILLES_HEEL = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "achilles_heel");

    public HellenicArmorItem(final net.minecraft.core.Holder<ArmorMaterial> material, final ArmorItem.Type type, final Properties properties) {
        super(material, type, properties);
    }

    /**
     * @param entity an entity
     * @return the number of Achilles Heel items worn by the entity
     */
    public static int getAchillesCount(final LivingEntity entity) {
        int armorCount = 0;
        for (final ItemStack itemStack : entity.getArmorSlots()) {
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
        for (final EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD}) {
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
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final List<Component> tooltip, final TooltipFlag flag) {
        tooltip.add(Component.translatable("item." + HellasBestiary.MOD_ID + ".hellenic_armor.tooltip.resist").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("item." + HellasBestiary.MOD_ID + ".hellenic_armor.tooltip.weak").withStyle(ChatFormatting.RED));
    }

    @Nullable
    @Override
    public ResourceLocation getArmorTexture(final ItemStack stack, final Entity entity, final EquipmentSlot slot,
                                            final ArmorMaterial.Layer layer, final boolean inner) {
        return switch (slot) {
            case HEAD -> TEXTURE_3;
            case LEGS -> TEXTURE_2;
            default -> TEXTURE_1;
        };
    }

    @Override
    public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        consumer.accept(new net.minecraftforge.client.extensions.common.IClientItemExtensions() {
            private com.skd.hellasbestiary.client.armor.HellenicArmorModel<LivingEntity> model;

            @Override
            public net.minecraft.client.model.HumanoidModel<?> getHumanoidArmorModel(LivingEntity entityLiving, ItemStack itemStack, EquipmentSlot armorSlot, net.minecraft.client.model.HumanoidModel<?> _default) {
                // lazy-load model
                if (null == model) {
                    model = new com.skd.hellasbestiary.client.armor.HellenicArmorModel<LivingEntity>(
                            net.minecraft.client.Minecraft.getInstance().getEntityModels()
                                    .bakeLayer(com.skd.hellasbestiary.client.armor.HellenicArmorModel.HELLENIC_ARMOR_MODEL_RESOURCE));
                }
                // use custom model for head
                if (armorSlot == EquipmentSlot.HEAD) {
                    return model;
                }
                // use default model for other slots
                return _default;
            }
        });
    }
}
