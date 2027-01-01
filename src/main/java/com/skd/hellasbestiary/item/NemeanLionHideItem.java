package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * The hide of the Nemean Lion: a helmet that blocks projectiles from behind.
 */
public class NemeanLionHideItem extends ArmorItem {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/models/armor/nemean_layer_1.png");

    public NemeanLionHideItem(final net.minecraft.core.Holder<ArmorMaterial> material, final ArmorItem.Type type, final Properties properties) {
        super(material, type, properties);
    }

    public static boolean isImmune(final LivingEntity entity, final Projectile projectile, final double dotProduct) {
        return dotProduct > 0.70D;
    }

    @Override
    public boolean isEnchantable(final ItemStack stack) {
        return false;
    }

    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final List<Component> tooltip, final TooltipFlag flag) {
        tooltip.add(Component.translatable(this.getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GOLD));
    }

    @Nullable
    @Override
    public ResourceLocation getArmorTexture(final ItemStack stack, final Entity entity, final EquipmentSlot slot,
                                            final ArmorMaterial.Layer layer, final boolean inner) {
        return TEXTURE;
    }

    @Override
    public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        consumer.accept(new net.minecraftforge.client.extensions.common.IClientItemExtensions() {
            private com.skd.hellasbestiary.client.armor.NemeanArmorModel<LivingEntity> model;

            @Override
            public net.minecraft.client.model.HumanoidModel<?> getHumanoidArmorModel(LivingEntity entityLiving, ItemStack itemStack, EquipmentSlot armorSlot, net.minecraft.client.model.HumanoidModel<?> _default) {
                if (null == model) {
                    model = new com.skd.hellasbestiary.client.armor.NemeanArmorModel<LivingEntity>(
                            net.minecraft.client.Minecraft.getInstance().getEntityModels()
                                    .bakeLayer(com.skd.hellasbestiary.client.armor.NemeanArmorModel.NEMEAN_ARMOR_MODEL_RESOURCE));
                }
                model.copyRotations(_default);
                return model;
            }
        });
    }
}
