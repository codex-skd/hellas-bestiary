package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.entity.misc.BronzeFeather;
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

public class BronzeFeatherItem extends Item {

    private static final int OPTIMAL_USE_DURATION = 25;

    public BronzeFeatherItem(final Item.Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(final ItemStack stack) {
        return UseAnim.SPEAR;
    }

    @Override
    public int getUseDuration(final ItemStack stack, final net.minecraft.world.entity.LivingEntity entity) {
        return 72000;
    }

    @Override
    public void releaseUsing(final ItemStack stack, final Level level, final LivingEntity entity, final int duration) {
        if (!(entity instanceof Player player)) {
            return;
        }
        player.getCooldowns().addCooldown(this, 10);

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
