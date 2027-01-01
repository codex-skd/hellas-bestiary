package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.monster.Minotaur;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class CretanMinotaurRenderer<T extends Minotaur> extends MinotaurRenderer<T> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/cretan_minotaur.png");
    public static final float SCALE = 1.75F;

    public CretanMinotaurRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void scale(final HBRenderState<T> state, final PoseStack poseStack) {
        super.scale(state, poseStack);
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<T> state) {
        return TEXTURE;
    }
}
