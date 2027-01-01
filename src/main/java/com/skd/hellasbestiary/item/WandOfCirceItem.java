package com.skd.hellasbestiary.item;

import net.minecraft.world.InteractionResult;
import com.skd.hellasbestiary.HBConfig;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.entity.misc.CurseOfCirce;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class WandOfCirceItem extends Item {

    public WandOfCirceItem(final Item.Properties properties) {
        super(properties.repairable(HBRegistry.ItemReg.BOAR_EAR.get()));
    }

    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        player.getCooldowns().addCooldown(stack, HBConfig.CONFIG.WAND_OF_CIRCE_COOLDOWN.get());
        player.playSound(SoundEvents.ILLUSIONER_CAST_SPELL, 0.5F, 1.0F);
        if (!level.isClientSide()) {
            final CurseOfCirce curse = CurseOfCirce.create(level, player);
            level.addFreshEntity(curse);
        }
        if (!player.isCreative()) {
            stack.hurtAndBreak(HBConfig.CONFIG.WAND_OF_CIRCE_DURABILITY_ON_USE.get(), player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        }
        return InteractionResult.SUCCESS;
    }
}
