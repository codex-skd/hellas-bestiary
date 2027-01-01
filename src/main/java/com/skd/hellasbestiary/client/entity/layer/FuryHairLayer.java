package com.skd.hellasbestiary.client.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.FuryModel;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.entity.monster.Fury;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class FuryHairLayer<T extends Fury> extends RenderLayer<HBRenderState<T>, FuryModel<T>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/fury/fury.png");

    private final FuryModel<T> layerModel;

    public FuryHairLayer(final RenderLayerParent<HBRenderState<T>, FuryModel<T>> parent, final EntityModelSet modelSet) {
        super(parent);
        this.layerModel = FuryModel.createHair(modelSet.bakeLayer(FuryModel.FURY_MODEL_RESOURCE));
    }

    @Override
    public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int packedLight,
                       final HBRenderState<T> state, final float yRot, final float xRot) {
        final float aggroPercent = state.entity.getAggroPercent(state.partialTick);
        if (aggroPercent > 0.05F) {
            final float scale = 0.25F + (aggroPercent * 0.75F);
            poseStack.pushPose();
            poseStack.scale(scale, scale, scale);
            coloredCutoutModelCopyLayerRender(this.layerModel, TEXTURE, poseStack, collector, packedLight, state, -1, 1);
            poseStack.popPose();
        }
    }
}
