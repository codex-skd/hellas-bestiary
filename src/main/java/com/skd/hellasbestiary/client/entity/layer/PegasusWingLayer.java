package com.skd.hellasbestiary.client.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.PegasusModel;
import com.skd.hellasbestiary.client.entity.state.HBHorseRenderState;
import com.skd.hellasbestiary.entity.Pegasus;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.equine.Variant;

import java.util.EnumMap;

public class PegasusWingLayer<T extends Pegasus> extends RenderLayer<HBHorseRenderState<T>, PegasusModel<T>> {
    private static final EnumMap<Variant, Identifier> WING_TEXTURES = new EnumMap<>(Variant.class);
    static {
        WING_TEXTURES.put(Variant.WHITE, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/pegasus/white.png"));
        WING_TEXTURES.put(Variant.CREAMY, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/pegasus/creamy.png"));
        WING_TEXTURES.put(Variant.CHESTNUT, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/pegasus/chestnut.png"));
        WING_TEXTURES.put(Variant.BROWN, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/pegasus/brown.png"));
        WING_TEXTURES.put(Variant.BLACK, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/pegasus/black.png"));
        WING_TEXTURES.put(Variant.GRAY, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/pegasus/gray.png"));
        WING_TEXTURES.put(Variant.DARK_BROWN, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/pegasus/darkbrown.png"));
    }


    private final PegasusModel<T> layerModel;

    public PegasusWingLayer(final RenderLayerParent<HBHorseRenderState<T>, PegasusModel<T>> parent, final EntityModelSet modelSet) {
        super(parent);
        this.layerModel = PegasusModel.createWings(modelSet.bakeLayer(PegasusModel.PEGASUS_MODEL_RESOURCE));
    }

    @Override
    public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int packedLight,
                       final HBHorseRenderState<T> state, final float yRot, final float xRot) {
        final Identifier texture = WING_TEXTURES.getOrDefault(state.entity.getVariant(), WING_TEXTURES.get(Variant.WHITE));
        coloredCutoutModelCopyLayerRender(this.layerModel, texture, poseStack, collector, packedLight, state, -1, 1);
    }
}
