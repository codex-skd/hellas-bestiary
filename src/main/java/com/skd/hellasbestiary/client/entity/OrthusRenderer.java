package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.layer.OrthusEyesLayer;
import com.skd.hellasbestiary.client.entity.model.OrthusModel;
import com.skd.hellasbestiary.entity.Orthus;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class OrthusRenderer<T extends Orthus> extends MobRenderer<T, OrthusModel<T>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/orthus/orthus.png");

    public OrthusRenderer(EntityRendererProvider.Context context) {
        super(context, new OrthusModel<>(context.bakeLayer(OrthusModel.ORTHUS_MODEL_RESOURCE)), 0.5F);
        this.addLayer(new OrthusEyesLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return TEXTURE;
    }
}
