package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.PythonModel;
import com.skd.hellasbestiary.entity.boss.Python;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class PythonRenderer<T extends Python> extends HBMobRenderer<T, PythonModel<T>> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/python.png");
    protected static final float SCALE = 1.4F;

    public PythonRenderer(EntityRendererProvider.Context context) {
        super(context, new PythonModel<>(context.bakeLayer(PythonModel.PYTHON_MODEL_RESOURCE)), 0.75F);
    }

    @Override
    protected void scale(final HBRenderState<T> state, final PoseStack poseStack) {
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<T> state) {
        return TEXTURE;
    }
}
