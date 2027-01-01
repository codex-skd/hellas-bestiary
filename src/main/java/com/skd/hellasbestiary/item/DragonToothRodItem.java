package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.entity.misc.DragonToothHook;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

import javax.annotation.Nullable;
import java.util.List;

public class DragonToothRodItem extends FishingRodItem {

    protected static final int FISHING_LUCK_LEVEL = 3;
    private static final ResourceKey<Enchantment> FISHING_LUCK = Enchantments.LUCK_OF_THE_SEA;

    public DragonToothRodItem(final Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack itemstack = player.getItemInHand(hand);
        final DragonToothHook existing = findHook(level, player);
        if (existing != null) {
            if (!level.isClientSide()) {
                final int i = existing.retrieve(itemstack);
                itemstack.hurtAndBreak(i, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.NEUTRAL, 1.0F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
            player.gameEvent(GameEvent.ITEM_INTERACT_FINISH);
        } else {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FISHING_BOBBER_THROW, SoundSource.NEUTRAL, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
            if (!level.isClientSide() && level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                final int k = (int) EnchantmentHelper.getFishingTimeReduction(serverLevel, itemstack, player);
                final int j = EnchantmentHelper.getFishingLuckBonus(serverLevel, itemstack, player);
                final DragonToothHook hook = new DragonToothHook(player, serverLevel, j, k);
                level.addFreshEntity(hook);
            }
            player.awardStat(Stats.ITEM_USED.get(this));
            player.gameEvent(GameEvent.ITEM_INTERACT_START);
        }
        return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
    }

    @Nullable
    private static DragonToothHook findHook(final Level level, final Player player) {
        final List<DragonToothHook> hooks = level.getEntitiesOfClass(DragonToothHook.class,
                player.getBoundingBox().inflate(128.0D), h -> h.getPlayerOwner() == player && h.isAlive());
        return hooks.isEmpty() ? null : hooks.get(0);
    }

    @Override
    public void inventoryTick(final ItemStack stack, final Level level, final Entity entity,
                              final int itemSlot, final boolean isSelected) {
        if (!level.isClientSide()) {
            applyFishingLuck(stack, level);
        }
    }

    @Override
    public void onCraftedBy(final ItemStack stack, final Level level, final Player player) {
        if (!level.isClientSide()) {
            applyFishingLuck(stack, level);
        }
    }

    private static void applyFishingLuck(final ItemStack stack, final Level level) {
        final Holder<Enchantment> luck = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(FISHING_LUCK);
        if (EnchantmentHelper.getItemEnchantmentLevel(luck, stack) < FISHING_LUCK_LEVEL) {
            stack.enchant(luck, FISHING_LUCK_LEVEL);
        }
    }

    @Override
    public boolean isFoil(final ItemStack stack) {
        return super.isFoil(stack);
    }
}
