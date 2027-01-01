package com.skd.hellasbestiary.client.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.client.model.animal.cow.CowModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class MadCowEyesLayer extends EyesLayer<LivingEntityRenderState, CowModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/mad_cow_eyes.png");
    private static final RenderType EYES = RenderTypes.entityCutout(TEXTURE);

    public MadCowEyesLayer(final RenderLayerParent<LivingEntityRenderState, CowModel> parent) {
        super(parent);
    }

    @Override
    public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int packedLight,
                       final LivingEntityRenderState state, final float yRot, final float xRot) {
        // the calf has its own model, which this texture does not fit
        if (!state.isBaby) {
            super.submit(poseStack, collector, packedLight, state, yRot, xRot);
        }
    }

    @Override
    public RenderType renderType() {
        return EYES;
    }
}
