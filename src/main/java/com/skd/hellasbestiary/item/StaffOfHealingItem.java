package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HBConfig;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.entity.misc.HealingSpell;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class StaffOfHealingItem extends Item {

    public StaffOfHealingItem(final Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        if (stack.getMaxDamage() - stack.getDamageValue() <= 1) {
            return InteractionResultHolder.fail(stack);
        }
        player.getCooldowns().addCooldown(this, HBConfig.CONFIG.STAFF_OF_HEALING_COOLDOWN.get());
        if (!level.isClientSide()) {
            final HealingSpell spell = HealingSpell.create(level, player);
            level.addFreshEntity(spell);
        }
        if (!player.isCreative()) {
            stack.hurtAndBreak(HBConfig.CONFIG.STAFF_OF_HEALING_DURABILITY_ON_USE.get(), player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public boolean isValidRepairItem(final ItemStack toRepair, final ItemStack repair) {
        return toRepair.getItem() == this && toRepair.getDamageValue() < toRepair.getMaxDamage() && repair.is(com.skd.hellasbestiary.HBRegistry.ItemReg.SNAKESKIN.get());
    }
}
