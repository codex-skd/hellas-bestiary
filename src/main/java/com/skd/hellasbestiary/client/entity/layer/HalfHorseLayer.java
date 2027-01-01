package com.skd.hellasbestiary.client.entity.layer;

import net.minecraft.client.renderer.SubmitNodeCollector;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.Variant;

import java.util.EnumMap;

public class HalfHorseLayer<T extends LivingEntity & HasHorseVariant, M extends EntityModel<HBRenderState<T>>> extends RenderLayer<HBRenderState<T>, M> {

    public static final EnumMap<Variant, Identifier> BODY_TEXTURES = new EnumMap<>(Variant.class);

    static {
        BODY_TEXTURES.put(Variant.BLACK, Identifier.withDefaultNamespace("textures/entity/horse/horse_black.png"));
        BODY_TEXTURES.put(Variant.BROWN, Identifier.withDefaultNamespace("textures/entity/horse/horse_brown.png"));
        BODY_TEXTURES.put(Variant.CHESTNUT, Identifier.withDefaultNamespace("textures/entity/horse/horse_chestnut.png"));
        BODY_TEXTURES.put(Variant.CREAMY, Identifier.withDefaultNamespace("textures/entity/horse/horse_creamy.png"));
        BODY_TEXTURES.put(Variant.DARK_BROWN, Identifier.withDefaultNamespace("textures/entity/horse/horse_darkbrown.png"));
        BODY_TEXTURES.put(Variant.GRAY, Identifier.withDefaultNamespace("textures/entity/horse/horse_gray.png"));
        BODY_TEXTURES.put(Variant.WHITE, Identifier.withDefaultNamespace("textures/entity/horse/horse_white.png"));
    }

    private final HalfHorseModel<T> layerModel;

    public HalfHorseLayer(RenderLayerParent<HBRenderState<T>, M> parent, EntityModelSet entityModelSet) {
        super(parent);
        this.layerModel = new HalfHorseModel<>(entityModelSet.bakeLayer(HalfHorseModel.HALF_HORSE_MODEL_RESOURCE));
    }

    @Override
    public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int packedLight,
                       final HBRenderState<T> state, final float yRot, final float xRot) {
        final T entity = state.entity;
        // set up rotations
        // render model
        collector.order(1).submitModel(layerModel, state, poseStack, layerModel.renderType(getTexture(entity)), packedLight,
                LivingEntityRenderer.getOverlayCoords(state, 0.0F), -1, null, state.outlineColor, null);
    }

    protected Identifier getTexture(final T entity) {
        return BODY_TEXTURES.get(entity.getVariant());
    }
}
