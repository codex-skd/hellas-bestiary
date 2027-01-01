package com.skd.hellasbestiary.client.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.CentaurModel;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.entity.util.HasHorseVariant;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.BowItem;

public class QuiverLayer<T extends Mob & HasHorseVariant, M extends CentaurModel<T>> extends RenderLayer<HBRenderState<T>, M> {
    protected static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/centaur/quiver.png");

    private final CentaurModel<T> layerModel;

    public QuiverLayer(final RenderLayerParent<HBRenderState<T>, M> parent, final EntityModelSet modelSet) {
        super(parent);
        this.layerModel = CentaurModel.createQuiver(modelSet.bakeLayer(CentaurModel.CENTAUR_MODEL_RESOURCE));
    }

    @Override
    public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int packedLight,
                       final HBRenderState<T> state, final float yRot, final float xRot) {
        // check if entity is holding a bow
        if (state.entity.getMainHandItem().getItem() instanceof BowItem || state.entity.getOffhandItem().getItem() instanceof BowItem) {
            coloredCutoutModelCopyLayerRender(this.layerModel, TEXTURE, poseStack, collector, packedLight, state, -1, 1);
        }
    }
}
