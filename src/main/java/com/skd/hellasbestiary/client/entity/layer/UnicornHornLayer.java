package com.skd.hellasbestiary.client.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.UnicornModel;
import com.skd.hellasbestiary.client.entity.state.HBHorseRenderState;
import com.skd.hellasbestiary.entity.Unicorn;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class UnicornHornLayer<T extends Unicorn> extends RenderLayer<HBHorseRenderState<T>, UnicornModel<T>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/unicorn/horn.png");

    private final UnicornModel<T> layerModel;

    public UnicornHornLayer(final RenderLayerParent<HBHorseRenderState<T>, UnicornModel<T>> parent, final EntityModelSet modelSet) {
        super(parent);
        this.layerModel = UnicornModel.createHorn(modelSet.bakeLayer(UnicornModel.UNICORN_MODEL_RESOURCE));
    }

    @Override
    public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int packedLight,
                       final HBHorseRenderState<T> state, final float yRot, final float xRot) {
        if (!state.isBaby) {
            coloredCutoutModelCopyLayerRender(this.layerModel, TEXTURE, poseStack, collector, packedLight, state, -1, 1);
        }
    }
}
