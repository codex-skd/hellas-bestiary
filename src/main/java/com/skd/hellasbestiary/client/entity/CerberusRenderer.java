package com.skd.hellasbestiary.client.entity;

import net.minecraft.util.ARGB;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.layer.CerberusEyesLayer;
import com.skd.hellasbestiary.client.entity.model.CerberusModel;
import com.skd.hellasbestiary.entity.boss.Cerberus;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class CerberusRenderer<T extends Cerberus> extends HBMobRenderer<T, CerberusModel<T>> {

    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/cerberus/cerberus.png");
    public static final float SCALE = 1.9F;

    public CerberusRenderer(EntityRendererProvider.Context context) {
        super(context, new CerberusModel<>(context.bakeLayer(CerberusModel.CERBERUS_MODEL_RESOURCE)), 1.0F);
        this.addLayer(new CerberusEyesLayer<>(this));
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
            final float height = 2.4F;
            final float translateY = height * entity.getSpawnPercent(partialTick) - height;
            poseStack.translate(0.0F, -translateY, 0.0F);
        }
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    @Override
    protected int getModelTint(final HBRenderState<T> state) {
        final float tint = state.entity.isSpawning() ? state.entity.getSpawnPercent(state.partialTick) : 1.0F;
        return ARGB.colorFromFloat(1.0F, 1.0F, tint, tint);
    }

    @Override
    protected boolean isShaking(final HBRenderState<T> state) {
        final T entity = state.entity;
        return entity.isSpawning();
    }
}
