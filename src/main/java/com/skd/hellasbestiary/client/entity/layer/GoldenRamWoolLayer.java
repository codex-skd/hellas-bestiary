package com.skd.hellasbestiary.client.entity.layer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.GoldenRamModel;
import com.skd.hellasbestiary.entity.GoldenRam;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class GoldenRamWoolLayer<T extends GoldenRam> extends RenderLayer<HBRenderState<T>, GoldenRamModel<T>> {
    private static final Identifier WOOL_TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/golden_ram/golden_ram_wool.png");
    private final GoldenRamModel<T> model;

    public GoldenRamWoolLayer(RenderLayerParent<HBRenderState<T>, GoldenRamModel<T>> parent, EntityModelSet modelSet) {
        super(parent);
        this.model = new GoldenRamModel<>(modelSet.bakeLayer(GoldenRamModel.WOOL_MODEL_RESOURCE));
    }

    @Override
    public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int packedLight,
                       final HBRenderState<T> state, final float yRot, final float xRot) {
        final T entity = state.entity;
        if (entity.isSheared() || entity.isInvisible()) {
            return;
        }
        collector.order(1).submitModel(this.model, state, poseStack, RenderTypes.entityCutout(WOOL_TEXTURE), packedLight,
                LivingEntityRenderer.getOverlayCoords(state, 0.0F), -1, null, state.outlineColor, null);
    }
}
