package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Custom armor materials for Hellas Bestiary.
 */
public final class HBArmorMaterials {

    private static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, HellasBestiary.MOD_ID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> HELLENIC = register("hellenic",
            Map.of(ArmorItem.Type.HELMET, 2, ArmorItem.Type.CHESTPLATE, 6,
                    ArmorItem.Type.LEGGINGS, 5, ArmorItem.Type.BOOTS, 2),
            18, SoundEvents.ARMOR_EQUIP_IRON, 0.0F, 0.0F,
            () -> Ingredient.of(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ingots/copper"))));

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SNAKESKIN = register("snakeskin",
            Map.of(ArmorItem.Type.HELMET, 2, ArmorItem.Type.CHESTPLATE, 5,
                    ArmorItem.Type.LEGGINGS, 4, ArmorItem.Type.BOOTS, 1),
            15, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F,
            () -> Ingredient.of(HBRegistry.ItemReg.TOUGH_SNAKESKIN.get()));

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> AVERNAL = register("avernal",
            Map.of(ArmorItem.Type.HELMET, 2, ArmorItem.Type.CHESTPLATE, 6,
                    ArmorItem.Type.LEGGINGS, 5, ArmorItem.Type.BOOTS, 2),
            11, SoundEvents.ARMOR_EQUIP_IRON, 1.0F, 0.0F,
            () -> Ingredient.of(HBRegistry.ItemReg.AVERNAL_SHARD.get()));

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> NEMEAN = register("nemean",
            Map.of(ArmorItem.Type.HELMET, 3, ArmorItem.Type.CHESTPLATE, 6,
                    ArmorItem.Type.LEGGINGS, 5, ArmorItem.Type.BOOTS, 2),
            9, SoundEvents.ARMOR_EQUIP_LEATHER, 2.0F, 0.0F,
            () -> Ingredient.EMPTY);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> WINGED = register("winged",
            Map.of(ArmorItem.Type.HELMET, 2, ArmorItem.Type.CHESTPLATE, 6,
                    ArmorItem.Type.LEGGINGS, 5, ArmorItem.Type.BOOTS, 2),
            22, SoundEvents.ARMOR_EQUIP_LEATHER, 1.0F, -0.05F,
            () -> Ingredient.of(HBRegistry.ItemReg.AVERNAL_FEATHER.get()));

    private HBArmorMaterials() {
    }

    public static void register(final IEventBus modBus) {
        ARMOR_MATERIALS.register(modBus);
    }

    private static DeferredHolder<ArmorMaterial, ArmorMaterial> register(final String name,
                                                         final Map<ArmorItem.Type, Integer> defense,
                                                         final int enchantmentValue,
                                                         final Holder<SoundEvent> equipSound,
                                                         final float toughness,
                                                         final float knockbackResistance,
                                                         final Supplier<Ingredient> repairIngredient) {
        return ARMOR_MATERIALS.register(name, () -> new ArmorMaterial(defense, enchantmentValue,
                equipSound, repairIngredient,
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, name))),
                toughness, knockbackResistance));
    }
}
