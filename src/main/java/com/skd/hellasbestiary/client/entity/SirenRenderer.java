package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.SirenModel;
import com.skd.hellasbestiary.entity.monster.Siren;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class SirenRenderer<T extends Siren> extends HBHumanoidMobRenderer<T, SirenModel<T>> {

    private static final Identifier TEXTURE_IDLE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/siren/siren.png");
    private static final Identifier TEXTURE_ATTACKING = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/siren/siren_attacking.png");

    public SirenRenderer(EntityRendererProvider.Context context) {
        super(context, new SirenModel<>(context.bakeLayer(SirenModel.SIREN_MODEL_RESOURCE)), 0.4F);
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<T> state) {
        final T entity = state.entity;
        return !entity.isCharming() ? TEXTURE_IDLE : TEXTURE_ATTACKING;
    }
}
