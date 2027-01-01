package com.skd.hellasbestiary.client.entity.layer;

import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.boss.Arachne;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class ArachneEyesLayer<T extends Arachne, M extends EntityModel<T>> extends EyesLayer<T, M> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/arachne/arachne_eyes.png");
    private static final RenderType EYES = RenderType.eyes(TEXTURE);

    public ArachneEyesLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public RenderType renderType() {
        return EYES;
    }
}
