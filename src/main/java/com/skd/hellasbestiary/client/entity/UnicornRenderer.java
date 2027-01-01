package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.layer.UnicornHornLayer;
import com.skd.hellasbestiary.client.entity.model.UnicornModel;
import com.skd.hellasbestiary.entity.Unicorn;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class UnicornRenderer<T extends Unicorn> extends MobRenderer<T, UnicornModel<T>> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/unicorn/unicorn.png");

    public UnicornRenderer(EntityRendererProvider.Context context) {
        super(context, new UnicornModel<>(context.bakeLayer(UnicornModel.UNICORN_MODEL_RESOURCE)), 0.75F);
        this.addLayer(new UnicornHornLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(final T entity) {
        return TEXTURE;
    }
}
