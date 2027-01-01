package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.layer.UnicornHornLayer;
import com.skd.hellasbestiary.client.entity.model.UnicornModel;
import com.skd.hellasbestiary.client.entity.state.HBHorseRenderState;
import com.skd.hellasbestiary.entity.Unicorn;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class UnicornRenderer<T extends Unicorn> extends HBHorseRenderer<T, UnicornModel<T>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/unicorn/unicorn.png");

    public UnicornRenderer(final EntityRendererProvider.Context context) {
        super(context, new UnicornModel<>(context.bakeLayer(UnicornModel.UNICORN_MODEL_RESOURCE)), 0.75F);
        this.addLayer(new UnicornHornLayer<>(this, context.getModelSet()));
    }

    @Override
    public Identifier getTextureLocation(final HBHorseRenderState<T> state) {
        return TEXTURE;
    }
}
