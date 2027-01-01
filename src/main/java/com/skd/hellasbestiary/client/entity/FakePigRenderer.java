package com.skd.hellasbestiary.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.animal.pig.BabyPigModel;
import net.minecraft.client.model.animal.pig.PigModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

/**
 * Draws any living entity as a pig, from the render state of that entity.
 */
public class FakePigRenderer extends LivingEntityRenderer<LivingEntity, LivingEntityRenderState, PigModel> {

    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/pig/pig_temperate.png");

    private static final Identifier TEXTURE_BABY = Identifier.withDefaultNamespace("textures/entity/pig/pig_temperate_baby.png");

    private final PigModel adultModel;
    private final PigModel babyModel;

    public FakePigRenderer(final EntityRendererProvider.Context context) {
        super(context, new PigModel(context.bakeLayer(ModelLayers.PIG)), 0.7F);
        this.adultModel = this.model;
        this.babyModel = new BabyPigModel(context.bakeLayer(ModelLayers.PIG_BABY));
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public void submit(final LivingEntityRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera) {
        this.model = state.isBaby ? this.babyModel : this.adultModel;
        super.submit(state, poseStack, collector, camera);
    }

    @Override
    protected void submitNameDisplay(final LivingEntityRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera) {
        // the name would reveal who is under the curse
    }

    @Override
    public Identifier getTextureLocation(final LivingEntityRenderState state) {
        return state.isBaby ? TEXTURE_BABY : TEXTURE;
    }
}
