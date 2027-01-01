package com.skd.hellasbestiary.client.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.client.entity.model.PegasusModel;
import com.skd.hellasbestiary.client.entity.state.HBHorseRenderState;
import com.skd.hellasbestiary.entity.Pegasus;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.equine.Markings;

import java.util.EnumMap;

public class PegasusMarkingsLayer<T extends Pegasus> extends RenderLayer<HBHorseRenderState<T>, PegasusModel<T>> {
    private static final EnumMap<Markings, Identifier> MARKING_TEXTURES = new EnumMap<>(Markings.class);
    static {
        MARKING_TEXTURES.put(Markings.NONE, null);
        MARKING_TEXTURES.put(Markings.WHITE, Identifier.withDefaultNamespace("textures/entity/horse/horse_markings_white.png"));
        MARKING_TEXTURES.put(Markings.WHITE_FIELD, Identifier.withDefaultNamespace("textures/entity/horse/horse_markings_whitefield.png"));
        MARKING_TEXTURES.put(Markings.WHITE_DOTS, Identifier.withDefaultNamespace("textures/entity/horse/horse_markings_whitedots.png"));
        MARKING_TEXTURES.put(Markings.BLACK_DOTS, Identifier.withDefaultNamespace("textures/entity/horse/horse_markings_blackdots.png"));
    }


    public PegasusMarkingsLayer(final RenderLayerParent<HBHorseRenderState<T>, PegasusModel<T>> parent) {
        super(parent);
    }

    @Override
    public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int packedLight,
                       final HBHorseRenderState<T> state, final float yRot, final float xRot) {
        final Identifier texture = MARKING_TEXTURES.get(state.entity.getMarkings());
        if (texture != null && !state.isInvisible) {
            collector.order(1).submitModel(this.getParentModel(), state, poseStack, RenderTypes.entityTranslucent(texture), packedLight,
                    LivingEntityRenderer.getOverlayCoords(state, 0.0F), -1, null, state.outlineColor, null);
        }
    }
}
