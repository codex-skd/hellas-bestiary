package com.skd.hellasbestiary.client.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Helpers of the layers that draw items and blocks on a creature.
 */
public final class HBLayerUtil {

    private static final BlockDisplayContext BLOCK_DISPLAY_CONTEXT = BlockDisplayContext.create();

    private HBLayerUtil() {
    }

    public static void submitItem(final LivingEntity entity, final ItemStack stack, final ItemDisplayContext context, final PoseStack poseStack,
                                  final SubmitNodeCollector collector, final int lightCoords, final EntityRenderState state) {
        final ItemStackRenderState item = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForLiving(item, stack, context, entity);
        item.submit(poseStack, collector, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
    }

    public static void submitBlock(final BlockState blockState, final PoseStack poseStack, final SubmitNodeCollector collector,
                                   final int lightCoords, final EntityRenderState state) {
        final BlockModelRenderState block = new BlockModelRenderState();
        Minecraft.getInstance().getBlockModelResolver().update(block, blockState, BLOCK_DISPLAY_CONTEXT);
        block.submit(poseStack, collector, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
    }
}
