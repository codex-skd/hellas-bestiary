package com.skd.hellasbestiary.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.misc.DragonToothHook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.FishingHookRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.phys.Vec3;

public class DragonToothHookRenderer extends EntityRenderer<DragonToothHook, FishingHookRenderState> {
    private static final Identifier TEXTURE_LOCATION = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/dragon_tooth_hook.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityCutoutCull(TEXTURE_LOCATION);
    private static final double VIEW_BOBBING_SCALE = 960.0D;
    private static final int STRING_STEPS = 16;

    public DragonToothHookRenderer(final EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(final DragonToothHook entity, final Frustum frustum, final double camX, final double camY, final double camZ, final float partialTicks) {
        return super.shouldRender(entity, frustum, camX, camY, camZ, partialTicks) && entity.getPlayerOwner() != null;
    }

    @Override
    protected boolean affectedByCulling(final DragonToothHook entity) {
        return false;
    }

    @Override
    public FishingHookRenderState createRenderState() {
        return new FishingHookRenderState();
    }

    @Override
    public void extractRenderState(final DragonToothHook entity, final FishingHookRenderState state, final float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        final Player player = entity.getPlayerOwner();
        if (player == null) {
            state.lineOriginOffset = Vec3.ZERO;
            return;
        }
        final float swing = Mth.sin(Mth.sqrt(player.getSwingAnimation(partialTick)) * (float) Math.PI);
        state.lineOriginOffset = this.getPlayerHandPos(player, swing, partialTick).subtract(entity.getPosition(partialTick).add(0.0D, 0.25D, 0.0D));
    }

    private Vec3 getPlayerHandPos(final Player player, final float swing, final float partialTick) {
        int side = player.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
        if (!(player.getMainHandItem().getItem() instanceof FishingRodItem)) {
            side = -side;
        }
        if (this.entityRenderDispatcher.options.getCameraType().isFirstPerson() && player == Minecraft.getInstance().player) {
            final float fov = this.entityRenderDispatcher.options.fov().get().intValue();
            final Vec3 offset = this.entityRenderDispatcher.camera.getNearPlane(fov).getPointOnPlane(side * 0.525F, -0.1F)
                    .scale(VIEW_BOBBING_SCALE / fov).yRot(swing * 0.5F).xRot(-swing * 0.7F);
            return player.getEyePosition(partialTick).add(offset);
        }
        final float bodyRot = Mth.lerp(partialTick, player.yBodyRotO, player.yBodyRot) * ((float) Math.PI / 180F);
        final double sin = Mth.sin(bodyRot);
        final double cos = Mth.cos(bodyRot);
        final double right = side * 0.35D;
        final float crouch = player.isCrouching() ? -0.1875F : 0.0F;
        return player.getEyePosition(partialTick).add(-cos * right - sin * 0.8D, crouch - 0.45D, -sin * right + cos * 0.8D);
    }

    @Override
    public void submit(final FishingHookRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.pushPose();
        poseStack.scale(0.5F, 0.5F, 0.5F);
        poseStack.rotate(camera.orientation);
        collector.submitCustomGeometry(poseStack, RENDER_TYPE, (pose, buffer) -> {
            hookVertex(buffer, pose, state.lightCoords, 0.0F, 0, 0, 1);
            hookVertex(buffer, pose, state.lightCoords, 1.0F, 0, 1, 1);
            hookVertex(buffer, pose, state.lightCoords, 1.0F, 1, 1, 0);
            hookVertex(buffer, pose, state.lightCoords, 0.0F, 1, 0, 0);
        });
        poseStack.popPose();
        final float x = (float) state.lineOriginOffset.x;
        final float y = (float) state.lineOriginOffset.y;
        final float z = (float) state.lineOriginOffset.z;
        final float width = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState.appropriateLineWidth;
        collector.submitCustomGeometry(poseStack, RenderTypes.lines(), (pose, buffer) -> {
            for (int i = 0; i < STRING_STEPS; i++) {
                final float start = i / (float) STRING_STEPS;
                final float end = (i + 1) / (float) STRING_STEPS;
                stringVertex(x, y, z, buffer, pose, start, end, width);
                stringVertex(x, y, z, buffer, pose, end, start, width);
            }
        });
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    private static void hookVertex(final VertexConsumer buffer, final PoseStack.Pose pose, final int lightCoords,
                                   final float x, final int y, final int u, final int v) {
        buffer.addVertex(pose, x - 0.5F, y - 0.5F, 0.0F)
                .setColor(-1)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(lightCoords)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    private static void stringVertex(final float x, final float y, final float z, final VertexConsumer buffer, final PoseStack.Pose pose,
                                     final float percent, final float nextPercent, final float width) {
        final float posX = x * percent;
        final float posY = y * (percent * percent + percent) * 0.5F + 0.25F;
        final float posZ = z * percent;
        final float normalX = x * nextPercent - posX;
        final float normalY = y * (nextPercent * nextPercent + nextPercent) * 0.5F + 0.25F - posY;
        final float normalZ = z * nextPercent - posZ;
        final float length = Mth.sqrt(normalX * normalX + normalY * normalY + normalZ * normalZ);
        buffer.addVertex(pose, posX, posY, posZ)
                .setColor(255, 204, 0, 255)
                .setNormal(pose, normalX / length, normalY / length, normalZ / length)
                .setLineWidth(width);
    }
}
