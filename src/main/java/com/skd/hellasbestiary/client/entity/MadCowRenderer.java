package com.skd.hellasbestiary.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.client.entity.layer.MadCowEyesLayer;
import net.minecraft.client.model.animal.cow.CowModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.cow.Cow;

public class MadCowRenderer<T extends Cow> extends MobRenderer<T, LivingEntityRenderState, CowModel> {
    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/cow/cow_temperate.png");
    private static final Identifier TEXTURE_BABY = Identifier.withDefaultNamespace("textures/entity/cow/cow_temperate_baby.png");

    private final CowModel adultModel;
    private final CowModel babyModel;

    public MadCowRenderer(final EntityRendererProvider.Context context) {
        super(context, new CowModel(context.bakeLayer(ModelLayers.COW)), 0.5F);
        this.adultModel = this.model;
        this.babyModel = new CowModel(context.bakeLayer(ModelLayers.COW_BABY));
        this.addLayer(new MadCowEyesLayer(this));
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
    public Identifier getTextureLocation(final LivingEntityRenderState state) {
        return state.isBaby ? TEXTURE_BABY : TEXTURE;
    }
}
