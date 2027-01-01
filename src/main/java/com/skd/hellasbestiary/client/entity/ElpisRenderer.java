package com.skd.hellasbestiary.client.entity;

import net.minecraft.util.ARGB;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.ElpisModel;
import com.skd.hellasbestiary.entity.Elpis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.Identifier;

public class ElpisRenderer<T extends Elpis> extends HBMobRenderer<T, ElpisModel<T>> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/elpis.png");

    public ElpisRenderer(EntityRendererProvider.Context context) {
        super(context, new ElpisModel<>(context.bakeLayer(ElpisModel.ELPIS_MODEL_RESOURCE)), 0.15F);
        this.addLayer(new ItemInHandLayer<>(this));
    }

    @Override
    protected int getModelTint(final HBRenderState<T> state) {
        return ARGB.white(state.entity.getAlpha(state.partialTick));
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<T> state) {
        return TEXTURE;
    }
}
