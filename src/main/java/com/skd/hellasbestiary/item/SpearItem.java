package com.skd.hellasbestiary.item;

import net.minecraft.world.InteractionResult;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.misc.Spear;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A throwable pole-arm with extended reach.
 *
 * <p>The actual thrown projectile is stubbed until phase F5 (entities). Melee
 * behaviour is fully functional.</p>
 */
public class SpearItem extends Item {

    private static final Identifier ATTACK_RANGE_ID = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "spear_attack_range");

    protected final float attackRange;
    protected final int setFire;

    public SpearItem(final ToolMaterial m, final Item.Properties properties) {
        this(m, 0.25F, properties);
    }

    public SpearItem(final ToolMaterial m, final float attackRange, final Item.Properties properties) {
        this(m, attackRange, properties, 0);
    }

    public SpearItem(final ToolMaterial m, final float attackRange, final Item.Properties properties, final int setFire) {
        super(properties.durability(m.durability()).enchantable(Math.max(1, m.enchantmentValue() / 2)).repairable(m.repairItems()).component(DataComponents.WEAPON, new Weapon(1)).attributes(createAttributes(m, attackRange)));
        this.attackRange = attackRange;
        this.setFire = setFire;
    }

    private static ItemAttributeModifiers createAttributes(final ToolMaterial m, final float attackRange) {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 5.0D + m.attackDamageBonus(), AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED,
                        new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.9D, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ENTITY_INTERACTION_RANGE,
                        new AttributeModifier(ATTACK_RANGE_ID, attackRange, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .build();
    }

    public boolean canDestroyBlock(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final LivingEntity user) {
        return !(user instanceof Player player && player.isCreative());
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

        final int useDuration = this.getUseDuration(stack, entity) - duration;
        if (useDuration < 10) {
            return false;
        }

        if (!level.isClientSide()) {
            throwSpear(level, player, stack);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        return true;
    }

    protected void throwSpear(final Level level, final Player thrower, final ItemStack stack) {
        stack.hurtAndBreak(1, thrower, thrower.getUsedItemHand() == InteractionHand.MAIN_HAND
                ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        final Spear spear = new Spear(level, thrower, stack, this.setFire);
        spear.shootFromRotation(thrower, thrower.getXRot(), thrower.getYRot(), 0.0F, 2.5F, 1.0F);
        if (thrower.isCreative()) {
            spear.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        } else {
            thrower.getInventory().removeItem(stack);
        }
        level.addFreshEntity(spear);
        level.playSound(null, thrower.getX(), thrower.getY(), thrower.getZ(),
                SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        if (stack.getDamageValue() >= stack.getMaxDamage() - 1) {
            return InteractionResult.FAIL;
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    public static final String KEY_MOB_EFFECT = "Potion";

    @Override
    public void hurtEnemy(final ItemStack stack, final LivingEntity target, final LivingEntity user) {
        applyMobEffect(stack, target);
    }

    /** Applies the effect stored in the custom data of the item, if any **/
    public static void applyMobEffect(final ItemStack stack, final LivingEntity target) {
        if (target.level().isClientSide()) {
            return;
        }
        final CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData != null && customData.contains(KEY_MOB_EFFECT)) {
            final CompoundTag nbt = customData.copyTag().getCompoundOrEmpty(KEY_MOB_EFFECT);
            final Identifier effectId = Identifier.tryParse(nbt.getStringOr(KEY_MOB_EFFECT, ""));
            if (effectId != null) {
                BuiltInRegistries.MOB_EFFECT.get(effectId).ifPresent(effect -> target.addEffect(
                        new MobEffectInstance(effect, nbt.getIntOr("Duration", 0), nbt.getIntOr("Amplifier", 0))));
            }
        }
    }

    @Override
    public boolean mineBlock(final ItemStack stack, final Level level, final BlockState state,
                             final BlockPos pos, final LivingEntity entity) {
        if (state.getDestroySpeed(level, pos) != 0.0D) {
            stack.hurtAndBreak(2, entity, EquipmentSlot.MAINHAND);
        }
        return true;
    }
}
