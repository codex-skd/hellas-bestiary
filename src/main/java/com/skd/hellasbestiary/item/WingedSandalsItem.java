package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HBConfig;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Boots that grant speed, jump boost and step height while worn.
 *
 * <p>Auto-applies the Overstep enchantment.</p>
 */
public class WingedSandalsItem extends ArmorItem {

    public static final int BROKEN = 2;

    private static final ResourceLocation SPEED_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "winged_sandals_speed");
    private static final ResourceLocation STEP_HEIGHT_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "winged_sandals_step_height");

    private static final double SPEED_BONUS = 1.5D;
    private static final double STEP_HEIGHT_BONUS = 0.62D;

    public WingedSandalsItem(final Holder<ArmorMaterial> material, final Properties properties) {
        super(material, ArmorItem.Type.BOOTS, properties);
    }

    @Override
    public void inventoryTick(final ItemStack stack, final Level level, final Entity entity,
                              final int slotId, final boolean isSelected) {
        if (!level.isClientSide()) {
            applyOverstep(stack, level);
        }
        if (entity instanceof LivingEntity living && living.getItemBySlot(EquipmentSlot.FEET).is(this)
                && stack.getMaxDamage() - stack.getDamageValue() > BROKEN) {
            living.addEffect(new MobEffectInstance(MobEffects.JUMP, 30, 4, false, false, false));
            living.fallDistance = 0;
            if (level.getRandom().nextFloat() < HBConfig.CONFIG.getWingedSandalsDurabilityChance()) {
                stack.hurtAndBreak(1, living, EquipmentSlot.FEET);
            }
        }
    }

    @Override
    public void onCraftedBy(final ItemStack stack, final Level level, final Player player) {
        if (!level.isClientSide()) {
            applyOverstep(stack, level);
        }
    }

    private static void applyOverstep(final ItemStack stack, final Level level) {
        final Holder<Enchantment> overstep = level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(HBRegistry.EnchantmentReg.OVERSTEP);
        if (EnchantmentHelper.getItemEnchantmentLevel(overstep, stack) < 1) {
            stack.enchant(overstep, 1);
        }
    }

    @Override
    public boolean isFoil(final ItemStack stack) {
        // Without the Overstep enchantment the foil behaviour reverts to vanilla.
        return super.isFoil(stack);
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(final ItemStack stack) {
        final ItemAttributeModifiers base = super.getDefaultAttributeModifiers();
        // no speed or step height bonus when the sandals are too damaged
        if (stack.getMaxDamage() - stack.getDamageValue() <= BROKEN) {
            return base;
        }
        return base.withModifierAdded(Attributes.MOVEMENT_SPEED,
                        new AttributeModifier(SPEED_MODIFIER_ID, SPEED_BONUS, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL),
                        EquipmentSlotGroup.FEET)
                .withModifierAdded(Attributes.STEP_HEIGHT,
                        new AttributeModifier(STEP_HEIGHT_MODIFIER_ID, STEP_HEIGHT_BONUS, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.FEET);
    }

    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final List<Component> tooltip, final TooltipFlag flag) {
        if (stack.getMaxDamage() - stack.getDamageValue() <= BROKEN) {
            tooltip.add(Component.translatable("item.tooltip.broken").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }
        tooltip.add(Component.translatable(MobEffects.JUMP.value().getDescriptionId()).withStyle(ChatFormatting.AQUA)
                .append(" ").append(Component.translatable("enchantment.level.5").withStyle(ChatFormatting.AQUA)));
    }

    @Nullable
    @Override
    public ResourceLocation getArmorTexture(final ItemStack stack, final Entity entity, final EquipmentSlot slot,
                                            final ArmorMaterial.Layer layer, final boolean inner) {
        return ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/models/armor/winged_layer_2.png");
    }

    @Override
    public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        consumer.accept(new net.minecraftforge.client.extensions.common.IClientItemExtensions() {
            private com.skd.hellasbestiary.client.armor.WingedSandalsModel model;

            @Override
            public net.minecraft.client.model.HumanoidModel<?> getHumanoidArmorModel(LivingEntity entityLiving, ItemStack itemStack, EquipmentSlot armorSlot, net.minecraft.client.model.HumanoidModel<?> _default) {
                if (null == model) {
                    model = new com.skd.hellasbestiary.client.armor.WingedSandalsModel(
                            net.minecraft.client.Minecraft.getInstance().getEntityModels()
                                    .bakeLayer(com.skd.hellasbestiary.client.armor.WingedSandalsModel.WINGED_SANDALS_MODEL_RESOURCE));
                }
                model.setupWingsAnim(entityLiving);
                return model;
            }
        });
    }
}
