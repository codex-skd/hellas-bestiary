package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ToolMaterial;

/**
 * Custom item tiers for Hellas Bestiary.
 */
public final class HBTiers {

    /**
     * Bident tier: diamond-like durability and speed, no repair ingredient.
     */
    public static final ToolMaterial BIDENT = new ToolMaterial(
            BlockTags.INCORRECT_FOR_WOODEN_TOOL, 786, 8.0F, 3.0F, 14,
            ItemTags.create(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "bident_repair_materials")));

    /**
     * Flint tier: weak but easy to craft.
     */
    public static final ToolMaterial FLINT = new ToolMaterial(
            BlockTags.INCORRECT_FOR_WOODEN_TOOL, 88, 3.0F, 1.0F, 12,
            ItemTags.create(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "flint_repair_materials")));

    /**
     * Ivory tier: mid-tier, repaired with bones.
     */
    public static final ToolMaterial IVORY = new ToolMaterial(
            BlockTags.INCORRECT_FOR_STONE_TOOL, 835, 6.0F, 2.0F, 10,
            ItemTags.create(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "ivory_repair_materials")));

    /**
     * Thyrsus tier: used by the thyrsus item, repaired with pinecones.
     */
    public static final ToolMaterial THYRSUS = new ToolMaterial(
            BlockTags.INCORRECT_FOR_WOODEN_TOOL, 224, 3.0F, 1.5F, 10,
            ItemTags.create(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "thyrsus_repair_materials")));

    private HBTiers() {
    }
}
