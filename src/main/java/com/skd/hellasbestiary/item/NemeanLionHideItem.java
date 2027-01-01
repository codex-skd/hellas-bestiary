package com.skd.hellasbestiary.item;

import java.util.function.Consumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.TooltipDisplay;
import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;


/**
 * The hide of the Nemean Lion: a helmet that blocks projectiles from behind.
 */
public class NemeanLionHideItem extends Item {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/models/armor/nemean_layer_1.png");

    public NemeanLionHideItem(final ArmorMaterial material, final ArmorType type, final Properties properties) {
        // humanoidArmor() adds the ENCHANTABLE component, which the Nemean hide must not have
        super(properties.durability(type.getDurability(material.durability())).attributes(material.createAttributes(type)).component(DataComponents.EQUIPPABLE, Equippable.builder(type.getSlot()).setEquipSound(material.equipSound()).setAsset(material.assetId()).build()).repairable(material.repairIngredient()));
    }

    public static boolean isImmune(final LivingEntity entity, final Projectile projectile, final double dotProduct) {
        return dotProduct > 0.70D;
    }

    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final TooltipDisplay display,
                                final Consumer<Component> tooltip, final TooltipFlag flag) {
        tooltip.accept(Component.translatable(this.getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GOLD));
    }

    public static Identifier getArmorTexture() {
        return TEXTURE;
    }
}
