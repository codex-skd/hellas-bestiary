package com.skd.hellasbestiary.enchantment;

import com.skd.hellasbestiary.HBRegistry;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

public final class HBEnchantments {

    public static final ResourceKey<Enchantment> BANE_OF_SERPENTS = HBRegistry.EnchantmentReg.BANE_OF_SERPENTS;
    public static final ResourceKey<Enchantment> HUNTING = HBRegistry.EnchantmentReg.HUNTING;
    public static final ResourceKey<Enchantment> MIRRORING = HBRegistry.EnchantmentReg.MIRRORING;
    public static final ResourceKey<Enchantment> OVERSTEP = HBRegistry.EnchantmentReg.OVERSTEP;
    public static final ResourceKey<Enchantment> POISONING = HBRegistry.EnchantmentReg.POISONING;
    public static final ResourceKey<Enchantment> SILKSTEP = HBRegistry.EnchantmentReg.SILKSTEP;
    public static final ResourceKey<Enchantment> SMASHING = HBRegistry.EnchantmentReg.SMASHING;
    public static final ResourceKey<Enchantment> DAYBREAK = HBRegistry.EnchantmentReg.DAYBREAK;
    public static final ResourceKey<Enchantment> FIREFLASH = HBRegistry.EnchantmentReg.FIREFLASH;
    public static final ResourceKey<Enchantment> FLYING = HBRegistry.EnchantmentReg.FLYING;
    public static final ResourceKey<Enchantment> LORD_OF_THE_SEA = HBRegistry.EnchantmentReg.LORD_OF_THE_SEA;
    public static final ResourceKey<Enchantment> RAISING = HBRegistry.EnchantmentReg.RAISING;

    private HBEnchantments() {
    }

    public static Holder<Enchantment> getHolder(final Level level, final ResourceKey<Enchantment> key) {
        return getHolder(level.registryAccess(), key);
    }

    public static Holder<Enchantment> getHolder(final RegistryAccess registryAccess, final ResourceKey<Enchantment> key) {
        return registryAccess.registryOrThrow(Registries.ENCHANTMENT).getHolder(key).orElseThrow();
    }

    public static int getLevel(final ItemStack stack, final Level level, final ResourceKey<Enchantment> key) {
        return getLevel(stack, level.registryAccess(), key);
    }

    public static int getLevel(final ItemStack stack, final RegistryAccess registryAccess, final ResourceKey<Enchantment> key) {
        final Holder<Enchantment> holder = registryAccess.registryOrThrow(Registries.ENCHANTMENT).getHolder(key).orElse(null);
        return holder != null ? EnchantmentHelper.getItemEnchantmentLevel(holder, stack) : 0;
    }

    public static int getLevel(final LivingEntity entity, final EquipmentSlot slot, final ResourceKey<Enchantment> key) {
        return getLevel(entity.getItemBySlot(slot), entity.level().registryAccess(), key);
    }

    /**
     * Reads the enchantment level directly from the {@link ItemStack} enchantment component.
     * This does not require a {@link Level} reference and is safe for client-side code.
     */
    public static int getLevel(final ItemStack stack, final ResourceKey<Enchantment> key) {
        for (final Object2IntMap.Entry<Holder<Enchantment>> entry : stack.getEnchantments().entrySet()) {
            if (entry.getKey().is(key)) {
                return entry.getIntValue();
            }
        }
        return 0;
    }
}
