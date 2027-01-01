package com.skd.hellasbestiary.item;

import net.minecraft.world.InteractionResult;
import com.skd.hellasbestiary.HBConfig;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.misc.HealingSpell;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;

public class StaffOfHealingItem extends Item {

    public StaffOfHealingItem(final Item.Properties properties) {
        super(properties.repairable(ItemTags.create(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "staff_of_healing_repair_materials"))));
    }

    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        if (stack.getMaxDamage() - stack.getDamageValue() <= 1) {
            return InteractionResult.FAIL;
        }
        player.getCooldowns().addCooldown(stack, HBConfig.CONFIG.STAFF_OF_HEALING_COOLDOWN.get());
        if (!level.isClientSide()) {
            final HealingSpell spell = HealingSpell.create(level, player);
            level.addFreshEntity(spell);
        }
        if (!player.isCreative()) {
            stack.hurtAndBreak(HBConfig.CONFIG.STAFF_OF_HEALING_DURABILITY_ON_USE.get(), player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        }
        return InteractionResult.SUCCESS;
    }
}
