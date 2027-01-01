package com.skd.hellasbestiary.client.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.blockentity.model.OrthusHeadModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;

public class OrthusHeadBlockEntityRenderer extends MobHeadBlockEntityRenderer {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/orthus/orthus.png");
    private static final float SCALE = 1.0F;

    public OrthusHeadBlockEntityRenderer(final BlockEntityRendererProvider.Context context) {
        super(context, new OrthusHeadModel(context.bakeLayer(OrthusHeadModel.ORTHUS_HEAD_MODEL_RESOURCE)));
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
        if (isOnWall) {
            poseStack.translate(0.0F, 8.0F / 16.0F, 6.0F / 16.0F);
        } else {
            poseStack.translate(0.0D, 13.0F / 16.0F, 0.0D / 16.0F);
        }
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

}
