package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HBRegistry;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;

/**
 * Custom item tiers for Hellas Bestiary.
 */
public final class HBTiers {

    /**
     * Bident tier: diamond-like durability and speed, no repair ingredient.
     */
    public static final Tier BIDENT = new HBTier(0, 786, 8.0F, 3.0F, 14,
            BlockTags.INCORRECT_FOR_WOODEN_TOOL, () -> Ingredient.EMPTY);

    /**
     * Flint tier: weak but easy to craft.
     */
    public static final Tier FLINT = new HBTier(0, 88, 3.0F, 1.0F, 12,
            BlockTags.INCORRECT_FOR_WOODEN_TOOL, () -> Ingredient.of(Items.FLINT));

    /**
     * Ivory tier: mid-tier, repaired with bones.
     */
    public static final Tier IVORY = new HBTier(1, 835, 6.0F, 2.0F, 10,
            BlockTags.INCORRECT_FOR_STONE_TOOL, () -> Ingredient.of(Items.BONE));

    /**
     * Thyrsus tier: used by the thyrsus item, repaired with pinecones.
     */
    public static final Tier THYRSUS = new HBTier(0, 224, 3.0F, 1.5F, 10,
            BlockTags.INCORRECT_FOR_WOODEN_TOOL, () -> Ingredient.of(HBRegistry.ItemReg.PINECONE.get()));

    private HBTiers() {
    }

    private static final class HBTier implements Tier {
        private final int level;
        private final int uses;
        private final float speed;
        private final float damage;
        private final int enchantmentValue;
        private final TagKey<Block> incorrectBlocksForDrops;
        private final Supplier<Ingredient> repairIngredientSupplier;
        private Ingredient repairIngredient;

        private HBTier(int level, int uses, float speed, float damage, int enchantmentValue,
                       TagKey<Block> incorrectBlocksForDrops, Supplier<Ingredient> repairIngredient) {
            this.level = level;
            this.uses = uses;
            this.speed = speed;
            this.damage = damage;
            this.enchantmentValue = enchantmentValue;
            this.incorrectBlocksForDrops = incorrectBlocksForDrops;
            this.repairIngredientSupplier = repairIngredient;
        }

        @Override
        public int getUses() {
            return this.uses;
        }

        @Override
        public float getSpeed() {
            return this.speed;
        }

        @Override
        public float getAttackDamageBonus() {
            return this.damage;
        }

        @Override
        public TagKey<Block> getIncorrectBlocksForDrops() {
            return this.incorrectBlocksForDrops;
        }

        @Override
        public int getEnchantmentValue() {
            return this.enchantmentValue;
        }

        @Override
        public Ingredient getRepairIngredient() {
            if (null == this.repairIngredient) {
                this.repairIngredient = this.repairIngredientSupplier.get();
            }
            return this.repairIngredient;
        }
    }
}
