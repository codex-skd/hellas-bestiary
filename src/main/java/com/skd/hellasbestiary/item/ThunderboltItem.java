package com.skd.hellasbestiary.item;

import net.minecraft.world.InteractionResult;
import com.skd.hellasbestiary.HBConfig;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.enchantment.HBEnchantments;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class ThunderboltItem extends Item {

    public ThunderboltItem(final Item.Properties properties) {
        super(properties.repairable(HBRegistry.ItemReg.ICHOR.get()));
    }

    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        if (stack.getMaxDamage() - stack.getDamageValue() <= 1) {
            return InteractionResult.FAIL;
        }
        if (!level.isRaining() && !level.isThundering()) {
            player.sendOverlayMessage(Component.translatable(getDescriptionId() + ".use.deny.rain"));
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide()) {
            final BlockHitResult raytrace = HBItemUtil.raytraceFromEntity(player, 64.0F);
            if (raytrace.getType() != HitResult.Type.MISS) {
                final LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
                if (bolt != null) {
                    bolt.setPos(raytrace.getLocation());
                    level.addFreshEntity(bolt);
                }
                int damageAmount = HBConfig.CONFIG.THUNDERBOLT_DURABILITY_ON_USE.get();
                final int fireflashLevel = HBEnchantments.getLevel(stack, level, HBEnchantments.FIREFLASH);
                final boolean fireflash = HBConfig.CONFIG.FIREFLASH_ENABLED.get() && fireflashLevel > 0;
                if (fireflash) {
                    damageAmount = HBConfig.CONFIG.THUNDERBOLT_DURABILITY_ON_FIREFLASH.get();
                    final Level.ExplosionInteraction mode = HBConfig.CONFIG.FIREFLASH_DESTROYS_BLOCKS.get()
                            ? Level.ExplosionInteraction.BLOCK : Level.ExplosionInteraction.NONE;
                    level.explode(player, raytrace.getLocation().x(), raytrace.getLocation().y(), raytrace.getLocation().z(),
                            fireflashLevel * 1.64F, true, mode);
                }
                player.getCooldowns().addCooldown(stack, HBConfig.CONFIG.THUNDERBOLT_COOLDOWN.get() / (fireflash ? 2 : 1));
                if (!player.isCreative() && damageAmount > 0) {
                    stack.hurtAndBreak(damageAmount, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
                }
            }
        }

        return InteractionResult.SUCCESS;
    }
}
