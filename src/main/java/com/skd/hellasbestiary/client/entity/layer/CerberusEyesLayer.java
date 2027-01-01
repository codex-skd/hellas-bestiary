package com.skd.hellasbestiary.client.entity.layer;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.CerberusModel;
import com.skd.hellasbestiary.entity.boss.Cerberus;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.Identifier;

public class CerberusEyesLayer<T extends Cerberus> extends EyesLayer<HBRenderState<T>, CerberusModel<T>> {

    private static final RenderType RENDER_TYPE = RenderTypes.eyes(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/cerberus/cerberus_eyes.png"));

    public CerberusEyesLayer(RenderLayerParent<HBRenderState<T>, CerberusModel<T>> parent) {
        super(parent);
    }

    @Override
    public RenderType renderType() {
        return RENDER_TYPE;
    }
}
