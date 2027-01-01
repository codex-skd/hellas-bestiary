package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.HydraBodyModel;
import com.skd.hellasbestiary.entity.boss.Hydra;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class HydraRenderer<T extends Hydra> extends HBMobRenderer<T, HydraBodyModel<T>> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/hydra/hydra_body.png");
    private static final float SCALE = 1.35F;

    public HydraRenderer(final EntityRendererProvider.Context context) {
        super(context, new HydraBodyModel<>(context.bakeLayer(HydraBodyModel.HYDRA_BODY_MODEL_RESOURCE)), 0.5F);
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
