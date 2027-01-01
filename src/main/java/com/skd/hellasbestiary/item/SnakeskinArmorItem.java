package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HBRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Armor crafted from tough snakeskin.
 *
 * <p>Auto-applies the Poisoning enchantment.</p>
 */
public class SnakeskinArmorItem extends ArmorItem {

    public SnakeskinArmorItem(final net.minecraft.core.Holder<ArmorMaterial> material, final ArmorItem.Type type, final Properties properties) {
        super(material, type, properties);
    }

    @Override
    public void onCraftedBy(final ItemStack stack, final Level level, final Player player) {
        if (!level.isClientSide()) {
            applyPoisoning(stack, level);
        }
    }

    @Override
    public void inventoryTick(final ItemStack stack, final Level level, final Entity entity,
                              final int slotId, final boolean isSelected) {
        if (!level.isClientSide()) {
            applyPoisoning(stack, level);
        }
    }

    private static void applyPoisoning(final ItemStack stack, final Level level) {
        final Holder<Enchantment> poisoning = level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(HBRegistry.EnchantmentReg.POISONING);
        if (EnchantmentHelper.getItemEnchantmentLevel(poisoning, stack) < 1) {
            stack.enchant(poisoning, 1);
        }
    }
}
