package com.skd.hellasbestiary.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.ElpisModel;
import com.skd.hellasbestiary.entity.Elpis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

public class ElpisRenderer<T extends Elpis> extends MobRenderer<T, ElpisModel<T>> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/elpis.png");

    public ElpisRenderer(EntityRendererProvider.Context context) {
        super(context, new ElpisModel<>(context.bakeLayer(ElpisModel.ELPIS_MODEL_RESOURCE)), 0.15F);
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override
    public void render(final T entity, final float renderOffsetX, final float partialTick, final PoseStack poseStack,
                       final MultiBufferSource multiBufferSource, final int packedLight) {
        this.model.setAlpha(entity.getAlpha(partialTick));
        super.render(entity, renderOffsetX, partialTick, poseStack, multiBufferSource, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(final T entity) {
        return TEXTURE;
    }
}
