package com.skd.hellasbestiary.client.particle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.client.entity.GorgonRenderer;
import com.skd.hellasbestiary.client.entity.model.GorgonModel;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

import java.util.List;

public class GorgonParticleGroup extends ParticleGroup<GorgonParticle> {
    private static final float DISTANCE_COEFFICIENT = (float) Math.PI * 1.35F;

    private GorgonHeadModel model;

    public GorgonParticleGroup(final ParticleEngine engine) {
        super(engine);
    }

    @Override
    public ParticleGroupRenderState extractRenderState(final Frustum frustum, final Camera camera, final float partialTick) {
        // the models are not loaded yet when the group is created
        if (null == this.model) {
            this.model = new GorgonHeadModel(Minecraft.getInstance().getEntityModels().bakeLayer(GorgonModel.GORGON_MODEL_RESOURCE).getChild("head"));
        }
        return new State(this.model, this.particles.stream().map(particle -> HeadState.fromParticle(particle, camera, partialTick)).toList());
    }

    /**
     * The head of the gorgon, animated with the age of the particle.
     */
    private static class GorgonHeadModel extends Model<Float> {
        private final GorgonModel.Hair hair;

        public GorgonHeadModel(final ModelPart head) {
            super(head, RenderTypes::entityTranslucent);
            this.hair = new GorgonModel.Hair(head);
        }

        @Override
        public void setupAnim(final Float ageInTicks) {
            super.setupAnim(ageInTicks);
            this.hair.setupAnim(ageInTicks);
        }
    }

    private record HeadState(PoseStack poseStack, float ageInTicks, int color) {
        private static HeadState fromParticle(final GorgonParticle particle, final Camera camera, final float partialTick) {
            final float ageInTicks = particle.getAgeInTicks(partialTick);
            final float agePercent = ageInTicks / (float) particle.getLifetime();
            final float zOffset = Mth.sin(agePercent * DISTANCE_COEFFICIENT) - 0.5F;
            final float alpha = 0.15F + 0.65F * agePercent;
            final PoseStack poseStack = new PoseStack();
            poseStack.mulPose(camera.rotation());
            // the camera looks towards negative z
            poseStack.scale(1.0F, -1.0F, -1.0F);
            poseStack.translate(0.0D, 0.31D, 2.15D + 0.75F * zOffset);
            return new HeadState(poseStack, ageInTicks, ARGB.white(alpha));
        }
    }

    private record State(GorgonHeadModel model, List<HeadState> heads) implements ParticleGroupRenderState {
        @Override
        public void submit(final SubmitNodeCollector collector, final CameraRenderState camera) {
            for (final HeadState head : this.heads) {
                collector.submitModel(this.model, head.ageInTicks(), head.poseStack(), this.model.renderType(GorgonRenderer.GORGON_TEXTURE),
                        LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, head.color(), null, 0, null);
            }
        }
    }
}
