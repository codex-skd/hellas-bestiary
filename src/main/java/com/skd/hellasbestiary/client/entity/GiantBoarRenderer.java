package com.skd.hellasbestiary.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.GiantBoarModel;
import com.skd.hellasbestiary.client.entity.state.GiantBoarRenderState;
import com.skd.hellasbestiary.entity.boss.GiantBoar;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public class GiantBoarRenderer<T extends GiantBoar> extends MobRenderer<T, GiantBoarRenderState, GiantBoarModel> {

    private static final Identifier HOGLIN_TEXTURE = Identifier.withDefaultNamespace("textures/entity/hoglin/hoglin.png");
    private static final Identifier GIANT_BOAR_TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/giant_boar.png");

    public static final float SCALE = 1.9F;

    public GiantBoarRenderer(final EntityRendererProvider.Context context) {
        super(context, new GiantBoarModel(context.bakeLayer(ModelLayers.HOGLIN)), 1.0F);
        this.addLayer(new HoglinFadeLayer(this));
    }

    @Override
    public GiantBoarRenderState createRenderState() {
        return new GiantBoarRenderState();
    }

    @Override
    public void extractRenderState(final T entity, final GiantBoarRenderState state, final float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.attackAnimationRemainingTicks = entity.getAttackAnimationRemainingTicks();
        state.isConverting = entity.isConverting();
        state.spawnPercent = entity.getSpawnPercent(partialTick);
    }

    @Override
    public void submit(final GiantBoarRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera) {
        poseStack.pushPose();
        final float scale = 1.0F + (SCALE - 1.0F) * state.spawnPercent;
        poseStack.scale(scale, scale, scale);
        super.submit(state, poseStack, collector, camera);
        poseStack.popPose();
    }

    @Override
    protected boolean isShaking(final GiantBoarRenderState state) {
        return state.isConverting;
    }

    @Override
    public Identifier getTextureLocation(final GiantBoarRenderState state) {
        return GIANT_BOAR_TEXTURE;
    }

    /**
     * Fades the texture of the hoglin out while it turns into the giant boar.
     */
    private static class HoglinFadeLayer extends RenderLayer<GiantBoarRenderState, GiantBoarModel> {

        public HoglinFadeLayer(final RenderLayerParent<GiantBoarRenderState, GiantBoarModel> parent) {
            super(parent);
        }

        @Override
        public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int lightCoords,
                           final GiantBoarRenderState state, final float yRot, final float xRot) {
            if (state.spawnPercent < 0.99F && !state.isInvisible) {
                collector.order(1).submitModel(this.getParentModel(), state, poseStack, RenderTypes.entityTranslucent(HOGLIN_TEXTURE), lightCoords,
                        LivingEntityRenderer.getOverlayCoords(state, 0.0F), ARGB.white(1.0F - state.spawnPercent), null, state.outlineColor, null);
            }
        }
    }
}
