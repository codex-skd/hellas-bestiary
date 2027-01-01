package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.layer.MakhaiHeldItemLayer;
import com.skd.hellasbestiary.client.entity.model.MakhaiModel;
import com.skd.hellasbestiary.entity.Makhai;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class MakhaiRenderer<T extends Makhai> extends HumanoidMobRenderer<T, MakhaiModel<T>> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/makhai.png");

    public MakhaiRenderer(EntityRendererProvider.Context context) {
        super(context, new MakhaiModel<>(context.bakeLayer(MakhaiModel.MAKHAI_MODEL_RESOURCE)), 0.5F);
        this.addLayer(new MakhaiHeldItemLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(final T entity) {
        return TEXTURE;
    }
}
