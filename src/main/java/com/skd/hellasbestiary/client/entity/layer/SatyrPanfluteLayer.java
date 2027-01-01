package com.skd.hellasbestiary.client.entity.layer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.client.entity.model.SatyrModel;
import com.skd.hellasbestiary.entity.Satyr;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class SatyrPanfluteLayer<T extends Satyr> extends RenderLayer<HBRenderState<T>, SatyrModel<T>> {

    private static ItemStack panflute;

    public SatyrPanfluteLayer(RenderLayerParent<HBRenderState<T>, SatyrModel<T>> parent) {
        super(parent);
    }

    @Override
    public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int packedLight,
                       final HBRenderState<T> state, final float yRot, final float xRot) {
        final T entity = state.entity;
        if (null == panflute) {
            panflute = new ItemStack(HBRegistry.ItemReg.PANFLUTE.get());
        }
        if (!entity.isInvisible() && entity.holdingPanfluteTime > 0) {
            poseStack.pushPose();
            this.getParentModel().translateToHand(state, HumanoidArm.RIGHT, poseStack);
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            poseStack.translate(1.0F / 16.0F, 2.0F / 16.0F, -10.0F / 16.0F);
            HBLayerUtil.submitItem(entity, panflute, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, poseStack, collector, packedLight, state);
            poseStack.popPose();
        }
    }
}
