package com.skd.hellasbestiary.client.entity.layer;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.OrthusModel;
import com.skd.hellasbestiary.entity.Orthus;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.Identifier;

public class OrthusEyesLayer<T extends Orthus> extends EyesLayer<HBRenderState<T>, OrthusModel<T>> {
    private static final RenderType ORTHUS_EYES = RenderTypes.eyes(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/orthus/orthus_eyes.png"));

    public OrthusEyesLayer(RenderLayerParent<HBRenderState<T>, OrthusModel<T>> parent) {
        super(parent);
    }

    @Override
    public RenderType renderType() {
        return ORTHUS_EYES;
    }
}
