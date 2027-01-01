package com.skd.hellasbestiary.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.GorgonModel;
import com.skd.hellasbestiary.entity.monster.Gorgon;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

public class GorgonRenderer<T extends Gorgon> extends MobRenderer<T, GorgonModel<T>> {

    public static final ResourceLocation GORGON_TEXTURE = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/gorgon/gorgon.png");
    public static final ResourceLocation MEDUSA_TEXTURE = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/gorgon/medusa.png");
    protected static final float MEDUSA_SCALE = 1.12F;

    public GorgonRenderer(EntityRendererProvider.Context context) {
        super(context, new GorgonModel<>(context.bakeLayer(GorgonModel.GORGON_MODEL_RESOURCE)), 0.5F);
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override
    protected void scale(final T entity, PoseStack poseStack, float partialTick) {
        if (entity.isMedusa()) {
            poseStack.scale(MEDUSA_SCALE, MEDUSA_SCALE, MEDUSA_SCALE);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(final T entity) {
        return entity.isMedusa() ? MEDUSA_TEXTURE : GORGON_TEXTURE;
    }
}