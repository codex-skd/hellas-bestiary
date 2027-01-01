package com.skd.hellasbestiary.client.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.blockentity.model.GiganteHeadModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;

public class GiganteHeadBlockEntityRenderer extends MobHeadBlockEntityRenderer {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/gigante.png");
    private static final float SCALE = 1.9F;

    public GiganteHeadBlockEntityRenderer(final BlockEntityRendererProvider.Context context) {
        super(context, new GiganteHeadModel(context.bakeLayer(GiganteHeadModel.GIGANTE_HEAD_MODEL_RESOURCE)));
    }

    @Override
    public Identifier getTexture() {
        return TEXTURE;
    }

    @Override
    public float getScale() {
        return SCALE;
    }

    @Override
    public void applyRotations(PoseStack poseStack, final boolean isOnWall) {
        // shift model down
        poseStack.translate(0.6D, 1.0D, 0.6D);
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

}
