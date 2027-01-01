package com.skd.hellasbestiary.item;

import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.component.TooltipDisplay;
import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;


/**
 * Helmet that grants invisibility while worn.
 */
public class HelmOfDarknessItem extends Item {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/models/armor/avernal_layer_1.png");

    public HelmOfDarknessItem(final ArmorMaterial material, final Properties properties) {
        super(properties.humanoidArmor(material, ArmorType.HELMET));
    }

    @Override
    public void inventoryTick(final ItemStack stack, final ServerLevel level, final Entity entity,
                              @Nullable final EquipmentSlot slot) {
        if (entity instanceof Player living && living.getItemBySlot(EquipmentSlot.HEAD).is(this)) {
            living.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 30, 0, false, false));
        }
    }

    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final TooltipDisplay display,
                                final Consumer<Component> tooltip, final TooltipFlag flag) {
        tooltip.accept(Component.translatable(this.getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GRAY));
    }

    public static Identifier getArmorTexture() {
        return TEXTURE;
    }
}
