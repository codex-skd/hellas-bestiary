package com.skd.hellasbestiary.client.entity.layer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.Automaton;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class AutomatonCrackinessLayer<T extends Automaton, M extends EntityModel<HBRenderState<T>>> extends RenderLayer<HBRenderState<T>, M> {

    private static final Identifier[] CRACKINESS = {
            Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/automaton/automaton_crackiness_high.png"),
            Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/automaton/automaton_crackiness_medium.png"),
            Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/automaton/automaton_crackiness_low.png")
    };

    public AutomatonCrackinessLayer(RenderLayerParent<HBRenderState<T>, M> parent) {
        super(parent);
    }

    @Override
    public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int packedLight,
                       final HBRenderState<T> state, final float yRot, final float xRot) {
        final T entity = state.entity;
        int crackiness = entity.getCrackiness();
        if (crackiness >= 0 && crackiness < CRACKINESS.length && !entity.isInvisible()) {
            Identifier texture = CRACKINESS[crackiness];
            collector.order(1).submitModel(getParentModel(), state, poseStack, RenderTypes.entityTranslucent(texture), packedLight,
                    LivingEntityRenderer.getOverlayCoords(state, 0.0F), 0x80FFFFFF, null, state.outlineColor, null);
        }
    }
}
