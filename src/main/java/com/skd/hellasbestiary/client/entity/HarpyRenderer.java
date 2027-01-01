package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.HarpyModel;
import com.skd.hellasbestiary.entity.monster.Harpy;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class HarpyRenderer<T extends Harpy> extends HBHumanoidMobRenderer<T, HarpyModel<T>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/harpy.png");

    public HarpyRenderer(EntityRendererProvider.Context context) {
        super(context, new HarpyModel<>(context.bakeLayer(HarpyModel.HARPY_MODEL_RESOURCE)), 0.5F);
    }

    @Override
    protected void scale(final HBRenderState<T> state, final PoseStack poseStack) {
        final T entity = state.entity;
        final float partialTick = state.partialTick;
        final float flyingTime = entity.getFlyingTime(partialTick);
        poseStack.mulPose(Axis.XP.rotationDegrees(flyingTime * 10.0F));
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<T> state) {
        return TEXTURE;
    }
}
