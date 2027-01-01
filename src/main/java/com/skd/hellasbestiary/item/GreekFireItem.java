package com.skd.hellasbestiary.item;

import net.minecraft.world.InteractionResult;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.entity.misc.GreekFire;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class GreekFireItem extends Item {

    public GreekFireItem(final Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        player.getCooldowns().addCooldown(stack, 10);
        if (!level.isClientSide()) {
            final GreekFire fire = GreekFire.create(level, player);
            fire.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
            level.addFreshEntity(fire);
        }
        if (!player.isCreative()) {
            stack.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }
}
