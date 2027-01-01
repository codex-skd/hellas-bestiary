package com.skd.hellasbestiary.client.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.hellasbestiary.client.entity.model.PegasusModel;
import com.skd.hellasbestiary.entity.Pegasus;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.Markings;

import java.util.EnumMap;

public class PegasusMarkingsLayer<T extends Pegasus> extends RenderLayer<T, PegasusModel<T>> {

    private static final EnumMap<Markings, ResourceLocation> MARKING_TEXTURES = new EnumMap<>(Markings.class);
    static {
        MARKING_TEXTURES.put(Markings.NONE, null);
        MARKING_TEXTURES.put(Markings.WHITE, ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_markings_white.png"));
        MARKING_TEXTURES.put(Markings.WHITE_FIELD, ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_markings_whitefield.png"));
        MARKING_TEXTURES.put(Markings.WHITE_DOTS, ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_markings_whitedots.png"));
        MARKING_TEXTURES.put(Markings.BLACK_DOTS, ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_markings_blackdots.png"));
    }

    private final PegasusModel<T> model;

    public PegasusMarkingsLayer(RenderLayerParent<T, PegasusModel<T>> parent, EntityModelSet modelSet) {
        super(parent);
        this.model = new PegasusModel<>(modelSet.bakeLayer(PegasusModel.PEGASUS_MARKINGS_MODEL_RESOURCE));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        ResourceLocation tex = MARKING_TEXTURES.get(entity.getMarkings());
        if (tex == null || entity.isInvisible()) return;
        this.getParentModel().copyPropertiesTo(this.model);
        this.model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
        this.model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucent(tex));
        this.model.renderToBuffer(poseStack, vc, packedLight, LivingEntityRenderer.getOverlayCoords(entity, 0.0F), 0xFFFFFFFF);
    }
}
