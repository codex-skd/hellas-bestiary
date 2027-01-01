package com.skd.hellasbestiary.client.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.skd.hellasbestiary.block.MobHeadBlock;
import com.skd.hellasbestiary.blockentity.MobHeadBlockEntity;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public abstract class MobHeadBlockEntityRenderer implements BlockEntityRenderer<MobHeadBlockEntity, MobHeadRenderState> {

    protected final BlockEntityRendererProvider.Context context;
    protected final Model<Unit> model;

    public MobHeadBlockEntityRenderer(final BlockEntityRendererProvider.Context context, final Model<Unit> model) {
        this.context = context;
        this.model = model;
    }

    @Override
    public MobHeadRenderState createRenderState() {
        return new MobHeadRenderState();
    }

    @Override
    public void extractRenderState(
        MobHeadBlockEntity blockEntity,
        MobHeadRenderState state,
        float partialTicks,
        Vec3 cameraPosition,
        ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.rotation = blockEntity.getBlockState().getValue(MobHeadBlock.FACING).toYRot();
        state.onWall = blockEntity.onWall();
    }

    @Override
    public void submit(MobHeadRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        // determine texture, rotations, and style
        final Identifier texture = getTexture();
        final float scale = getScale();
        // prepare to render model
        poseStack.pushPose();

        // apply wall rotations, if any
        poseStack.translate(0.5D, 1.0F, 0.5D);
        poseStack.rotateDegrees(Axis.XP, 180.0F);
        poseStack.rotateDegrees(Axis.YP, state.rotation);
        applyRotations(poseStack, state.onWall);
        poseStack.scale(scale, scale, scale);
        // render the model
        submitNodeCollector.submitModel(model, Unit.INSTANCE, poseStack, model.renderType(texture), state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        if (state.breakProgress != null) {
            submitNodeCollector.order(1).submitCrumblingOverlay(
                model, Unit.INSTANCE, poseStack, model.renderType(texture), state.lightCoords, OverlayTexture.NO_OVERLAY, -1, state.breakProgress
            );
        }
        poseStack.popPose();
    }

    public abstract Identifier getTexture();

    public abstract float getScale();

    public abstract void applyRotations(PoseStack poseStack, final boolean isOnWall);

}
