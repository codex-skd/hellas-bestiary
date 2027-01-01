package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.HydraHeadModel;
import com.skd.hellasbestiary.entity.boss.HydraHead;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class HydraHeadRenderer<T extends HydraHead> extends HBMobRenderer<T, HydraHeadModel<T>> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/hydra/hydra_head.png");
    private static final Identifier TEXTURE_CHARRED = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/hydra/hydra_head_charred.png");

    public HydraHeadRenderer(final EntityRendererProvider.Context context) {
        super(context, new HydraHeadModel<>(context.bakeLayer(HydraHeadModel.HYDRA_HEAD_MODEL_RESOURCE)), 0.0F);
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<T> state) {
        final T entity = state.entity;
        return !entity.isCharred() ? TEXTURE : TEXTURE_CHARRED;
    }
}
