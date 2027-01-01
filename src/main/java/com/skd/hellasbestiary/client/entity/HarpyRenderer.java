package com.skd.hellasbestiary.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.HarpyModel;
import com.skd.hellasbestiary.entity.monster.Harpy;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class HarpyRenderer<T extends Harpy> extends HumanoidMobRenderer<T, HarpyModel<T>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/harpy.png");

    public HarpyRenderer(EntityRendererProvider.Context context) {
        super(context, new HarpyModel<>(context.bakeLayer(HarpyModel.HARPY_MODEL_RESOURCE)), 0.5F);
    }

    @Override
    protected void scale(final T entity, PoseStack poseStack, float partialTick) {
        final float flyingTime = entity.getFlyingTime(partialTick);
        poseStack.mulPose(Axis.XP.rotationDegrees(flyingTime * 10.0F));
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return TEXTURE;
    }
}
