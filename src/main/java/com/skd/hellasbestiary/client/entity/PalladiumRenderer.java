package com.skd.hellasbestiary.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.layer.PalladiumTorchLayer;
import com.skd.hellasbestiary.client.entity.model.PalladiumModel;
import com.skd.hellasbestiary.entity.Palladium;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.client.model.data.ModelData;

public class PalladiumRenderer<T extends Palladium> extends LivingEntityRenderer<T, PalladiumModel<T>> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/palladium.png");

    public PalladiumRenderer(final EntityRendererProvider.Context context) {
        super(context, new PalladiumModel<>(context.bakeLayer(PalladiumModel.PALLADIUM_MODEL_RESOURCE)), 0.0F);
        this.addLayer(new PalladiumTorchLayer<>(this));
    }

    @Override
    public void render(final T entity, final float entityYaw, final float partialTicks, final PoseStack poseStack,
                       final MultiBufferSource multiBufferSource, final int packedLightIn) {
        poseStack.translate(-0.5D, 0.0D, -0.5D);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(Blocks.OAK_SLAB.defaultBlockState(),
                poseStack, multiBufferSource, packedLightIn, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
        poseStack.translate(0.5D, 0.5D, 0.5D);
        super.render(entity, entityYaw, partialTicks, poseStack, multiBufferSource, packedLightIn);
    }

    @Override
    public ResourceLocation getTextureLocation(final T entity) {
        return TEXTURE;
    }

    @Override
    protected boolean shouldShowName(final T entity) {
        return entity.shouldShowName() && entity.hasCustomName() && super.shouldShowName(entity);
    }
}
