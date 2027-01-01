package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.TritonModel;
import com.skd.hellasbestiary.entity.Triton;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class TritonRenderer<T extends Triton> extends HumanoidMobRenderer<T, TritonModel<T>> {

    private static final ResourceLocation TEXTURE_DEFAULT = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/triton/default.png");
    private static final ResourceLocation TEXTURE_SLIM = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/triton/slim.png");
    private static final ResourceLocation TEXTURE_ARIEL = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/triton/ariel.png");

    public TritonRenderer(EntityRendererProvider.Context context) {
        super(context, new TritonModel<>(context.bakeLayer(TritonModel.TRITON_MODEL_RESOURCE)), 0.4F);
    }

    @Override
    public ResourceLocation getTextureLocation(final T entity) {
        if (!entity.isSlim()) {
            return TEXTURE_DEFAULT;
        }
        if (entity.hasCustomName() && "Ariel".equals(entity.getName().getString())) {
            return TEXTURE_ARIEL;
        }
        return TEXTURE_SLIM;
    }
}
