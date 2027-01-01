package com.skd.hellasbestiary.client.entity.layer;

import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.OrthusModel;
import com.skd.hellasbestiary.entity.Orthus;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class OrthusEyesLayer<T extends Orthus> extends EyesLayer<T, OrthusModel<T>> {
    private static final RenderType ORTHUS_EYES = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/orthus/orthus_eyes.png"));

    public OrthusEyesLayer(RenderLayerParent<T, OrthusModel<T>> parent) {
        super(parent);
    }

    @Override
    public RenderType renderType() {
        return ORTHUS_EYES;
    }
}
