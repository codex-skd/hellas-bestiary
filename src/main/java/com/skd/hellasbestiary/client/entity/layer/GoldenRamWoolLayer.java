package com.skd.hellasbestiary.client.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.GoldenRamModel;
import com.skd.hellasbestiary.entity.GoldenRam;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

public class GoldenRamWoolLayer<T extends GoldenRam> extends RenderLayer<T, GoldenRamModel<T>> {
    private static final ResourceLocation WOOL_TEXTURE = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/golden_ram/golden_ram_wool.png");
    private final GoldenRamModel<T> model;

    public GoldenRamWoolLayer(RenderLayerParent<T, GoldenRamModel<T>> parent, EntityModelSet modelSet) {
        super(parent);
        this.model = new GoldenRamModel<>(modelSet.bakeLayer(GoldenRamModel.WOOL_MODEL_RESOURCE));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.isSheared() || entity.isInvisible()) {
            return;
        }
        this.getParentModel().copyPropertiesTo(this.model);
        this.model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
        this.model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        VertexConsumer vertexconsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(WOOL_TEXTURE));
        this.model.renderToBuffer(poseStack, vertexconsumer, packedLight, LivingEntityRenderer.getOverlayCoords(entity, 0.0F), 0xFFFFFFFF);
    }
}
