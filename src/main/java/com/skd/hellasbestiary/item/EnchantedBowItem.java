package com.skd.hellasbestiary.item;

import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.component.TooltipDisplay;
import com.skd.hellasbestiary.HBConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;


public abstract class EnchantedBowItem extends BowItem {

    public EnchantedBowItem(final Item.Properties properties) {
        super(properties);
    }

    @Override
    public boolean releaseUsing(final ItemStack stack, final Level level, final LivingEntity entity, final int timeLeft) {
        if (!(entity instanceof Player player)) {
            return false;
        }
        final boolean doNotConsume = player.getAbilities().instabuild;
        ItemStack ammo = player.getProjectile(stack);

        int useDuration = this.getUseDuration(stack, entity) - timeLeft;
        useDuration = net.neoforged.neoforge.event.EventHooks.onArrowLoose(stack, level, player, useDuration, !ammo.isEmpty() || doNotConsume);
        if (useDuration < 0) {
            return false;
        }

        if (!ammo.isEmpty() || doNotConsume) {
            if (ammo.isEmpty()) {
                ammo = new ItemStack(Items.ARROW);
            }

            final float power = getPowerForTime(useDuration);
            if (!(power < 0.1F)) {
                final boolean isInfinite = player.getAbilities().instabuild
                        || (ammo.getItem() instanceof ArrowItem arrowItem && arrowItem.isInfinite(ammo, stack, player));
                if (!level.isClientSide() && level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                    shootArrow(serverLevel, stack, ammo, power, 1.0F, isInfinite, player);
                    for (int i = 1, arrowCount = getArrowCount(stack); i < arrowCount; i++) {
                        shootArrow(serverLevel, stack, ammo, power, 8.0F, true, player);
                    }
                    final int damage = getDamageOnUse(stack);
                    if (damage > 0) {
                        stack.hurtAndBreak(damage, player, player.getUsedItemHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
                    }
                }
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F,
                        1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + power * 0.5F);
                if (!isInfinite && !player.getAbilities().instabuild) {
                    ammo.shrink(1);
                    if (ammo.isEmpty()) {
                        player.getInventory().removeItem(ammo);
                    }
                }
                player.awardStat(Stats.ITEM_USED.get(this));
                return true;
            }
        }
        return false;
    }

