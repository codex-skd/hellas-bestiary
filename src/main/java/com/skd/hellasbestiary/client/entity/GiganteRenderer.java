package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.GiganteModel;
import com.skd.hellasbestiary.entity.Gigante;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class GiganteRenderer<T extends Gigante> extends HBHumanoidMobRenderer<T, GiganteModel<T>> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/gigante.png");
    private static final float SCALE = 1.9F;

    public GiganteRenderer(EntityRendererProvider.Context context) {
        super(context, new GiganteModel<>(context.bakeLayer(GiganteModel.GIGANTE_MODEL_RESOURCE)), 0.75F);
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
