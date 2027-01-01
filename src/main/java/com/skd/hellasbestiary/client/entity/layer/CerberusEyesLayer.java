package com.skd.hellasbestiary.client.entity.layer;

import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.CerberusModel;
import com.skd.hellasbestiary.entity.boss.Cerberus;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class CerberusEyesLayer<T extends Cerberus> extends EyesLayer<T, CerberusModel<T>> {

    private static final RenderType RENDER_TYPE = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/cerberus/cerberus_eyes.png"));

    public CerberusEyesLayer(RenderLayerParent<T, CerberusModel<T>> parent) {
        super(parent);
    }

    @Override
    public RenderType renderType() {
        return RENDER_TYPE;
    }
}