    protected AbstractArrow shootArrow(final net.minecraft.server.level.ServerLevel level, final ItemStack itemStack,
                                       final ItemStack ammo, final float power, final float inaccuracy,
                                       final boolean creativePickup, final Player player) {
        final ArrowItem arrowitem = (ArrowItem) (ammo.getItem() instanceof ArrowItem ? ammo.getItem() : Items.ARROW);
        AbstractArrow arrow = arrowitem.createArrow(level, ammo, player, itemStack);
        arrow = customArrow(arrow, ammo, itemStack);
        final float velocity = power * 3.0F * getArrowVelocityMultiplier();
        arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, velocity, inaccuracy);
        if (power >= 1.0F) {
            arrow.setCritArrow(true);
        }
        // Apply vanilla enchantment effects (Power, Punch, Flame, etc.) from this bow.
        EnchantmentHelper.onProjectileSpawned(level, itemStack, arrow, item -> { });
        if (creativePickup || (player.getAbilities().instabuild && (ammo.is(Items.SPECTRAL_ARROW) || ammo.is(Items.TIPPED_ARROW)))) {
            arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        }
        level.addFreshEntity(arrow);
        return arrow;
    }

    protected abstract void checkAndApplyBaseEnchantments(final ItemStack stack, final Level level);

    protected abstract int getBaseEnchantmentCount();

    protected float getArrowVelocityMultiplier() {
        return 1.0F;
    }

    protected int getArrowCount(final ItemStack stack) {
        return 1;
    }

    protected int getDamageOnUse(final ItemStack stack) {
        return 1;
    }

    @Override
    public void onCraftedBy(final ItemStack stack, final Player player) {
        if (!player.level().isClientSide()) {
            checkAndApplyBaseEnchantments(stack, player.level());
        }
    }

    @Override
    public boolean isFoil(final ItemStack stack) {
        return super.isFoil(stack);
    }

    @Override
    public void inventoryTick(final ItemStack stack, final ServerLevel level, final Entity entity,
                              @Nullable final EquipmentSlot slot) {
        if (!level.isClientSide()) {
            checkAndApplyBaseEnchantments(stack, level);
        }
    }

    protected static Holder<Enchantment> enchantmentHolder(final Level level, final ResourceKey<Enchantment> key) {
        return level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
    }

    protected static void applyIfMissing(final ItemStack stack, final Level level, final ResourceKey<Enchantment> key, final int levelValue) {
        final Holder<Enchantment> holder = enchantmentHolder(level, key);
        if (EnchantmentHelper.getItemEnchantmentLevel(holder, stack) < levelValue) {
            stack.enchant(holder, levelValue);
        }
    }

    protected static String multishotDescriptionId() {
        return Enchantments.MULTISHOT.identifier().toLanguageKey("enchantment");
    }

    public static class AvernalBowItem extends EnchantedBowItem {
        public AvernalBowItem(final Item.Properties properties) {
            super(properties);
        }

        @Override
        protected void checkAndApplyBaseEnchantments(final ItemStack stack, final Level level) {
            applyIfMissing(stack, level, Enchantments.FLAME, 1);
            applyIfMissing(stack, level, Enchantments.VANISHING_CURSE, 1);
        }

        @Override
        protected int getBaseEnchantmentCount() {
            return 0;
        }

        @Override
        protected float getArrowVelocityMultiplier() {
            return 1.0F;
        }

        @Override
        protected int getDamageOnUse(final ItemStack stack) {
            return HBConfig.CONFIG.AVERNAL_BOW_DURABILITY_ON_USE.get();
        }
    }

    public static class ArtemisBowItem extends EnchantedBowItem {
        public ArtemisBowItem(final Item.Properties properties) {
            super(properties);
        }

        @Override
        protected void checkAndApplyBaseEnchantments(final ItemStack stack, final Level level) {
            applyIfMissing(stack, level, Enchantments.POWER, 5);
        }

        @Override
        protected int getBaseEnchantmentCount() {
            return 0;
        }

        @Override
        protected float getArrowVelocityMultiplier() {
            return 1.25F;
        }

        @Override
        protected int getArrowCount(final ItemStack stack) {
            return 3;
        }

        @Override
        protected int getDamageOnUse(final ItemStack stack) {
            return HBConfig.CONFIG.ARTEMIS_BOW_DURABILITY_ON_USE.get();
        }

        @Override
        public AbstractArrow customArrow(final AbstractArrow arrow, final ItemStack ammo, final ItemStack weapon) {
            arrow.setBaseDamage(arrow.baseDamage * 1.25D);
            return arrow;
        }

        @Override
        public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final TooltipDisplay display,
                                final Consumer<Component> tooltip, final TooltipFlag flag) {
            tooltip.accept(Component.translatable(multishotDescriptionId()).withStyle(ChatFormatting.AQUA)
                    .append(" ").append(Component.translatable("enchantment.level.2").withStyle(ChatFormatting.AQUA)));
        }
    }

    public static class ApolloBowItem extends EnchantedBowItem {
        public ApolloBowItem(final Item.Properties properties) {
            super(properties);
        }

        @Override
        protected void checkAndApplyBaseEnchantments(final ItemStack stack, final Level level) {
            applyIfMissing(stack, level, Enchantments.FLAME, 1);
        }

        @Override
        protected int getBaseEnchantmentCount() {
            return 0;
        }

        @Override
        protected float getArrowVelocityMultiplier() {
            return 1.5F;
        }

        @Override
        protected int getArrowCount(final ItemStack stack) {
            return 2;
        }

        @Override
        protected int getDamageOnUse(final ItemStack stack) {
            return HBConfig.CONFIG.APOLLO_BOW_DURABILITY_ON_USE.get();
        }

        @Override
        public AbstractArrow customArrow(final AbstractArrow arrow, final ItemStack ammo, final ItemStack weapon) {
            arrow.setBaseDamage(arrow.baseDamage * 1.75D);
            return arrow;
        }

        @Override
        public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final TooltipDisplay display,
                                final Consumer<Component> tooltip, final TooltipFlag flag) {
            tooltip.accept(Component.translatable(multishotDescriptionId()).withStyle(ChatFormatting.AQUA)
                    .append(" ").append(Component.translatable("enchantment.level.1").withStyle(ChatFormatting.AQUA)));
        }
    }
}
