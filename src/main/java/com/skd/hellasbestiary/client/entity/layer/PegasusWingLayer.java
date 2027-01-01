package com.skd.hellasbestiary.client.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.PegasusModel;
import com.skd.hellasbestiary.entity.Pegasus;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.Variant;

import java.util.EnumMap;

public class PegasusWingLayer<T extends Pegasus> extends RenderLayer<T, PegasusModel<T>> {

    private static final EnumMap<Variant, ResourceLocation> WING_TEXTURES = new EnumMap<>(Variant.class);
    static {
        WING_TEXTURES.put(Variant.WHITE, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/pegasus/white.png"));
        WING_TEXTURES.put(Variant.CREAMY, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/pegasus/creamy.png"));
        WING_TEXTURES.put(Variant.CHESTNUT, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/pegasus/chestnut.png"));
        WING_TEXTURES.put(Variant.BROWN, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/pegasus/brown.png"));
        WING_TEXTURES.put(Variant.BLACK, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/pegasus/black.png"));
        WING_TEXTURES.put(Variant.GRAY, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/pegasus/gray.png"));
        WING_TEXTURES.put(Variant.DARK_BROWN, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/pegasus/darkbrown.png"));
    }

    public PegasusWingLayer(RenderLayerParent<T, PegasusModel<T>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.isInvisible()) return;
        ResourceLocation tex = WING_TEXTURES.getOrDefault(entity.getVariant(), WING_TEXTURES.get(Variant.WHITE));
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(tex));
        poseStack.pushPose();
        if (entity.isBaby()) {
            poseStack.scale(0.5F, 0.5F, 0.5F);
            poseStack.translate(0.0F, 20.0F / 16.0F, 0.0F);
        }
        this.getParentModel().renderWings(poseStack, vc, packedLight, LivingEntityRenderer.getOverlayCoords(entity, 0.0F));
        poseStack.popPose();
    }
}
