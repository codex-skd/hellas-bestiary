package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.layer.MakhaiHeldItemLayer;
import com.skd.hellasbestiary.client.entity.model.MakhaiModel;
import com.skd.hellasbestiary.entity.Makhai;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class MakhaiRenderer<T extends Makhai> extends HBHumanoidMobRenderer<T, MakhaiModel<T>> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/makhai.png");

    public MakhaiRenderer(EntityRendererProvider.Context context) {
        super(context, new MakhaiModel<>(context.bakeLayer(MakhaiModel.MAKHAI_MODEL_RESOURCE)), 0.5F);
        this.addLayer(new MakhaiHeldItemLayer<>(this));
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<T> state) {
        return TEXTURE;
    }
}
