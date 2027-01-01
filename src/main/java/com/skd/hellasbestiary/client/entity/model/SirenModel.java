package com.skd.hellasbestiary.client.entity.model;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.monster.Siren;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.Identifier;

public class SirenModel<T extends Siren> extends TritonModel<T> {

    public static final ModelLayerLocation SIREN_MODEL_RESOURCE = new ModelLayerLocation(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "siren"), "siren");

    public SirenModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        return TritonModel.createBodyLayer();
    }

    @Override
    public void setupAnim(final HBRenderState<T> state) {
        final T entity = state.entity;
        super.setupAnim(state);
        if (entity.isCharming()) {
            this.head.xRot = -0.24F;
        }
    }
}
