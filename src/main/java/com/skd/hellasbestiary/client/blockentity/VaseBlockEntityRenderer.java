package com.skd.hellasbestiary.client.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.skd.hellasbestiary.block.VaseBlock;
import com.skd.hellasbestiary.blockentity.VaseBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jspecify.annotations.Nullable;

public class VaseBlockEntityRenderer implements BlockEntityRenderer<VaseBlockEntity, VaseRenderState> {

    private final ItemModelResolver itemModelResolver;

    public VaseBlockEntityRenderer(final BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public VaseRenderState createRenderState() {
        return new VaseRenderState();
    }

    @Override
    public void extractRenderState(
        VaseBlockEntity vaseBlockEntity,
        VaseRenderState state,
        float partialTicks,
        Vec3 cameraPosition,
        ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(vaseBlockEntity, state, partialTicks, cameraPosition, breakProgress);
        ItemStack itemstack = vaseBlockEntity.getItem(0);
        if (!itemstack.isEmpty()) {
            this.itemModelResolver
                .updateForTopItem(state.item, itemstack, ItemDisplayContext.FIXED, vaseBlockEntity.getLevel(), null, (int) vaseBlockEntity.getBlockPos().asLong());
        }
        state.rotation = vaseBlockEntity.getBlockState().getValue(VaseBlock.FACING).toYRot();
        if (vaseBlockEntity.hasCustomName() && shouldRenderName(vaseBlockEntity)) {
            state.name = vaseBlockEntity.getCustomName();
            state.namePlateHeight = (float) vaseBlockEntity.getBlockState().getShape(vaseBlockEntity.getLevel(), vaseBlockEntity.getBlockPos(), CollisionContext.empty()).max(Direction.Axis.Y);
        } else {
            state.name = null;
        }
    }

    @Override
    public void submit(VaseRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if (!state.item.isEmpty()) {
            poseStack.pushPose();
            // transforms
            poseStack.translate(0.5D, 0.70D, 0.5D);
            poseStack.mulPose(Axis.YN.rotationDegrees(state.rotation));
            poseStack.scale(0.315F, 0.315F, 0.315F);
            // render the item stack
            state.item.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            // finish rendering
            poseStack.popPose();
            // render nameplate
            if (state.name != null) {
                submitNodeCollector.submitNameTag(
                    poseStack,
                    new Vec3(0.5D, state.namePlateHeight, 0.5D),
                    0,
                    state.name,
                    true,
                    state.lightCoords,
                    Vec3.atCenterOf(state.blockPos).distanceToSqr(camera.pos),
                    camera
                );
            }
        }
    }

    protected boolean shouldRenderName(final VaseBlockEntity vaseBlockEntity) {
        final Minecraft mc = Minecraft.getInstance();
        final EntityRenderDispatcher renderManager = mc.getEntityRenderDispatcher();
        final Vec3 pos = Vec3.atCenterOf(vaseBlockEntity.getBlockPos());
        final double distance = 6.0D;
        if (renderManager.camera.position().distanceToSqr(pos) < (distance * distance)
                && mc.hitResult != null
                && mc.hitResult.getType() == HitResult.Type.BLOCK) {
            BlockPos blockPos = BlockPos.containing(mc.hitResult.getLocation());
            BlockState blockState = vaseBlockEntity.getLevel().getBlockState(blockPos);
            return blockPos.equals(vaseBlockEntity.getBlockPos()) && blockState.is(vaseBlockEntity.getBlockState().getBlock());
        }
        return false;
    }
}
