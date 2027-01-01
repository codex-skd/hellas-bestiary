package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.layer.ArachneEyesLayer;
import com.skd.hellasbestiary.client.entity.model.ArachneModel;
import com.skd.hellasbestiary.entity.boss.Arachne;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ArachneRenderer<T extends Arachne> extends HumanoidMobRenderer<T, ArachneModel<T>> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/arachne/arachne.png");

    public ArachneRenderer(final EntityRendererProvider.Context context) {
        super(context, new ArachneModel<>(context.bakeLayer(ArachneModel.ARACHNE_MODEL_RESOURCE)), 0.8F);
        this.addLayer(new ArachneEyesLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(final T entity) {
        return TEXTURE;
    }
}
