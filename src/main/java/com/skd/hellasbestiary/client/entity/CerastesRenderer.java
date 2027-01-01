package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.CerastesModel;
import com.skd.hellasbestiary.entity.Cerastes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class CerastesRenderer<T extends Cerastes> extends HBMobRenderer<T, CerastesModel<T>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/cerastes.png");

    public CerastesRenderer(EntityRendererProvider.Context context) {
        super(context, new CerastesModel<>(context.bakeLayer(CerastesModel.CERASTES_LAYER_LOCATION)), 0.0F);
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<T> state) {
        return TEXTURE;
    }
}
