package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.NemeanLionModel;
import com.skd.hellasbestiary.entity.boss.NemeanLion;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class NemeanLionRenderer<T extends NemeanLion> extends HBMobRenderer<T, NemeanLionModel<T>> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/nemean_lion.png");
    public static final float SCALE = 2.2F;

    public NemeanLionRenderer(final EntityRendererProvider.Context context) {
        super(context, new NemeanLionModel<>(context.bakeLayer(NemeanLionModel.NEMEAN_LION_MODEL_RESOURCE)), 1.0F);
    }

    @Override
    protected void scale(final HBRenderState<T> state, final PoseStack poseStack) {
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<T> state) {
        return TEXTURE;
    }
}
