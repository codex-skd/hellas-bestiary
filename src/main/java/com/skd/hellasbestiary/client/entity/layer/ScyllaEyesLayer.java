package com.skd.hellasbestiary.client.entity.layer;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.ScyllaModel;
import com.skd.hellasbestiary.entity.boss.Scylla;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.Identifier;

public class ScyllaEyesLayer extends EyesLayer<HBRenderState<Scylla>, ScyllaModel> {

    private static final RenderType RENDER_TYPE = RenderTypes.eyes(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/scylla/scylla_eyes.png"));

    public ScyllaEyesLayer(RenderLayerParent<HBRenderState<Scylla>, ScyllaModel> parent) {
        super(parent);
    }

    @Override
    public RenderType renderType() {
        return RENDER_TYPE;
    }
}
