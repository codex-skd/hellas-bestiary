package com.skd.hellasbestiary.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.PythonModel;
import com.skd.hellasbestiary.entity.boss.Python;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class PythonRenderer<T extends Python> extends MobRenderer<T, PythonModel<T>> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/python.png");
    protected static final float SCALE = 1.4F;

    public PythonRenderer(EntityRendererProvider.Context context) {
        super(context, new PythonModel<>(context.bakeLayer(PythonModel.PYTHON_MODEL_RESOURCE)), 0.75F);
    }

    @Override
    protected void scale(final T entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    @Override
    public ResourceLocation getTextureLocation(final T entity) {
        return TEXTURE;
    }
}
