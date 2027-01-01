package com.skd.hellasbestiary.client.entity.layer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.GeryonModel;
import com.skd.hellasbestiary.entity.boss.Geryon;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class GeryonClothingLayer<T extends Geryon, M extends EntityModel<HBRenderState<T>>> extends RenderLayer<HBRenderState<T>, M> {

    private static final Identifier GERYON_CLOTHES_TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/geryon/geryon_overlay.png");

    private final GeryonModel<T> layerModel;

    public GeryonClothingLayer(RenderLayerParent<HBRenderState<T>, M> parent, final EntityModelSet entityModelSet) {
        super(parent);
        layerModel = new GeryonModel<>(entityModelSet.bakeLayer(GeryonModel.GERYON_ARMOR_MODEL_RESOURCE));
    }

    @Override
    public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int packedLight,
                       final HBRenderState<T> state, final float yRot, final float xRot) {
        coloredCutoutModelCopyLayerRender(this.layerModel, GERYON_CLOTHES_TEXTURE, poseStack, collector, packedLight, state, -1, 1);
    }
}
