package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.CirceModel;
import com.skd.hellasbestiary.entity.monster.Circe;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class CirceRenderer<T extends Circe> extends HBHumanoidMobRenderer<T, CirceModel<T>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/circe.png");

    public CirceRenderer(EntityRendererProvider.Context context) {
        super(context, new CirceModel<>(context.bakeLayer(CirceModel.CIRCE_MODEL_RESOURCE)), 0.5F);
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<T> state) {
        return TEXTURE;
    }
}
