package com.skd.hellasbestiary.client.entity.layer;

import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.SubmitNodeCollector;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.skd.hellasbestiary.client.entity.model.EmpusaModel;
import com.skd.hellasbestiary.entity.monster.Empusa;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.level.block.Blocks;

public class EmpusaHairLayer<T extends Empusa> extends RenderLayer<HBRenderState<T>, EmpusaModel<T>> {

    public EmpusaHairLayer(RenderLayerParent<HBRenderState<T>, EmpusaModel<T>> parent) {
        super(parent);
    }

    @Override
    public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int packedLight,
                       final HBRenderState<T> state, final float yRot, final float xRot) {
        final T entity = state.entity;
        if (!entity.isInvisible()) {
            final float scale = 0.5F;
            poseStack.pushPose();
            this.getParentModel().getHead().translateAndRotate(poseStack);
            poseStack.translate(0.5D * scale, -0.5, -0.5D * scale);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            poseStack.scale(scale, -scale, -scale);
            HBLayerUtil.submitBlock(Blocks.FIRE.defaultBlockState(), poseStack, collector, LightCoordsUtil.FULL_BRIGHT, state);
            poseStack.popPose();
        }
    }
}
