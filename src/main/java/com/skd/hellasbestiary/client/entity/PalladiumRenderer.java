package com.skd.hellasbestiary.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.layer.HBLayerUtil;
import com.skd.hellasbestiary.client.entity.layer.PalladiumTorchLayer;
import com.skd.hellasbestiary.client.entity.model.PalladiumModel;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.entity.Palladium;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;

public class PalladiumRenderer<T extends Palladium> extends LivingEntityRenderer<T, HBRenderState<T>, PalladiumModel<T>> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/palladium.png");

    public PalladiumRenderer(final EntityRendererProvider.Context context) {
        super(context, new PalladiumModel<>(context.bakeLayer(PalladiumModel.PALLADIUM_MODEL_RESOURCE)), 0.0F);
        this.addLayer(new PalladiumTorchLayer<>(this));
    }

    @Override
    public HBRenderState<T> createRenderState() {
        return new HBRenderState<>();
    }

    @Override
    public void extractRenderState(final T entity, final HBRenderState<T> state, final float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        HumanoidMobRenderer.extractHumanoidRenderState(entity, state, partialTick, this.itemModelResolver);
        state.entity = entity;
    }

    @Override
    public void submit(final HBRenderState<T> state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(-0.5D, 0.0D, -0.5D);
        HBLayerUtil.submitBlock(Blocks.OAK_SLAB.defaultBlockState(), poseStack, collector, state.lightCoords, state);
        poseStack.translate(0.5D, 0.5D, 0.5D);
        super.submit(state, poseStack, collector, camera);
        poseStack.popPose();
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<T> state) {
        return TEXTURE;
    }

    @Override
    protected boolean shouldShowName(final T entity, final double distanceToCameraSq) {
        return entity.shouldShowName() && entity.hasCustomName() && super.shouldShowName(entity, distanceToCameraSq);
    }
}
