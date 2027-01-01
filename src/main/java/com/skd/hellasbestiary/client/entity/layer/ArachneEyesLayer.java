package com.skd.hellasbestiary.client.entity.layer;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.boss.Arachne;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.Identifier;

public class ArachneEyesLayer<T extends Arachne, M extends EntityModel<HBRenderState<T>>> extends EyesLayer<HBRenderState<T>, M> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/arachne/arachne_eyes.png");
    private static final RenderType EYES = RenderTypes.eyes(TEXTURE);

    public ArachneEyesLayer(RenderLayerParent<HBRenderState<T>, M> parent) {
        super(parent);
    }

    @Override
    public RenderType renderType() {
        return EYES;
    }
}
