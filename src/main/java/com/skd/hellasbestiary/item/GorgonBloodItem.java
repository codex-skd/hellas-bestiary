package com.skd.hellasbestiary.item;

import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;


public class GorgonBloodItem extends Item {

    public GorgonBloodItem(final Item.Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack item, Level level, LivingEntity entity) {
        final ItemStackTemplate remainder = item.getCraftingRemainder();
        final ItemStack container = remainder == null ? ItemStack.EMPTY : remainder.create();
        if (!level.isClientSide()) {
            MobEffectInstance effect = Math.random() < 0.5D
                    ? new MobEffectInstance(MobEffects.REGENERATION, 180)
                    : new MobEffectInstance(MobEffects.POISON, 180);
            entity.addEffect(effect);
        }
        ItemStack result = super.finishUsingItem(item, level, entity);
        if (result.isEmpty()) {
            return container;
        }
        if (entity instanceof Player player && !player.isCreative()) {
            player.getInventory().add(container);
        }
        entity.gameEvent(GameEvent.DRINK);
        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable(getDescriptionId() + ".tooltip.heal").withStyle(ChatFormatting.GREEN));
        tooltip.accept(Component.translatable(getDescriptionId() + ".tooltip.poison").withStyle(ChatFormatting.RED));
    }
}
