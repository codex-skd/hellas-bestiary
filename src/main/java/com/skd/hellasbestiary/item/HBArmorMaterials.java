package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.Map;

/**
 * Custom armor materials for Hellas Bestiary.
 */
public final class HBArmorMaterials {

    public static final ArmorMaterial HELLENIC = new ArmorMaterial(
            26,
            Map.of(ArmorType.HELMET, 2, ArmorType.CHESTPLATE, 6, ArmorType.LEGGINGS, 5, ArmorType.BOOTS, 2),
            18, SoundEvents.ARMOR_EQUIP_IRON, 0.0F, 0.0F,
            ItemTags.create(Identifier.fromNamespaceAndPath("c", "ingots/copper")),
            ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "hellenic")));

    public static final ArmorMaterial SNAKESKIN = new ArmorMaterial(
            16,
            Map.of(ArmorType.HELMET, 2, ArmorType.CHESTPLATE, 5, ArmorType.LEGGINGS, 4, ArmorType.BOOTS, 1),
            15, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F,
            ItemTags.create(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "snakeskin_repair_materials")),
            ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "snakeskin")));

    public static final ArmorMaterial AVERNAL = new ArmorMaterial(
            22,
            Map.of(ArmorType.HELMET, 2, ArmorType.CHESTPLATE, 6, ArmorType.LEGGINGS, 5, ArmorType.BOOTS, 2),
            11, SoundEvents.ARMOR_EQUIP_IRON, 1.0F, 0.0F,
            ItemTags.create(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "avernal_repair_materials")),
            ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "avernal")));

    public static final ArmorMaterial NEMEAN = new ArmorMaterial(
            37,
            Map.of(ArmorType.HELMET, 3, ArmorType.CHESTPLATE, 6, ArmorType.LEGGINGS, 5, ArmorType.BOOTS, 2),
            9, SoundEvents.ARMOR_EQUIP_LEATHER, 2.0F, 0.0F,
            ItemTags.create(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "nemean_repair_materials")),
            ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "nemean")));

    public static final ArmorMaterial WINGED = new ArmorMaterial(
            12,
            Map.of(ArmorType.HELMET, 2, ArmorType.CHESTPLATE, 6, ArmorType.LEGGINGS, 5, ArmorType.BOOTS, 2),
            22, SoundEvents.ARMOR_EQUIP_LEATHER, 1.0F, -0.05F,
            ItemTags.create(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "winged_repair_materials")),
            ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "winged")));

    private HBArmorMaterials() {
    }
}
