package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.layer.OrthusEyesLayer;
import com.skd.hellasbestiary.client.entity.model.OrthusModel;
import com.skd.hellasbestiary.entity.Orthus;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class OrthusRenderer<T extends Orthus> extends HBMobRenderer<T, OrthusModel<T>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/orthus/orthus.png");

    public OrthusRenderer(EntityRendererProvider.Context context) {
        super(context, new OrthusModel<>(context.bakeLayer(OrthusModel.ORTHUS_MODEL_RESOURCE)), 0.5F);
        this.addLayer(new OrthusEyesLayer<>(this));
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<T> state) {
        return TEXTURE;
    }
}
