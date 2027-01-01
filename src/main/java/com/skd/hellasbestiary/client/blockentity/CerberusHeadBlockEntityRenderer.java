package com.skd.hellasbestiary.client.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.client.blockentity.model.CerberusHeadModel;
import com.skd.hellasbestiary.client.entity.CerberusRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;

public class CerberusHeadBlockEntityRenderer extends MobHeadBlockEntityRenderer {

    public CerberusHeadBlockEntityRenderer(final BlockEntityRendererProvider.Context context) {
        super(context, new CerberusHeadModel(context.bakeLayer(CerberusHeadModel.CERBERUS_HEAD_MODEL_RESOURCE)));
    }

    @Override
    public Identifier getTexture() {
        return CerberusRenderer.TEXTURE;
    }

    @Override
    public float getScale() {
        return CerberusRenderer.SCALE;
    }

    @Override
    public void applyRotations(PoseStack poseStack, final boolean isOnWall) {
        // do nothing
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

}
