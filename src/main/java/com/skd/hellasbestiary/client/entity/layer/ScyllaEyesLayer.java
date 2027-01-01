package com.skd.hellasbestiary.client.entity.layer;

import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.ScyllaModel;
import com.skd.hellasbestiary.entity.boss.Scylla;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class ScyllaEyesLayer extends EyesLayer<Scylla, ScyllaModel> {

    private static final RenderType RENDER_TYPE = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/scylla/scylla_eyes.png"));

    public ScyllaEyesLayer(RenderLayerParent<Scylla, ScyllaModel> parent) {
        super(parent);
    }

    @Override
    public RenderType renderType() {
        return RENDER_TYPE;
    }
}
