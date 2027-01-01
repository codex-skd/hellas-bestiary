package com.skd.hellasbestiary.client.entity.layer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.SatyrModel;
import com.skd.hellasbestiary.entity.Satyr;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class SatyrGroverLayer<T extends Satyr, M extends EntityModel<HBRenderState<T>>> extends RenderLayer<HBRenderState<T>, M> {

    private static final Identifier GROVER_OVERLAY_TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/satyr/grover_overlay.png");

    private final SatyrModel<T> layerModel;

    public SatyrGroverLayer(RenderLayerParent<HBRenderState<T>, M> parent, EntityModelSet entityModelSet) {
        super(parent);
        this.layerModel = new SatyrModel<>(entityModelSet.bakeLayer(SatyrModel.SATYR_INNER_ARMOR_MODEL_RESOURCE));
    }

    @Override
    public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int packedLight,
                       final HBRenderState<T> state, final float yRot, final float xRot) {
        final T entity = state.entity;
        if (!entity.isInvisible() && entity.hasCustomName() && "Grover".equals(entity.getCustomName().getString())) {
            coloredCutoutModelCopyLayerRender(this.layerModel, GROVER_OVERLAY_TEXTURE, poseStack, collector, packedLight, state, -1, 1);
        }
    }
}
