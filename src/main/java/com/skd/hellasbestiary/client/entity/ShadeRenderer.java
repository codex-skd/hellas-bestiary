package com.skd.hellasbestiary.client.entity;

import net.minecraft.util.LightCoordsUtil;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.ShadeModel;
import com.skd.hellasbestiary.entity.monster.Shade;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class ShadeRenderer<T extends Shade> extends HBHumanoidMobRenderer<T, ShadeModel<T>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/shade.png");

    public ShadeRenderer(EntityRendererProvider.Context context) {
        super(context, new ShadeModel<>(context.bakeLayer(ShadeModel.SHADE_MODEL_RESOURCE)), 0.5F);
    }

    @Override
    protected void scale(final HBRenderState<T> state, final PoseStack poseStack) {
        final T entity = state.entity;
        final float partialTick = state.partialTick;
        float ticks = entity.getId() * 2 + entity.tickCount + partialTick;
        final float translateY = 0.15F * Mth.cos(ticks * 0.1F) + 0.25F;
        poseStack.translate(0.0D, translateY, 0.0D);
    }

    @Override
    public void extractRenderState(final T entity, final HBRenderState<T> state, final float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.lightCoords = LightCoordsUtil.FULL_BRIGHT;
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<T> state) {
        return TEXTURE;
    }
}
