package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Helmet that grants invisibility while worn.
 */
public class HelmOfDarknessItem extends ArmorItem {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/models/armor/avernal_layer_1.png");

    public HelmOfDarknessItem(final net.minecraft.core.Holder<ArmorMaterial> material, final Properties properties) {
        super(material, ArmorItem.Type.HELMET, properties);
    }

    @Override
    public void inventoryTick(final ItemStack stack, final Level level, final Entity entity,
                              final int slotId, final boolean isSelected) {
        if (entity instanceof LivingEntity living && living.getItemBySlot(EquipmentSlot.HEAD).is(this)) {
            living.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 30, 0, false, false));
        }
    }

    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final List<Component> tooltip, final TooltipFlag flag) {
        tooltip.add(Component.translatable(this.getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GRAY));
    }

    @Nullable
    @Override
    public ResourceLocation getArmorTexture(final ItemStack stack, final Entity entity, final EquipmentSlot slot,
                                            final ArmorMaterial.Layer layer, final boolean inner) {
        return TEXTURE;
    }
}
