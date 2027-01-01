package com.skd.hellasbestiary.item;

import net.minecraft.world.InteractionResult;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.entity.misc.WebBall;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class WebBallItem extends Item {

    public WebBallItem(final Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        player.getCooldowns().addCooldown(stack, 10);
        if (!level.isClientSide()) {
            final WebBall webBall = WebBall.create(level, player);
            webBall.setWebType(true, false, false);
            webBall.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
            level.addFreshEntity(webBall);
        }
        if (!player.isCreative()) {
            stack.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }
}
