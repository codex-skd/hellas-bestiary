package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.GorgonModel;
import com.skd.hellasbestiary.entity.monster.Gorgon;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.Identifier;

public class GorgonRenderer<T extends Gorgon> extends HBMobRenderer<T, GorgonModel<T>> {

    public static final Identifier GORGON_TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/gorgon/gorgon.png");
    public static final Identifier MEDUSA_TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/gorgon/medusa.png");
    protected static final float MEDUSA_SCALE = 1.12F;

    public GorgonRenderer(EntityRendererProvider.Context context) {
        super(context, new GorgonModel<>(context.bakeLayer(GorgonModel.GORGON_MODEL_RESOURCE)), 0.5F);
        this.addLayer(new ItemInHandLayer<>(this));
    }

    @Override
    protected void scale(final HBRenderState<T> state, final PoseStack poseStack) {
        final T entity = state.entity;
        if (entity.isMedusa()) {
            poseStack.scale(MEDUSA_SCALE, MEDUSA_SCALE, MEDUSA_SCALE);
        }
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<T> state) {
        final T entity = state.entity;
        return entity.isMedusa() ? MEDUSA_TEXTURE : GORGON_TEXTURE;
    }
}
