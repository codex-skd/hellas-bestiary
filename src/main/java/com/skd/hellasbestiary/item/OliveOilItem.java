package com.skd.hellasbestiary.item;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

public class OliveOilItem extends BlockItem {

    public OliveOilItem(final Block block, final Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult place(BlockPlaceContext blockPlaceContext) {
        final ItemStack stack = blockPlaceContext.getItemInHand();
        final ItemStackTemplate remainder = stack.getCraftingRemainder();
        final ItemStack container = remainder == null ? ItemStack.EMPTY : remainder.create();
        InteractionResult result = super.place(blockPlaceContext);
        if (result.consumesAction() && !blockPlaceContext.getLevel().isClientSide() && blockPlaceContext.getPlayer() != null && !blockPlaceContext.getPlayer().isCreative()) {
            blockPlaceContext.getPlayer().addItem(container);
        }
        return result;
    }
}
