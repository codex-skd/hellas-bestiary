package com.skd.hellasbestiary.item;

import org.jetbrains.annotations.Nullable;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.block.GoldenStringBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class GoldenBallItem extends Item {

    public GoldenBallItem(final Item.Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(final ItemStack itemStack, final ServerLevel level, final Entity entity,
                              @Nullable final EquipmentSlot slot) {
        boolean mainhand;
        if (entity instanceof Player livingEntity && livingEntity.tickCount % 4 == 0
                && !level.isOutsideBuildHeight(livingEntity.blockPosition())
                && ((mainhand = livingEntity.getMainHandItem().getItem() == this) || (livingEntity.getOffhandItem().getItem() == this))
                && !level.structureManager().getAllStructuresAt(entity.blockPosition()).isEmpty()) {
            final InteractionHand hand = mainhand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            final BlockPos pos = livingEntity.blockPosition();
            BlockState current = level.getBlockState(pos);
            final BlockState string = HBRegistry.BlockReg.GOLDEN_STRING.get().defaultBlockState();
            final boolean isString = current.is(HBRegistry.BlockReg.GOLDEN_STRING.get());
            if (isString && current.getValue(GoldenStringBlock.AGE) > 0) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            } else if (!isString && current.canBeReplaced() && string.canSurvive(level, pos)) {
                level.setBlock(pos, string, Block.UPDATE_ALL);
                livingEntity.getItemInHand(hand).hurtAndBreak(1, livingEntity, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            }
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(final ItemStack oldStack, final ItemStack newStack, final boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }
}
