package com.skd.hellasbestiary.client.entity.layer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.skd.hellasbestiary.client.entity.model.PalladiumModel;
import com.skd.hellasbestiary.entity.Palladium;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class PalladiumTorchLayer<T extends Palladium> extends RenderLayer<HBRenderState<T>, PalladiumModel<T>> {

    private static final ItemStack itemStack = new ItemStack(Items.SOUL_TORCH);

    public PalladiumTorchLayer(RenderLayerParent<HBRenderState<T>, PalladiumModel<T>> parent) {
        super(parent);
    }

    @Override
    public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int packedLight,
                       final HBRenderState<T> state, final float yRot, final float xRot) {
        final T entity = state.entity;
        if (!entity.isInvisible()) {
            poseStack.pushPose();
            // transforms
            this.getParentModel().translateToHand(state, HumanoidArm.RIGHT, poseStack);
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            poseStack.translate(1.0F / 16.0F, 0.125D, -0.625D);
            // render the item stack
            HBLayerUtil.submitItem(entity, itemStack, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, poseStack, collector, packedLight, state);
            // finish rendering
            poseStack.popPose();
        }
    }
}
