package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.layer.ScyllaEyesLayer;
import com.skd.hellasbestiary.client.entity.model.ScyllaModel;
import com.skd.hellasbestiary.entity.boss.Scylla;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class ScyllaRenderer extends HBMobRenderer<Scylla, ScyllaModel> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/scylla/scylla.png");
    private static final float SCALE = 2.0F;

    public ScyllaRenderer(EntityRendererProvider.Context context) {
        super(context, new ScyllaModel(context.bakeLayer(ScyllaModel.SCYLLA_MODEL_RESOURCE)), 1.0F);
        this.addLayer(new ScyllaEyesLayer(this));
    }

    @Override
    protected void scale(final HBRenderState<Scylla> state, final PoseStack poseStack) {
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<Scylla> state) {
        return TEXTURE;
    }
}
