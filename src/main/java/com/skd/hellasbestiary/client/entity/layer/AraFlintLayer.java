package com.skd.hellasbestiary.client.entity.layer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.skd.hellasbestiary.client.entity.model.AraModel;
import com.skd.hellasbestiary.entity.monster.Ara;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class AraFlintLayer<T extends Ara> extends RenderLayer<HBRenderState<T>, AraModel<T>> {

    protected ItemStack itemStack;

    public AraFlintLayer(RenderLayerParent<HBRenderState<T>, AraModel<T>> parent) {
        super(parent);
    }

    @Override
    public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int packedLight,
                       final HBRenderState<T> state, final float yRot, final float xRot) {
        final T entity = state.entity;
        final float partialTick = state.partialTick;
        if (null == itemStack) {
            itemStack = new ItemStack(Items.FLINT);
        }
        if (!entity.isInvisible()) {
            final float scale = 0.25F;
            final float tx = (4.0F / 16.0F) * scale;
            final float ty = (12.0F / 16.0F) * scale;
            final float tz = (-2.0F / 16.0F) * scale;
            final float spin = 180.0F + (180.0F) * Mth.cos((entity.tickCount + entity.getId() * 3 + partialTick) * 0.08F);
            poseStack.pushPose();
            this.getParentModel().body.translateAndRotate(poseStack);
            poseStack.translate(tx, ty, tz);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            poseStack.scale(scale, -scale, -scale);
            poseStack.mulPose(Axis.YP.rotationDegrees(spin));
            HBLayerUtil.submitItem(entity, itemStack, ItemDisplayContext.FIXED, poseStack, collector, packedLight, state);
            poseStack.popPose();
        }
    }
}
