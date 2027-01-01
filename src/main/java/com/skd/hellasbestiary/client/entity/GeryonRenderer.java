package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.layer.GeryonClothingLayer;
import com.skd.hellasbestiary.client.entity.model.GeryonModel;
import com.skd.hellasbestiary.entity.boss.Geryon;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class GeryonRenderer<T extends Geryon> extends HBHumanoidMobRenderer<T, GeryonModel<T>> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/geryon/geryon.png");
    private static final float SCALE = 2.0F;

    public GeryonRenderer(EntityRendererProvider.Context context) {
        super(context, new GeryonModel<>(context.bakeLayer(GeryonModel.GERYON_MODEL_RESOURCE)), 1.0F);
        this.addLayer(new GeryonClothingLayer<>(this, context.getModelSet()));
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<T> state) {
        return TEXTURE;
    }

    @Override
    protected void scale(final HBRenderState<T> state, final PoseStack poseStack) {
        final T entity = state.entity;
        final float partialTick = state.partialTick;
        if (entity.isSpawning()) {
            final float height = 4.96F;
            final float translateY = height * entity.getSpawnPercent(partialTick) - height;
            poseStack.translate(0.0D, -translateY, 0.0D);
        }
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    @Override
    protected boolean isShaking(final HBRenderState<T> state) {
        final T entity = state.entity;
        return entity.isSpawning();
    }
}
