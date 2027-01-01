package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.layer.AraFlintLayer;
import com.skd.hellasbestiary.client.entity.model.AraModel;
import com.skd.hellasbestiary.entity.monster.Ara;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class AraRenderer<T extends Ara> extends HBHumanoidMobRenderer<T, AraModel<T>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/ara.png");

    public AraRenderer(EntityRendererProvider.Context context) {
        super(context, new AraModel<>(context.bakeLayer(AraModel.ARA_MODEL_RESOURCE)), 0.5F);
        this.addLayer(new AraFlintLayer<>(this));
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<T> state) {
        return TEXTURE;
    }
}
