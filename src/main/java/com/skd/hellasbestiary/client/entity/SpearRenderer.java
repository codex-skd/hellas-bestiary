package com.skd.hellasbestiary.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.SpearModel;
import com.skd.hellasbestiary.entity.misc.Spear;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class SpearRenderer<T extends Spear> extends EntityRenderer<T> {

    private final SpearModel model;

    public SpearRenderer(final EntityRendererProvider.Context context) {
        super(context);
        model = new SpearModel(context.bakeLayer(SpearModel.SPEAR_MODEL_RESOURCE));
    }

    @Override
    public void render(final T entity, final float renderOffsetX, final float partialTick, final PoseStack poseStack,
                       final MultiBufferSource bufferSource, final int packedLight) {
        poseStack.pushPose();

        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTick, entity.yRotO, entity.getYRot()) - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTick, entity.xRotO, entity.getXRot()) + 90.0F));

        final VertexConsumer vertexconsumer = ItemRenderer.getFoilBufferDirect(bufferSource, this.model.renderType(getTextureLocation(entity)), false, entity.hasFoil());
        this.model.renderToBuffer(poseStack, vertexconsumer, packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        poseStack.popPose();

        super.render(entity, renderOffsetX, partialTick, poseStack, bufferSource, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(final T entity) {
        return entity.getTexture();
    }
}
