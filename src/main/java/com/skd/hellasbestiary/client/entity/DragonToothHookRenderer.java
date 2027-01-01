package com.skd.hellasbestiary.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.misc.DragonToothHook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class DragonToothHookRenderer extends EntityRenderer<DragonToothHook> {

    private static final ResourceLocation TEXTURE_LOCATION = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/dragon_tooth_hook.png");
    private static final RenderType RENDER_TYPE = RenderType.entityCutout(TEXTURE_LOCATION);
    private static final double VIEW_BOBBING_SCALE = 960.0D;

    public DragonToothHookRenderer(final EntityRendererProvider.Context parent) {
        super(parent);
    }

    @Override
    public void render(final DragonToothHook entity, final float renderOffsetX, final float partialTick, final PoseStack poseStack,
                       final MultiBufferSource multiBufferSource, final int packedLight) {
        final Player player = entity.getPlayerOwner();
        if (player != null) {
            poseStack.pushPose();
            poseStack.pushPose();
            poseStack.scale(0.5F, 0.5F, 0.5F);
            poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            final PoseStack.Pose posestack$pose = poseStack.last();
            final VertexConsumer vertexconsumer = multiBufferSource.getBuffer(RENDER_TYPE);
            hookVertex(vertexconsumer, posestack$pose, packedLight, 0.0F, 0, 0, 1);
            hookVertex(vertexconsumer, posestack$pose, packedLight, 1.0F, 0, 1, 1);
            hookVertex(vertexconsumer, posestack$pose, packedLight, 1.0F, 1, 1, 0);
            hookVertex(vertexconsumer, posestack$pose, packedLight, 0.0F, 1, 0, 0);
            poseStack.popPose();
            int i = player.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
            final ItemStack itemstack = player.getMainHandItem();
            if (!(itemstack.getItem() instanceof FishingRodItem)) {
                i = -i;
            }

            final float f = player.getAttackAnim(partialTick);
            final float f1 = Mth.sin(Mth.sqrt(f) * (float) Math.PI);
            final float f2 = Mth.lerp(partialTick, player.yBodyRotO, player.yBodyRot) * ((float) Math.PI / 180F);
            final double d0 = (double) Mth.sin(f2);
            final double d1 = (double) Mth.cos(f2);
            final double d2 = (double) i * 0.35D;
            final double d4;
            final double d5;
            final double d6;
            float f3;
            if ((this.entityRenderDispatcher.options == null || this.entityRenderDispatcher.options.getCameraType().isFirstPerson()) && player == Minecraft.getInstance().player) {
                final double d7 = VIEW_BOBBING_SCALE / this.entityRenderDispatcher.options.fov().get();
                Vec3 vec3 = this.entityRenderDispatcher.camera.getNearPlane().getPointOnPlane((float) i * 0.525F, -0.1F);
                vec3 = vec3.scale(d7);
                vec3 = vec3.yRot(f1 * 0.5F);
                vec3 = vec3.xRot(-f1 * 0.7F);
                d4 = Mth.lerp((double) partialTick, player.xo, player.getX()) + vec3.x;
                d5 = Mth.lerp((double) partialTick, player.yo, player.getY()) + vec3.y;
                d6 = Mth.lerp((double) partialTick, player.zo, player.getZ()) + vec3.z;
                f3 = player.getEyeHeight();
            } else {
                d4 = Mth.lerp((double) partialTick, player.xo, player.getX()) - d1 * d2 - d0 * 0.8D;
                d5 = player.yo + (double) player.getEyeHeight() + (player.getY() - player.yo) * (double) partialTick - 0.45D;
                d6 = Mth.lerp((double) partialTick, player.zo, player.getZ()) - d0 * d2 + d1 * 0.8D;
                f3 = player.isCrouching() ? -0.1875F : 0.0F;
            }

            final double d9 = Mth.lerp((double) partialTick, entity.xo, entity.getX());
            final double d10 = Mth.lerp((double) partialTick, entity.yo, entity.getY()) + 0.25D;
            final double d8 = Mth.lerp((double) partialTick, entity.zo, entity.getZ());
            final float f4 = (float) (d4 - d9);
            final float f5 = (float) (d5 - d10) + f3;
            final float f6 = (float) (d6 - d8);
            final VertexConsumer vertexconsumer1 = multiBufferSource.getBuffer(RenderType.lineStrip());
            final PoseStack.Pose posestack$pose1 = poseStack.last();
            final int j = 16;

            for (int k = 0; k <= 16; ++k) {
                stringVertex(f4, f5, f6, vertexconsumer1, posestack$pose1, k / 16.0F, (k + 1) / 16.0F);
            }

            poseStack.popPose();
            super.render(entity, renderOffsetX, partialTick, poseStack, multiBufferSource, packedLight);
        }
    }

    public static void hookVertex(final VertexConsumer vertexConsumer, final PoseStack.Pose pose,
                                  final int packedLight, final float pX, final int pY, final int pU, final int pV) {
        vertexConsumer.addVertex(pose.pose(), pX - 0.5F, (float) pY - 0.5F, 0.0F);
        vertexConsumer.setColor(255, 255, 255, 255);
        vertexConsumer.setUv((float) pU, (float) pV);
        vertexConsumer.setUv1(0, 10);
        vertexConsumer.setLight(packedLight);
        vertexConsumer.setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    public static void stringVertex(final float x, final float y, final float z, final VertexConsumer vertexConsumer, final PoseStack.Pose pose,
                                    final float startPercent, final float endPercent) {
        final float f = x * startPercent;
        final float f1 = y * (startPercent * startPercent + startPercent) * 0.5F + 0.25F;
        final float f2 = z * startPercent;
        final float f3 = x * endPercent - f;
        final float f4 = y * (endPercent * endPercent + endPercent) * 0.5F + 0.25F - f1;
        final float f5 = z * endPercent - f2;
        final float f6 = Mth.sqrt(f3 * f3 + f4 * f4 + f5 * f5);
        vertexConsumer.addVertex(pose.pose(), f, f1, f2);
        vertexConsumer.setColor(255, 204, 0, 255);
        vertexConsumer.setNormal(pose, f3 / f6, f4 / f6, f5 / f6);
    }

    @Override
    public ResourceLocation getTextureLocation(final DragonToothHook entity) {
        return TEXTURE_LOCATION;
    }
}
