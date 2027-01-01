package com.skd.hellasbestiary.client.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.state.SpartiRenderState;
import com.skd.hellasbestiary.entity.Sparti;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class SpartiClothingLayer<T extends Sparti> extends RenderLayer<SpartiRenderState<T>, SkeletonModel<SpartiRenderState<T>>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/sparti/sparti_overlay.png");

    private final SkeletonModel<SpartiRenderState<T>> layerModel;

    public SpartiClothingLayer(final RenderLayerParent<SpartiRenderState<T>, SkeletonModel<SpartiRenderState<T>>> parent, final EntityModelSet modelSet) {
        super(parent);
        this.layerModel = new SkeletonModel<>(modelSet.bakeLayer(ModelLayers.STRAY_OUTER_LAYER));
    }

    @Override
    public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int packedLight,
                       final SpartiRenderState<T> state, final float yRot, final float xRot) {
        coloredCutoutModelCopyLayerRender(this.layerModel, TEXTURE, poseStack, collector, packedLight, state, -1, 1);
    }
}
