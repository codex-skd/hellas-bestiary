package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.misc.Spear;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A throwable pole-arm with extended reach.
 *
 * <p>The actual thrown projectile is stubbed until phase F5 (entities). Melee
 * behaviour is fully functional.</p>
 */
public class SpearItem extends TieredItem {

    private static final ResourceLocation ATTACK_RANGE_ID = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "spear_attack_range");

    protected final float attackRange;
    protected final int setFire;

    public SpearItem(final Tier tier, final Item.Properties properties) {
        this(tier, 0.25F, properties);
    }

    public SpearItem(final Tier tier, final float attackRange, final Item.Properties properties) {
        this(tier, attackRange, properties, 0);
    }

    public SpearItem(final Tier tier, final float attackRange, final Item.Properties properties, final int setFire) {
        super(tier, properties.attributes(createAttributes(tier, attackRange)));
        this.attackRange = attackRange;
        this.setFire = setFire;
    }

    private static ItemAttributeModifiers createAttributes(final Tier tier, final float attackRange) {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 5.0D + tier.getAttackDamageBonus(), AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED,
                        new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.9D, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ENTITY_INTERACTION_RANGE,
                        new AttributeModifier(ATTACK_RANGE_ID, attackRange, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .build();
    }

    @Override
    public boolean canAttackBlock(final BlockState state, final Level level, final BlockPos pos, final Player player) {
        return !player.isCreative();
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

        final int useDuration = this.getUseDuration(stack, entity) - duration;
        if (useDuration < 10) {
            return;
        }

        if (!level.isClientSide()) {
            throwSpear(level, player, stack);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
    }

    protected void throwSpear(final Level level, final Player thrower, final ItemStack stack) {
        stack.hurtAndBreak(1, thrower, thrower.getUsedItemHand() == InteractionHand.MAIN_HAND
                ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        final Spear spear = new Spear(level, thrower, stack, this.setFire);
        spear.shootFromRotation(thrower, thrower.getXRot(), thrower.getYRot(), 0.0F, 2.5F, 1.0F);
        if (thrower.isCreative()) {
            spear.pickup = net.minecraft.world.entity.projectile.AbstractArrow.Pickup.CREATIVE_ONLY;
        } else {
            thrower.getInventory().removeItem(stack);
        }
        level.addFreshEntity(spear);
        level.playSound(null, thrower.getX(), thrower.getY(), thrower.getZ(),
                SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        if (stack.getDamageValue() >= stack.getMaxDamage() - 1) {
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    public static final String KEY_MOB_EFFECT = "Potion";

    @Override
    public boolean hurtEnemy(final ItemStack stack, final LivingEntity target, final LivingEntity user) {
        stack.hurtAndBreak(1, user, EquipmentSlot.MAINHAND);
        applyMobEffect(stack, target);
        return true;
    }

    /** Applies the effect stored in the custom data of the item, if any **/
    public static void applyMobEffect(final ItemStack stack, final LivingEntity target) {
        final CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (target.level().isClientSide() || customData == null || !customData.contains(KEY_MOB_EFFECT)) {
            return;
        }
        final CompoundTag nbt = customData.copyTag().getCompound(KEY_MOB_EFFECT);
        final ResourceLocation id = ResourceLocation.tryParse(nbt.getString(KEY_MOB_EFFECT));
        if (id != null) {
            BuiltInRegistries.MOB_EFFECT.getHolder(id).ifPresent(effect ->
                    target.addEffect(new MobEffectInstance(effect, nbt.getInt("Duration"), nbt.getInt("Amplifier"))));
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

    @Override
    public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        consumer.accept(new net.minecraftforge.client.extensions.common.IClientItemExtensions() {
            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return com.skd.hellasbestiary.client.item.SpearItemRenderer.getInstance();
            }
        });
    }

    @Override
    public int getEnchantmentValue() {
        return Math.max(1, super.getEnchantmentValue() / 2);
    }
}
