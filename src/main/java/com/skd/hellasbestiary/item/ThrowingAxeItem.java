package com.skd.hellasbestiary.item;

import net.minecraft.world.InteractionResult;
import com.skd.hellasbestiary.entity.misc.ThrowingAxe;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;

/**
 * An axe that can be thrown.
 *
 * <p>The thrown projectile is stubbed until phase F5 (entities). Melee attacks
 * still work like an axe.</p>
 */
public class ThrowingAxeItem extends AxeItem {

    private static final int OPTIMAL_USE_DURATION = 25;

    public ThrowingAxeItem(final ToolMaterial m, final float attackDamage, final float attackSpeed, final Item.Properties properties) {
        super(m, attackDamage, attackSpeed, properties);
    }

    @Override
    public ItemUseAnimation getUseAnimation(final ItemStack stack) {
        return ItemUseAnimation.TRIDENT;
    }

    @Override
    public int getUseDuration(final ItemStack stack, final LivingEntity entity) {
        return 72000;
    }

    @Override
    public boolean releaseUsing(final ItemStack stack, final Level level, final LivingEntity entity, final int duration) {
        if (!(entity instanceof Player player)) {
            return false;
        }

        if (!level.isClientSide()) {
            final int useDuration = this.getUseDuration(stack, entity) - duration;
            final float inaccuracy = 1.0F + 12.0F * (1.0F - Mth.clamp((float) useDuration / (float) OPTIMAL_USE_DURATION, 0.0F, 1.0F));
            final ThrowingAxe axe = new ThrowingAxe(level, player, stack.copy(), !player.isCreative());
            axe.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, inaccuracy);
            level.addFreshEntity(axe);
            stack.shrink(1);
        }

        if (!player.isCreative()) {
            player.setItemInHand(player.getUsedItemHand(), ItemStack.EMPTY);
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
}
