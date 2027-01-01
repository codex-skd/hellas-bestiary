package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HBConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;

import java.util.List;

/**
 * A staff that fills empty buckets with milk and empty bottles with water.
 */
public class ThyrsusItem extends TieredItem {

    public ThyrsusItem(final Tier tier, final float attackDamage, final float attackSpeed, final Item.Properties properties) {
        super(tier, properties.attributes(createAttributes(tier, attackDamage, attackSpeed)));
    }

    private static ItemAttributeModifiers createAttributes(final Tier tier, final float attackDamage, final float attackSpeed) {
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
    public boolean hurtEnemy(final ItemStack stack, final LivingEntity target, final LivingEntity owner) {
        stack.hurtAndBreak(1, owner, EquipmentSlot.MAINHAND);
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack mainhandItem = player.getItemInHand(hand);
        final InteractionHand offhand = (hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        final ItemStack offhandItem = player.getItemInHand(offhand);
        boolean success = false;

        if (offhandItem.is(Items.BUCKET) && offhandItem.getItem() instanceof BucketItem bucketItem && bucketItem.getFluid().isSame(Fluids.EMPTY)) {
            offhandItem.shrink(1);
            player.getInventory().add(new ItemStack(Items.MILK_BUCKET));
            success = true;
        }
        if (offhandItem.is(Items.GLASS_BOTTLE)) {
            offhandItem.shrink(1);
            player.getInventory().add(PotionContents.createItemStack(Items.POTION, Potions.WATER));
            success = true;
        }

        if (success) {
            player.getCooldowns().addCooldown(this, HBConfig.CONFIG.THYRSUS_COOLDOWN.get());
            if (!player.isCreative()) {
                mainhandItem.hurtAndBreak(HBConfig.CONFIG.THYRSUS_DURABILITY_ON_USE.get(), player,
                        hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            }
        }

        return InteractionResultHolder.sidedSuccess(mainhandItem, level.isClientSide());
    }

    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final List<Component> tooltip, final TooltipFlag flag) {
        tooltip.add(Component.translatable(this.getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GRAY));
    }
}
