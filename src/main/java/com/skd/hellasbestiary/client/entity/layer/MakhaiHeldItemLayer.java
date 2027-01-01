package com.skd.hellasbestiary.client.entity.layer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.skd.hellasbestiary.client.entity.model.MakhaiModel;
import com.skd.hellasbestiary.entity.Makhai;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class MakhaiHeldItemLayer<T extends Makhai> extends RenderLayer<HBRenderState<T>, MakhaiModel<T>> {

    public MakhaiHeldItemLayer(RenderLayerParent<HBRenderState<T>, MakhaiModel<T>> parent) {
        super(parent);
    }

    @Override
    public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int packedLight,
                       final HBRenderState<T> state, final float yRot, final float xRot) {
        final T entity = state.entity;
        if (!entity.isInvisible()) {
            ItemStack left = entity.getItemBySlot(EquipmentSlot.OFFHAND);
            ItemStack right = entity.getItemBySlot(EquipmentSlot.MAINHAND);
            if (!left.isEmpty()) {
                renderItem(poseStack, collector, packedLight, state, getParentModel().backRightArm, left, 0.0F, 0.0F, 0.0F, 0.0F);
                renderItem(poseStack, collector, packedLight, state, getParentModel().backLeftArm, left, -0.175F, 0.025F, 0.0F, 0.0F);
            }
            if (!right.isEmpty()) {
                renderItem(poseStack, collector, packedLight, state, getParentModel().frontLeftArm, right, -0.125F, 0.0F, 0.0F, 0.0F);
                renderItem(poseStack, collector, packedLight, state, getParentModel().frontRightArm, right, 0.125F, 0.175F, 0.0F, -90.0F);
            }
        }
    }

    private void renderItem(final PoseStack poseStack, final SubmitNodeCollector collector, final int packedLight, final HBRenderState<T> state,
                            ModelPart arm, ItemStack item, float offsetX, float offsetY, float offsetZ, float rotation) {
        poseStack.pushPose();
        arm.translateAndRotate(poseStack);
        poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.translate(1.0F / 16.0F, 0.125D, -0.625D);
        poseStack.translate(offsetX, offsetY - 0.3D, offsetZ + 0.125D);
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(rotation));
        HBLayerUtil.submitItem(state.entity, item, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, poseStack, collector, packedLight, state);
        poseStack.popPose();
    }
}
