package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HBConfig;
import net.minecraft.core.Holder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.Set;

public class UnicornHornItem extends Item {

    private static final int USE_DURATION = 50;
    private static final int USE_COOLDOWN = 240;

    public UnicornHornItem(final Item.Properties properties) {
        super(properties);
    }

    @Override
    public int getUseDuration(final ItemStack stack, final LivingEntity entity) {
        return USE_DURATION;
    }

    @Override
    public UseAnim getUseAnimation(final ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public ItemStack finishUsingItem(final ItemStack stack, final Level level, final LivingEntity entity) {
        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(this, USE_COOLDOWN);
        }
        if (HBConfig.CONFIG.UNICORN_HORN_CURES_EFFECTS.get()) {
            final Set<Holder<MobEffect>> negativeEffects = new HashSet<>();
            for (final MobEffectInstance effectInstance : entity.getActiveEffects()) {
                if (effectInstance.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                    negativeEffects.add(effectInstance.getEffect());
                }
            }
            for (final Holder<MobEffect> negativeEffect : negativeEffects) {
                entity.removeEffect(negativeEffect);
            }
        }
        entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0));
        stack.hurtAndBreak(HBConfig.CONFIG.UNICORN_HORN_DURABILITY_ON_USE.get(), entity, EquipmentSlot.MAINHAND);
        return stack;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }
}
