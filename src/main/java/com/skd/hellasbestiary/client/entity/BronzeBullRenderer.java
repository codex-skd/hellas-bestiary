package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.BronzeBullModel;
import com.skd.hellasbestiary.entity.boss.BronzeBull;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class BronzeBullRenderer<T extends BronzeBull> extends HBMobRenderer<T, BronzeBullModel<T>> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/bronze_bull.png");
    public static final float SCALE = 1.5F;

    public BronzeBullRenderer(EntityRendererProvider.Context context) {
        super(context, new BronzeBullModel<>(context.bakeLayer(BronzeBullModel.BULL_MODEL_RESOURCE)), 1.0F);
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
