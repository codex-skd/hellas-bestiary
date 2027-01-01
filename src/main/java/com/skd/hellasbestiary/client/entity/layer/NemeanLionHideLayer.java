package com.skd.hellasbestiary.client.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.client.armor.NemeanArmorModel;
import com.skd.hellasbestiary.item.NemeanLionHideItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;

/**
 * Draws the hide of the Nemean Lion over the body and the arms of its wearer. The head is drawn as any other helmet.
 */
public class NemeanLionHideLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {

    private final NemeanArmorModel layerModel;

    public NemeanLionHideLayer(final RenderLayerParent<S, M> parent, final EntityModelSet modelSet) {
        super(parent);
        this.layerModel = new NemeanArmorModel(modelSet.bakeLayer(NemeanArmorModel.NEMEAN_ARMOR_MODEL_RESOURCE), false);
    }

    @Override
    public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int packedLight,
                       final S state, final float yRot, final float xRot) {
        if (!state.headEquipment.is(HBRegistry.ItemReg.NEMEAN_LION_HIDE.get())) {
            return;
        }
        collector.order(1).submitModel(this.layerModel, state, poseStack, RenderTypes.armorCutoutNoCull(NemeanLionHideItem.getArmorTexture()),
                packedLight, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        if (state.headEquipment.hasFoil()) {
            collector.order(2).submitModel(this.layerModel, state, poseStack, RenderTypes.armorEntityGlint(),
                    packedLight, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        }
    }
}
