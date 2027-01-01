package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.MinotaurModel;
import com.skd.hellasbestiary.entity.monster.Minotaur;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class MinotaurRenderer<T extends Minotaur> extends HBHumanoidMobRenderer<T, MinotaurModel<T>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/minotaur.png");

    public MinotaurRenderer(EntityRendererProvider.Context context) {
        super(context, new MinotaurModel<>(context.bakeLayer(MinotaurModel.MINOTAUR_MODEL_RESOURCE)), 0.5F);
    }

    @Override
    protected void scale(final HBRenderState<T> state, final PoseStack poseStack) {
        final T entity = state.entity;
        if (entity.isCharging()) {
            poseStack.mulPose(Axis.XP.rotationDegrees(9.0F));
        }
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<T> state) {
        return TEXTURE;
    }
}
