package com.skd.hellasbestiary.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import com.skd.hellasbestiary.HBRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.Item;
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
public class SnakeskinArmorItem extends Item {

    public SnakeskinArmorItem(final ArmorMaterial material, final ArmorType type, final Properties properties) {
        super(properties.humanoidArmor(material, type));
    }

    @Override
    public void onCraftedBy(final ItemStack stack, final Player player) {
        if (!player.level().isClientSide()) {
            applyPoisoning(stack, player.level());
        }
    }

    @Override
    public void inventoryTick(final ItemStack stack, final ServerLevel level, final Entity entity,
                              @Nullable final EquipmentSlot slot) {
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
