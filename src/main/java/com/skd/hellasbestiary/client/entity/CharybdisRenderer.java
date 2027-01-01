package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.CharybdisModel;
import com.skd.hellasbestiary.entity.boss.Charybdis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class CharybdisRenderer extends HBMobRenderer<Charybdis, CharybdisModel> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/charybdis.png");
    private static final float SCALE = 4.0F;

    public CharybdisRenderer(EntityRendererProvider.Context context) {
        super(context, new CharybdisModel(context.bakeLayer(CharybdisModel.CHARYBDIS_MODEL_RESOURCE)), 1.0F);
    }

    @Override
    protected void scale(final HBRenderState<Charybdis> state, final PoseStack poseStack) {
        final Charybdis entity = state.entity;
        final float partialTick = state.partialTick;
        final float s = SCALE * entity.getSpawnPercent(partialTick);
        poseStack.scale(s, s, s);
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<Charybdis> state) {
        return TEXTURE;
    }
}
