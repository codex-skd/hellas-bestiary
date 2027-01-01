package com.skd.hellasbestiary.client.entity.layer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.client.entity.model.HalfHorseModel;
import com.skd.hellasbestiary.entity.util.HasHorseVariant;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.equine.Markings;

import java.util.EnumMap;

public class HalfHorseMarkingsLayer<T extends Mob & HasHorseVariant, M extends EntityModel<HBRenderState<T>>> extends RenderLayer<HBRenderState<T>, M> {

    public static final EnumMap<Markings, Identifier> MARKINGS_TEXTURES = new EnumMap<>(Markings.class);

    static {
        MARKINGS_TEXTURES.put(Markings.NONE, null);
        MARKINGS_TEXTURES.put(Markings.WHITE, Identifier.withDefaultNamespace("textures/entity/horse/horse_markings_white.png"));
        MARKINGS_TEXTURES.put(Markings.WHITE_FIELD, Identifier.withDefaultNamespace("textures/entity/horse/horse_markings_whitefield.png"));
        MARKINGS_TEXTURES.put(Markings.WHITE_DOTS, Identifier.withDefaultNamespace("textures/entity/horse/horse_markings_whitedots.png"));
        MARKINGS_TEXTURES.put(Markings.BLACK_DOTS, Identifier.withDefaultNamespace("textures/entity/horse/horse_markings_blackdots.png"));
    }

    private final HalfHorseModel<T> model;

    public HalfHorseMarkingsLayer(RenderLayerParent<HBRenderState<T>, M> parent, EntityModelSet modelSet) {
        super(parent);
        this.model = new HalfHorseModel<>(modelSet.bakeLayer(HalfHorseModel.HALF_HORSE_MODEL_RESOURCE));
    }

    @Override
    public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int packedLight,
                       final HBRenderState<T> state, final float yRot, final float xRot) {
        final T entity = state.entity;
        final Identifier texture = getTexture(entity);
        if (texture != null) {
            collector.order(1).submitModel(model, state, poseStack, RenderTypes.entityTranslucent(texture), packedLight,
                    LivingEntityRenderer.getOverlayCoords(state, 0.0F), -1, null, state.outlineColor, null);
        }
    }

    protected Identifier getTexture(final T entity) {
        return MARKINGS_TEXTURES.get(entity.getMarkings());
    }
}
