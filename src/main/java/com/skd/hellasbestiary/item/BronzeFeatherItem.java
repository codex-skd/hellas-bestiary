package com.skd.hellasbestiary.item;

import java.util.function.Consumer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.component.TooltipDisplay;
import com.skd.hellasbestiary.entity.misc.BronzeFeather;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;


public class BronzeFeatherItem extends Item {

    private static final int OPTIMAL_USE_DURATION = 25;

    public BronzeFeatherItem(final Item.Properties properties) {
        super(properties);
    }

    @Override
    public ItemUseAnimation getUseAnimation(final ItemStack stack) {
        return ItemUseAnimation.TRIDENT;
    }

    @Override
    public int getUseDuration(final ItemStack stack, final net.minecraft.world.entity.LivingEntity entity) {
        return 72000;
    }

    @Override
    public boolean releaseUsing(final ItemStack stack, final Level level, final LivingEntity entity, final int duration) {
        if (!(entity instanceof Player player)) {
            return false;
        }
        player.getCooldowns().addCooldown(stack, 10);

        if (!level.isClientSide()) {
            final int useDuration = getUseDuration(stack, player) - duration;
            final float inaccuracy = 1.0F + 10.0F * (1.0F - Mth.clamp((float) useDuration / (float) OPTIMAL_USE_DURATION, 0.0F, 1.0F));
            final BronzeFeather feather = BronzeFeather.create(level, player);
            feather.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F + (float) useDuration / 25.0F, inaccuracy);
            level.addFreshEntity(feather);
        }

        if (!player.isCreative()) {
            stack.shrink(1);
        }
        player.playSound(SoundEvents.TRIDENT_THROW.value(), 1.2F, 1.2F + level.getRandom().nextFloat() * 0.2F);
        player.awardStat(Stats.ITEM_USED.get(this));
        return true;
    }

    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final TooltipDisplay display,
                                final Consumer<Component> tooltip, final TooltipFlag flag) {
        tooltip.accept(Component.translatable(getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GRAY));
    }
}
