package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.entity.misc.ThrowingAxe;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.UseAnim;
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

    public ThrowingAxeItem(final Tier tier, final float attackDamage, final float attackSpeed, final Item.Properties properties) {
        super(tier, properties.attributes(buildAttributes(tier, attackDamage, attackSpeed)));
    }

    private static ItemAttributeModifiers buildAttributes(final Tier tier, final float attackDamage, final float attackSpeed) {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, attackDamage + tier.getAttackDamageBonus(), AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED,
                        new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, attackSpeed, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .build();
    }

    @Override
    public UseAnim getUseAnimation(final ItemStack stack) {
        return UseAnim.SPEAR;
    }

    @Override
    public int getUseDuration(final ItemStack stack, final LivingEntity entity) {
        return 72000;
    }

    @Override
    public void releaseUsing(final ItemStack stack, final Level level, final LivingEntity entity, final int duration) {
        if (!(entity instanceof Player player)) {
            return;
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
    }

    @Override
    public InteractionResultHolder<ItemStack> use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }
}
