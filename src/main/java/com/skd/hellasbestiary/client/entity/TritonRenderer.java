package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.TritonModel;
import com.skd.hellasbestiary.entity.Triton;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class TritonRenderer<T extends Triton> extends HBHumanoidMobRenderer<T, TritonModel<T>> {

    private static final Identifier TEXTURE_DEFAULT = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/triton/default.png");
    private static final Identifier TEXTURE_SLIM = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/triton/slim.png");
    private static final Identifier TEXTURE_ARIEL = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/triton/ariel.png");

    public TritonRenderer(EntityRendererProvider.Context context) {
        super(context, new TritonModel<>(context.bakeLayer(TritonModel.TRITON_MODEL_RESOURCE)), 0.4F);
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<T> state) {
        final T entity = state.entity;
        if (!entity.isSlim()) {
            return TEXTURE_DEFAULT;
        }
        if (entity.hasCustomName() && "Ariel".equals(entity.getName().getString())) {
            return TEXTURE_ARIEL;
        }
        return TEXTURE_SLIM;
    }
}
