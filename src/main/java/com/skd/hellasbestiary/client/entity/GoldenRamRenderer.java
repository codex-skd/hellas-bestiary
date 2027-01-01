package com.skd.hellasbestiary.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.client.entity.layer.GoldenRamHornLayer;
import com.skd.hellasbestiary.client.entity.layer.GoldenRamWoolLayer;
import com.skd.hellasbestiary.client.entity.model.GoldenRamModel;
import com.skd.hellasbestiary.entity.GoldenRam;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class GoldenRamRenderer<T extends GoldenRam> extends HBMobRenderer<T, GoldenRamModel<T>> {
    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/sheep/sheep.png");
    private static final float SCALE = 1.12F;

    public GoldenRamRenderer(final EntityRendererProvider.Context context) {
        super(context, new GoldenRamModel<>(context.bakeLayer(GoldenRamModel.RAM_MODEL_RESOURCE)), 0.7F);
        this.addLayer(new GoldenRamHornLayer<>(this));
        this.addLayer(new GoldenRamWoolLayer<>(this, context.getModelSet()));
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
