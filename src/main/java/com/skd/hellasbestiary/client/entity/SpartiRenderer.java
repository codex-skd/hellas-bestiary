package com.skd.hellasbestiary.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.layer.SpartiClothingLayer;
import com.skd.hellasbestiary.client.entity.state.SpartiRenderState;
import com.skd.hellasbestiary.entity.Sparti;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Items;

public class SpartiRenderer<T extends Sparti> extends HumanoidMobRenderer<T, SpartiRenderState<T>, SkeletonModel<SpartiRenderState<T>>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/sparti/sparti.png");

    public SpartiRenderer(final EntityRendererProvider.Context context) {
        super(context, new SkeletonModel<>(context.bakeLayer(ModelLayers.SKELETON)), 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this, ArmorModelSet.bake(ModelLayers.SKELETON_ARMOR, context.getModelSet(),
                part -> new SkeletonModel<SpartiRenderState<T>>(part)), context.getEquipmentRenderer()));
        this.addLayer(new SpartiClothingLayer<>(this, context.getModelSet()));
    }

    @Override
    public SpartiRenderState<T> createRenderState() {
        return new SpartiRenderState<>();
    }

    @Override
    public void extractRenderState(final T entity, final SpartiRenderState<T> state, final float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.entity = entity;
        state.isAggressive = entity.isAggressive();
        state.isHoldingBow = entity.getMainHandItem().is(Items.BOW);
        state.isShaking = entity.isSpawning();
    }

    @Override
    protected HumanoidModel.ArmPose getArmPose(final T entity, final HumanoidArm arm) {
        return entity.getMainArm() == arm && entity.isAggressive() && entity.getMainHandItem().is(Items.BOW)
                ? HumanoidModel.ArmPose.BOW_AND_ARROW
                : super.getArmPose(entity, arm);
    }

    @Override
    protected void scale(final SpartiRenderState<T> state, final PoseStack poseStack) {
        if (state.entity.isSpawning()) {
            final float height = 1.99F;
            final float translateY = height * state.entity.getSpawnPercent() - height;
            poseStack.translate(0.0F, -translateY, 0.0F);
        }
    }

    @Override
    public Identifier getTextureLocation(final SpartiRenderState<T> state) {
        return TEXTURE;
    }

    @Override
    protected boolean isShaking(final SpartiRenderState<T> state) {
        return state.isShaking;
    }
}
