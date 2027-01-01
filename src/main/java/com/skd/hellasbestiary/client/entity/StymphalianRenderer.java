package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.StymphalianModel;
import com.skd.hellasbestiary.entity.monster.Stymphalian;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class StymphalianRenderer<T extends Stymphalian> extends HBMobRenderer<T, StymphalianModel<T>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/stymphalian.png");

    public StymphalianRenderer(EntityRendererProvider.Context context) {
        super(context, new StymphalianModel<>(context.bakeLayer(StymphalianModel.STYMPHALIAN_MODEL_RESOURCE)), 0.25F);
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<T> state) {
        return TEXTURE;
    }
}
