package com.skd.hellasbestiary.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.layer.GeryonClothingLayer;
import com.skd.hellasbestiary.client.entity.model.GeryonModel;
import com.skd.hellasbestiary.entity.boss.Geryon;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class GeryonRenderer<T extends Geryon> extends HumanoidMobRenderer<T, GeryonModel<T>> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/geryon/geryon.png");
    private static final float SCALE = 2.0F;

    public GeryonRenderer(EntityRendererProvider.Context context) {
        super(context, new GeryonModel<>(context.bakeLayer(GeryonModel.GERYON_MODEL_RESOURCE)), 1.0F);
        this.addLayer(new GeryonClothingLayer<>(this, context.getModelSet()));
    }

    @Override
    public ResourceLocation getTextureLocation(final T entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(final T entity, PoseStack poseStack, float partialTick) {
        if (entity.isSpawning()) {
            final float height = 4.96F;
            final float translateY = height * entity.getSpawnPercent(partialTick) - height;
            poseStack.translate(0.0D, -translateY, 0.0D);
        }
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    @Override
    protected boolean isShaking(T entity) {
        return entity.isSpawning();
    }
}
