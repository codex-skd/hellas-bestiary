package com.skd.hellasbestiary.item;

import net.minecraft.world.InteractionResult;
import com.skd.hellasbestiary.HBConfig;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class BagOfWindItem extends Item {

    public BagOfWindItem(final Item.Properties properties) {
        super(properties.repairable(Items.FEATHER));
    }

    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        final int duration = HBConfig.CONFIG.BAG_OF_WIND_DURATION.get();
        player.addEffect(new MobEffectInstance(MobEffects.SPEED, duration, 1));
        player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, duration, 0));
        player.getCooldowns().addCooldown(stack, HBConfig.CONFIG.BAG_OF_WIND_COOLDOWN.get());
        if (!player.isCreative()) {
            stack.hurtAndBreak(HBConfig.CONFIG.BAG_OF_WIND_DURABILITY_ON_USE.get(), player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        }
        player.playSound(SoundEvents.ELYTRA_FLYING, 0.11F, 1.0F);
        return InteractionResult.SUCCESS;
    }
}
