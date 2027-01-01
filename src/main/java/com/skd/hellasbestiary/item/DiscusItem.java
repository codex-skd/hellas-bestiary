package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.entity.misc.Discus;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class DiscusItem extends Item {

    private static final float OPTIMAL_USE_DURATION = 25;

    public DiscusItem(final Item.Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(final ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(final ItemStack stack, final net.minecraft.world.entity.LivingEntity entity) {
        return 72000;
    }

    @Override
    public void releaseUsing(final ItemStack stack, final Level level, final LivingEntity entity, final int duration) {
        if (entity instanceof Player player) {
            final             int useDuration = getUseDuration(stack, player) - duration;
            if (useDuration < OPTIMAL_USE_DURATION / 2) {
                return;
            }

            if (!level.isClientSide()) {
                final float inaccuracy = 1.0F + 6.0F * (1.0F - Mth.clamp((float) useDuration / (float) OPTIMAL_USE_DURATION, 0.0F, 1.0F));
                final Discus discus = Discus.create(level, player);
                discus.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F + (float) useDuration / 25.0F, inaccuracy);
                level.addFreshEntity(discus);
            }

            if (!player.isCreative()) {
                stack.shrink(1);
            }
            player.awardStat(Stats.ITEM_USED.get(this));
            player.playSound(SoundEvents.EGG_THROW, 0.6F, 0.6F + player.getRandom().nextFloat() * 0.2F);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final List<Component> tooltip, final TooltipFlag flag) {
        tooltip.add(Component.translatable(getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GRAY));
    }
}
