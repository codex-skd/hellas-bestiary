package com.skd.hellasbestiary.client.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.client.entity.model.SatyrModel;
import com.skd.hellasbestiary.entity.Satyr;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class SatyrPanfluteLayer<T extends Satyr> extends RenderLayer<T, SatyrModel<T>> {

    private static ItemStack panflute;

    public SatyrPanfluteLayer(RenderLayerParent<T, SatyrModel<T>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (null == panflute) {
            panflute = new ItemStack(HBRegistry.ItemReg.PANFLUTE.get());
        }
        if (!entity.isInvisible() && entity.holdingPanfluteTime > 0) {
            poseStack.pushPose();
            this.getParentModel().translateToHand(HumanoidArm.RIGHT, poseStack);
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            poseStack.translate(1.0F / 16.0F, 2.0F / 16.0F, -10.0F / 16.0F);
            Minecraft.getInstance().getItemRenderer().renderStatic(entity, panflute, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                    false, poseStack, multiBufferSource, entity.level(), packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, entity.getId());
            poseStack.popPose();
        }
    }
}
