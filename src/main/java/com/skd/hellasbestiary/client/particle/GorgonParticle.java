package com.skd.hellasbestiary.client.particle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.skd.hellasbestiary.client.entity.GorgonRenderer;
import com.skd.hellasbestiary.client.entity.model.GorgonModel;
import com.skd.hellasbestiary.entity.monster.Gorgon;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

public class GorgonParticle extends Particle {
    private final GorgonModel<Gorgon> model;
    private static final RenderType RENDER_TYPE = RenderType.entityTranslucent(GorgonRenderer.GORGON_TEXTURE);
    private static final float DISTANCE_COEFFICIENT = (float) Math.PI * 1.35F;

    public GorgonParticle(ClientLevel level, double posX, double posY, double posZ, double motX, double motY, double motZ) {
        super(level, posX, posY, posZ, motX, motY, motZ);
        this.model = new GorgonModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(GorgonModel.GORGON_MODEL_RESOURCE));
        this.gravity = 0.0F;
        this.age = 0;
        this.lifetime = 78;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.CUSTOM;
    }

    @Override
    public void render(VertexConsumer buffer, Camera renderInfo, float partialTick) {
        final float ageInTicks = this.age + partialTick;
        final float agePercent = ageInTicks / (float) this.lifetime;
        final float zOffset = Mth.sin(agePercent * DISTANCE_COEFFICIENT) - 0.5F;
        this.alpha = 0.15F + 0.65F * (agePercent);

        PoseStack poseStack = new PoseStack();

        poseStack.mulPose(renderInfo.rotation());
        // the camera looks towards negative z
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        poseStack.translate(0.0D, 0.31D, 2.15D + 0.75F * zOffset);

        MultiBufferSource.BufferSource multibuffersource$buffersource = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer vertexconsumer = multibuffersource$buffersource.getBuffer(RENDER_TYPE);
        this.model.setupSnakeAnim(ageInTicks);
        this.model.getHead().render(poseStack, vertexconsumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFFFFFF | ((int)(this.alpha * 255.0F) << 24));
        multibuffersource$buffersource.endBatch();
    }

    @Override
    public AABB getRenderBoundingBox(float partialTicks) {
        // always in front of the camera
        return AABB.INFINITE;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType typeIn, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            return new GorgonParticle(level, x, y, z, xSpeed, ySpeed, zSpeed);
        }
    }
}
